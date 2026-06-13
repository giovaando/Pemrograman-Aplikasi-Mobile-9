package com.example.myprofile.ai

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json

/**
 * Low-level HTTP service untuk Groq API (OpenAI-compatible).
 *
 * Bertanggung jawab hanya untuk:
 *  - Membangun HTTP request ke Groq
 *  - Memetakan HTTP errors ke AIError
 *  - Mengurai JSON response
 *
 * Business logic dan prompt ada di AIRepository.
 */
class GeminiService(
    private val client: HttpClient,
    private val apiKey: String
) {
    private val baseUrl = "https://api.groq.com/openai/v1"
    private val model   = "llama-3.3-70b-versatile"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient          = true
    }

    /**
     * Kirim prompt ke Groq dan kembalikan teks respons.
     *
     * @param prompt        pesan utama pengguna
     * @param systemPrompt  instruksi sistem (opsional)
     * @param temperature   kreativitas respons 0.0 – 1.0
     */
    suspend fun generateContent(
        prompt: String,
        systemPrompt: String? = null,
        temperature: Double   = 0.7
    ): Result<String> = try {

        // Susun messages — system prompt dulu jika ada
        val messages = buildList {
            systemPrompt?.let { add(GroqMessage(role = "system", content = it)) }
            add(GroqMessage(role = "user", content = prompt))
        }

        val request = GroqRequest(
            model       = model,
            messages    = messages,
            temperature = temperature,
            maxTokens   = 1024,
            topP        = 0.95
        )

        val response: HttpResponse = client.post("$baseUrl/chat/completions") {
            contentType(ContentType.Application.Json)
            header("Authorization", "Bearer $apiKey")
            setBody(request)
        }

        // Pemetaan HTTP status ke AIError
        when (val code = response.status.value) {
            401         -> return Result.failure(AIError.Unauthorized())
            429         -> {
                val retryAfter = response.headers["Retry-After"]?.toIntOrNull() ?: 60
                return Result.failure(AIError.RateLimited(retryAfter))
            }
            in 500..599 -> return Result.failure(AIError.ServerError("HTTP $code dari server Groq"))
        }

        val body      = response.bodyAsText()
        val groqResp  = try {
            json.decodeFromString<GroqResponse>(body)
        } catch (e: Exception) {
            return Result.failure(AIError.ParseError("Gagal decode JSON: ${e.message}"))
        }

        // Periksa API-level error dalam body
        groqResp.error?.let { err ->
            return Result.failure(
                when (err.code) {
                    "invalid_api_key"  -> AIError.Unauthorized(err.message)
                    "rate_limit_exceeded" -> AIError.RateLimited()
                    else               -> AIError.ServerError(err.message)
                }
            )
        }

        val text = groqResp.choices
            .firstOrNull()
            ?.message
            ?.content
            ?: return Result.failure(AIError.ParseError("Respons kosong dari Groq"))

        Result.success(text)

    } catch (e: AIError) {
        Result.failure(e)
    } catch (e: Exception) {
        val msg = e.message ?: ""
        Result.failure(
            when {
                msg.contains("timeout", ignoreCase = true) ||
                        msg.contains("connect",  ignoreCase = true) ->
                    AIError.NetworkError()
                else -> AIError.Unknown(msg)
            }
        )
    }

    /**
     * Retry dengan exponential backoff untuk error sementara.
     */
    suspend fun generateContentWithRetry(
        prompt: String,
        systemPrompt: String? = null,
        temperature: Double   = 0.7,
        maxAttempts: Int      = 3
    ): Result<String> {
        var delayMs = 1_000L

        repeat(maxAttempts - 1) {
            val result = generateContent(prompt, systemPrompt, temperature)
            if (result.isSuccess) return result

            val error = result.exceptionOrNull()
            when (error) {
                is AIError.RateLimited -> delay(error.retryAfterSeconds * 1_000L)
                is AIError.ServerError -> {
                    delay(delayMs)
                    delayMs = (delayMs * 2).coerceAtMost(16_000L)
                }
                else -> return result   // error permanen, jangan retry
            }
        }

        return generateContent(prompt, systemPrompt, temperature)
    }
}