package com.example.myprofile.ai

import kotlinx.datetime.Clock

/**
 * Model untuk satu pesan dalam UI chat.
 *
 * @param id        ID unik berbasis timestamp
 * @param text      isi pesan
 * @param isUser    true = pesan dari pengguna, false = dari AI
 * @param isError   true = pesan error (ditampilkan dengan warna berbeda)
 */
data class ChatMessage(
    val id: Long       = Clock.System.now().toEpochMilliseconds(),
    val text: String,
    val isUser: Boolean,
    val isError: Boolean = false
)
