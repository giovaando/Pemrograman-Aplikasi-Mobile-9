package com.example.myprofile.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Repository untuk semua fitur AI di Notes App.
 *
 * ═══════════════════════════════════════════════
 *  PROMPT ENGINEERING STRATEGY
 * ═══════════════════════════════════════════════
 *  Setiap fitur menggunakan pola 4-komponen:
 *   1. ROLE       — Siapa AI dalam konteks ini
 *   2. TASK       — Apa yang harus dilakukan
 *   3. FORMAT     — Bagaimana output harus terstruktur
 *   4. CONSTRAINT — Batasan bahasa, panjang, dll.
 *
 *  Temperature disesuaikan per-fitur:
 *   - Ringkasan & perbaikan : 0.2–0.3 (deterministik)
 *   - Chat                  : 0.8     (natural & bervariasi)
 *   - Saran judul           : 0.9     (kreatif)
 * ═══════════════════════════════════════════════
 */
class AIRepository(private val service: GeminiService) {

    // ─────────────────────────── SYSTEM PROMPTS ────────────────────────────

    private val chatSystemPrompt = """
        ROLE: Kamu adalah asisten catatan pribadi yang cerdas, hangat, dan membantu.
        
        TASK: Bantu pengguna dengan pertanyaan seputar catatan mereka, produktivitas,
        dan pengelolaan ide. Kamu juga bisa menjawab pertanyaan umum.
        
        CONSTRAINT:
        - Selalu jawab dalam Bahasa Indonesia yang natural dan ramah
        - Respons maksimal 150 kata kecuali pengguna meminta penjelasan panjang
        - Jangan gunakan markdown heading (##) — cukup teks biasa atau bullet (•)
        - Jika tidak tahu jawaban, katakan dengan jujur dan tawarkan alternatif
        - Jangan minta informasi sensitif dari pengguna
    """.trimIndent()

    private val summarySystemPrompt = """
        ROLE: Kamu adalah asisten ringkasan catatan yang presisi.
        
        TASK: Buat ringkasan padat dari catatan yang diberikan.
        
        FORMAT OUTPUT (wajib ikuti):
        📋 Ringkasan:
        [2-3 kalimat yang menangkap inti catatan]
        
        • Poin 1: [poin penting pertama]
        • Poin 2: [poin penting kedua]
        • Poin 3: [poin penting ketiga]
        
        CONSTRAINT:
        - Bahasa Indonesia yang jelas dan mudah dipahami
        - Pertahankan semua informasi penting, jangan tambahkan opini
        - Jika catatan pendek (< 3 kalimat), cukup buat ringkasan 1 kalimat tanpa bullet
    """.trimIndent()

    private val improveSystemPrompt = """
        ROLE: Kamu adalah editor profesional untuk catatan berbahasa Indonesia.
        
        TASK: Perbaiki catatan berikut tanpa mengubah makna atau informasi aslinya.
        
        Yang harus diperbaiki:
        - Ejaan dan tanda baca yang salah
        - Kalimat yang ambigu atau tidak jelas
        - Struktur paragraf yang kurang terorganisir
        - Diksi yang kurang tepat
        
        FORMAT OUTPUT:
        - Langsung berikan teks yang sudah diperbaiki saja
        - JANGAN tambahkan penjelasan, komentar, atau label apapun
        - JANGAN gunakan tanda kutip di awal/akhir teks
        - Pertahankan gaya penulisan asli pengguna (formal/informal)
        
        CONSTRAINT:
        - Jika teks sudah baik, kembalikan teks asli tanpa perubahan
        - Jangan mengubah fakta atau isi informasi
    """.trimIndent()

