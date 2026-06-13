package com.example.myprofile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myprofile.ai.AIRepository
import com.example.myprofile.ai.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ─────────────────────────── UI STATE ────────────────────────────────────────

data class AIChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String           = "",
    val isTyping: Boolean           = false,     // AI sedang "mengetik"
    val errorSnackbar: String?      = null,      // pesan error di snackbar

    // State untuk fitur analisis catatan (digunakan di NoteDetailScreen)
    val noteAnalysis: String?            = null,
    val isAnalyzing: Boolean             = false,
    val titleSuggestions: List<String>   = emptyList(),
    val showTitleDialog: Boolean         = false,

    // State untuk fitur improve note (digunakan di EditNoteScreen)
    val improvedText: String?            = null,
    val showImproveDialog: Boolean       = false
)

/**
 * ViewModel untuk semua fitur AI:
 *  1. Chat bebas dengan AI assistant
 *  2. Ringkasan catatan (summarize)
 *  3. Perbaikan teks catatan (improve)
 *  4. Saran judul catatan (suggest titles)
 */
class AIViewModel(
    private val aiRepository: AIRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AIChatUiState())
    val uiState: StateFlow<AIChatUiState> = _uiState.asStateFlow()

    // ─────────────────────────── CHAT ────────────────────────────────────────

    fun onInputChange(text: String) {
        _uiState.update { it.copy(inputText = text, errorSnackbar = null) }
    }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isTyping) return

        val userMsg = ChatMessage(text = text, isUser = true)
        _uiState.update {
            it.copy(
                messages  = it.messages + userMsg,
                inputText = "",
                isTyping  = true,
                errorSnackbar = null
            )
        }

        viewModelScope.launch {
            aiRepository.chat(text)
                .onSuccess { response ->
                    val aiMsg = ChatMessage(text = response, isUser = false)
                    _uiState.update {
                        it.copy(messages = it.messages + aiMsg, isTyping = false)
                    }
                }
                .onFailure { error ->
                    val errMsg = ChatMessage(
                        text    = "Maaf, terjadi kesalahan. Coba lagi.",
                        isUser  = false,
                        isError = true
                    )
                    _uiState.update {
                        it.copy(
                            messages      = it.messages + errMsg,
                            isTyping      = false,
                            errorSnackbar = error.message
                        )
                    }
                }
        }
    }

    fun clearChat() {
        _uiState.update {
            it.copy(messages = emptyList(), errorSnackbar = null)
        }
    }

    fun dismissSnackbar() {
        _uiState.update { it.copy(errorSnackbar = null) }
    }

    // ─────────────────────────── SUMMARIZE ───────────────────────────────────

    /**
     * Rangkum catatan. Hasil disimpan di [AIChatUiState.noteAnalysis].
     */
    fun summarizeNote(title: String, content: String) {
        if (content.isBlank()) return
        _uiState.update { it.copy(isAnalyzing = true, noteAnalysis = null) }

        viewModelScope.launch {
            aiRepository.summarizeNote(title, content)
                .onSuccess { summary ->
                    _uiState.update { it.copy(isAnalyzing = false, noteAnalysis = summary) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing   = false,
                            noteAnalysis  = null,
                            errorSnackbar = error.message
                        )
                    }
                }
        }
    }

    fun dismissNoteAnalysis() {
        _uiState.update { it.copy(noteAnalysis = null) }
    }

    // ─────────────────────────── IMPROVE ─────────────────────────────────────

    /**
     * Perbaiki teks catatan. Hasil disimpan di [AIChatUiState.improvedText]
     * dan dialog konfirmasi ditampilkan.
     */
    fun improveNote(content: String) {
        if (content.isBlank()) return
        _uiState.update { it.copy(isAnalyzing = true, improvedText = null) }

        viewModelScope.launch {
            aiRepository.improveNote(content)
                .onSuccess { improved ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing       = false,
                            improvedText      = improved,
                            showImproveDialog = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing   = false,
                            errorSnackbar = error.message
                        )
                    }
                }
        }
    }

    fun dismissImproveDialog() {
        _uiState.update { it.copy(showImproveDialog = false, improvedText = null) }
    }

    // ─────────────────────────── SUGGEST TITLES ──────────────────────────────

    /**
     * Saran 3 judul kreatif. Hasil ditampilkan dalam dialog.
     */
    fun suggestTitles(content: String) {
        if (content.isBlank()) return
        _uiState.update { it.copy(isAnalyzing = true, titleSuggestions = emptyList()) }

        viewModelScope.launch {
            aiRepository.suggestTitles(content)
                .onSuccess { titles ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing      = false,
                            titleSuggestions = titles,
                            showTitleDialog  = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing   = false,
                            errorSnackbar = error.message
                        )
                    }
                }
        }
    }

    fun dismissTitleDialog() {
        _uiState.update { it.copy(showTitleDialog = false, titleSuggestions = emptyList()) }
    }
}
