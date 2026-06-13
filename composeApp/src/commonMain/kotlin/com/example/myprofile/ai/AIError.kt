package com.example.myprofile.ai

/**
 * Sealed class untuk semua kemungkinan error dari AI API.
 * Setiap subclass membawa pesan yang human-readable dalam Bahasa Indonesia.
 */
sealed class AIError(override val message: String) : Exception(message) {

    /** API key tidak valid atau sudah expired */
    class Unauthorized(
        message: String = "API key tidak valid. Periksa konfigurasi GEMINI_API_KEY."
    ) : AIError(message)

    /** Terlalu banyak request — kena rate limit Gemini free tier */
    class RateLimited(val retryAfterSeconds: Int = 60) : AIError(
        "Terlalu banyak permintaan. Tunggu $retryAfterSeconds detik lalu coba lagi."
    )

    /** Server Gemini 5xx */
    class ServerError(
        message: String = "Server AI sedang bermasalah. Coba lagi sebentar lagi."
    ) : AIError(message)

    /** Tidak ada koneksi / timeout */
    class NetworkError(
        message: String = "Tidak ada koneksi internet. Periksa jaringan Anda."
    ) : AIError(message)

    /** Gagal parse JSON dari response */
    class ParseError(
        message: String = "Gagal membaca respons dari AI. Coba lagi."
    ) : AIError(message)

    /** Fallback untuk error tidak dikenal */
    class Unknown(
        message: String = "Terjadi kesalahan yang tidak diketahui."
    ) : AIError(message)
}
