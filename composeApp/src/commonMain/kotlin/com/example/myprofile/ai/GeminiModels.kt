package com.example.myprofile.ai

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ─────────────────────────── REQUEST ────────────────────────────────────────

@Serializable
data class GroqRequest(
    val model: String,
    val messages: List<GroqMessage>,
    val temperature: Double = 0.7,
    @SerialName("max_tokens") val maxTokens: Int = 1024,
    @SerialName("top_p") val topP: Double = 0.95
)

@Serializable
data class GroqMessage(
    val role: String,   // "system" | "user" | "assistant"
    val content: String
)

// ─────────────────────────── RESPONSE ───────────────────────────────────────

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice> = emptyList(),
    val error: GroqApiError? = null
)

@Serializable
data class GroqChoice(
    val message: GroqMessage,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class GroqApiError(
    val message: String = "",
    val type: String = "",
    val code: String? = null
)