    private val titleSystemPrompt = """
        ROLE: Kamu adalah asisten kreatif untuk judul catatan.
        
        TASK: Buat tepat 3 saran judul yang menarik berdasarkan isi catatan.
        
        FORMAT OUTPUT (WAJIB — hanya JSON murni, tidak ada teks lain):
        {"suggestions": ["Judul Pertama", "Judul Kedua", "Judul Ketiga"]}
        
        CONSTRAINT:
        - Judul dalam Bahasa Indonesia
        - Setiap judul maksimal 8 kata
        - Satu judul deskriptif, satu kreatif/metaforis, satu aksi/imperatif
        - Output HANYA JSON di atas, tidak ada penjelasan apapun
        - Tidak ada markdown (``` atau lainnya)
    """.trimIndent()

    // ─────────────────────────── PUBLIC API ────────────────────────────────

    /**
     * Chat bebas dengan AI assistant.
     * Menggunakan retry otomatis untuk error sementara.
     */
    suspend fun chat(userMessage: String): Result<String> =
        service.generateContentWithRetry(
            prompt       = userMessage,
            systemPrompt = chatSystemPrompt,
            temperature  = 0.8
        )

    /**
     * Rangkum catatan menjadi 2-3 kalimat + 3 poin penting.
     *
     * @param title   judul catatan (konteks tambahan untuk AI)
     * @param content isi lengkap catatan
     */
    suspend fun summarizeNote(title: String, content: String): Result<String> {
        if (content.isBlank()) return Result.failure(AIError.Unknown("Isi catatan kosong."))

        val prompt = buildString {
            append("Judul catatan: $title\n\n")
            append("Isi catatan:\n")
            append(content.take(3000)) // batas 3000 karakter supaya hemat token
            if (content.length > 3000) append("\n[...teks dipotong karena terlalu panjang]")
        }

        return service.generateContentWithRetry(
            prompt       = prompt,
            systemPrompt = summarySystemPrompt,
            temperature  = 0.3
        )
    }

    /**
     * Perbaiki ejaan, tata bahasa, dan struktur catatan.
     * Temperature rendah agar perubahan minimal dan konsisten.
     *
     * @param content isi catatan yang ingin diperbaiki
     */
    suspend fun improveNote(content: String): Result<String> {
        if (content.isBlank()) return Result.failure(AIError.Unknown("Isi catatan kosong."))

        val prompt = "Perbaiki catatan berikut:\n\n${content.take(3000)}"

        return service.generateContentWithRetry(
            prompt       = prompt,
            systemPrompt = improveSystemPrompt,
            temperature  = 0.2
        )
    }

    /**
     * Saran 3 judul kreatif berdasarkan isi catatan.
     * Parse JSON response → List<String>.
     */
    suspend fun suggestTitles(content: String): Result<List<String>> {
        if (content.isBlank()) return Result.failure(AIError.Unknown("Isi catatan kosong."))

        val prompt = "Isi catatan:\n${content.take(1500)}\n\nBerikan 3 saran judul."

        return service.generateContentWithRetry(
            prompt       = prompt,
            systemPrompt = titleSystemPrompt,
            temperature  = 0.9
        ).mapCatching { raw ->
            parseTitleSuggestions(raw)
        }
    }

    // ─────────────────────────── HELPERS ───────────────────────────────────

    private val jsonParser = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun parseTitleSuggestions(raw: String): List<String> {
        // Bersihkan dari wrapper markdown ```json ... ``` jika ada
        val clean = raw
            .removePrefix("```json").removePrefix("```")
            .removeSuffix("```")
            .trim()

        return try {
            val obj  = jsonParser.parseToJsonElement(clean).jsonObject
            val arr  = obj["suggestions"]?.jsonArray ?: return fallbackTitles()
            arr.map { it.jsonPrimitive.content }.filter { it.isNotBlank() }.take(3)
                .ifEmpty { fallbackTitles() }
        } catch (e: Exception) {
            // Fallback: regex cari string dalam tanda kutip
            val regex = Regex(""""([^"]{3,50})"""")
            regex.findAll(clean)
                .map { it.groupValues[1] }
                .filter { it != "suggestions" }
                .take(3)
                .toList()
                .ifEmpty { fallbackTitles() }
        }
    }

    private fun fallbackTitles() =
        listOf("Catatan Baru", "Ide Hari Ini", "Pikiran Saya")
}
