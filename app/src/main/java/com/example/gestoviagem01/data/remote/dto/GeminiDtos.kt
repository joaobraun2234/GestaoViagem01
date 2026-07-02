package com.example.gestoviagem01.data.remote.dto

/**
 * Request/response models for the Gemini generateContent endpoint.
 *
 * Request JSON:
 * { "contents": [ { "parts": [ { "text": "..." } ] } ] }
 *
 * Response JSON:
 * { "candidates": [ { "content": { "parts": [ { "text": "..." } ] } } ] }
 */

data class GeminiRequest(
    val contents: List<GeminiContent>
)

data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null
)

data class GeminiPart(
    val text: String
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

data class GeminiCandidate(
    val content: GeminiContent? = null,
    val finishReason: String? = null
)

