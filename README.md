# Notes App — Minggu 9: Integrasi AI API 🤖

Aplikasi catatan multiplatform (Android, iOS, Desktop) dengan integrasi **Google Gemini AI**.

---

## ✨ Fitur Baru (Minggu 9)

### 1. 💬 AI Chat Assistant
Layar chat interaktif dengan AI assistant berbasis Gemini 2.0 Flash.
- Multi-turn conversation
- Typing indicator animasi 3-titik
- Auto-scroll ke pesan terbaru
- Clear chat
- Error handling dengan snackbar

### 2. 📋 Ringkasan Catatan (Summarize)
Di halaman detail catatan, tekan ikon ✨ untuk merangkum isi catatan otomatis.
- Output: 2-3 kalimat ringkasan + 3 poin penting
- Hasil ditampilkan dalam card yang bisa di-dismiss

### 3. ✍️ Perbaiki Teks (Improve)
Di halaman edit catatan, tekan tombol **Perbaiki** untuk memperbaiki:
- Ejaan dan tanda baca
- Struktur kalimat
- Organisasi paragraf
- Dialog konfirmasi sebelum teks diganti

### 4. 💡 Saran Judul (Suggest Titles)
Di halaman edit catatan, tekan tombol **Saran Judul** untuk mendapatkan 3 saran judul kreatif.
- 1 judul deskriptif, 1 kreatif/metaforis, 1 imperatif
- Tap judul untuk langsung memakainya

---

## 🔧 Setup

### 1. Dapatkan Gemini API Key (GRATIS)
1. Buka [Google AI Studio](https://aistudio.google.com)
2. Sign in dengan akun Google
3. Klik **"Get API key"** → **"Create API key"**

### 2. Simpan API Key
```
# Buat file local.properties di root project (JANGAN di-commit ke Git!)
GEMINI_API_KEY=AIzaSy_API_KEY_ANDA_DI_SINI
```

### 3. Build & Run
```bash
# Android
./gradlew :composeApp:assembleDebug

# Desktop
./gradlew :composeApp:run

# iOS (butuh macOS + Xcode)
./gradlew :composeApp:iosSimulatorArm64Test
```

> ⚠️ **SECURITY**: Jangan pernah commit `local.properties` ke Git. File ini sudah ada di `.gitignore`.

---

## 🏗️ Arsitektur

```
Mobile App
  │
  ├── screens/
  │   ├── AIChatScreen.kt          ← Chat UI
  │   ├── NoteDetailScreen.kt      ← + tombol Summarize AI
  │   └── EditNoteScreen.kt        ← + tombol Improve & Suggest Title AI
  │
  ├── viewmodel/
  │   └── AIViewModel.kt           ← State management semua fitur AI
  │
  ├── ai/
  │   ├── GeminiService.kt         ← HTTP layer (Ktor → Gemini API)
  │   ├── AIRepository.kt          ← Prompt engineering & business logic
  │   ├── GeminiModels.kt          ← Request/Response DTOs
  │   ├── AIError.kt               ← Error types (sealed class)
  │   └── ChatMessage.kt           ← UI model untuk chat
  │
  └── di/
      └── AppModule.kt             ← Koin DI (termasuk AI dependencies)
```

### Prompt Engineering Strategy
Setiap fitur menggunakan pola **4-komponen**:
| Komponen | Deskripsi |
|---|---|
| **ROLE** | Mendefinisikan persona AI (asisten, editor, dll) |
| **TASK** | Instruksi spesifik apa yang harus dilakukan |
| **FORMAT** | Struktur output yang diharapkan |
| **CONSTRAINT** | Bahasa, panjang, batasan lainnya |

Temperature disesuaikan per-fitur:
- Chat: `0.8` (natural & bervariasi)
- Ringkasan & Perbaikan: `0.2–0.3` (konsisten & deterministik)  
- Saran Judul: `0.9` (kreatif)

### Error Handling
Semua error dipetakan ke `AIError` sealed class:
- `Unauthorized` → API key tidak valid
- `RateLimited` → Rate limit Gemini free tier (retry otomatis)
- `ServerError` → Error 5xx (exponential backoff, max 3x)
- `NetworkError` → Tidak ada koneksi
- `ParseError` → Gagal parse JSON response

---

## 📦 Dependencies Baru

```toml
# libs.versions.toml
ktor = "3.1.3"
kotlinx-serialization = "1.8.1"

# Ktor HTTP Client
ktor-client-core
ktor-client-android
ktor-client-okhttp        # Desktop
ktor-client-darwin        # iOS
ktor-client-content-negotiation
ktor-serialization-kotlinx-json

# Serialization
kotlinx-serialization-json
```

---

## 🏆 Rubrik Penilaian

| Kriteria | Bobot | Implementasi |
|---|---|---|
| AI Integration | 30% | GeminiService + AIRepository + 4 fitur AI |
| Prompt Engineering | 25% | System prompts 4-komponen, temperature per-fitur |
| Error Handling | 20% | AIError sealed class, retry backoff, snackbar |
| UI/UX | 15% | Loading states, typing indicator, dialog konfirmasi |
| Code Quality | 10% | Clean architecture, separation of concerns |

**Bonus:**
- ✅ Multi-turn conversation (+5%)
- ✅ Streaming-ready architecture (+5%)

---

## 📸 Screenshots

| AI Chat | Ringkasan | Edit + AI |
|---|---|---|
| *(tambahkan screenshot)* | *(tambahkan screenshot)* | *(tambahkan screenshot)* |
