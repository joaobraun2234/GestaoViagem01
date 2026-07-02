package com.example.gestoviagem01.data.repository

import com.example.gestoviagem01.BuildConfig
import com.example.gestoviagem01.data.remote.GeminiApiService
import com.example.gestoviagem01.data.remote.dto.GeminiContent
import com.example.gestoviagem01.data.remote.dto.GeminiPart
import com.example.gestoviagem01.data.remote.dto.GeminiRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoteiroRepository(private val api: GeminiApiService) {

    /**
     * Sends the [prompt] to Gemini 2.5 Flash and returns the generated itinerary text.
     */
    suspend fun gerarRoteiro(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (BuildConfig.GEMINI_API_KEY.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Token da API do Gemini não configurado em local.properties (GEMINI_API_KEY).")
                )
            }

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                )
            )

            val response = api.generateContent(BuildConfig.GEMINI_API_KEY, request)

            val texto = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text

            if (!texto.isNullOrBlank()) {
                Result.success(texto.trim())
            } else {
                Result.failure(IllegalStateException("A IA não retornou um roteiro."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

