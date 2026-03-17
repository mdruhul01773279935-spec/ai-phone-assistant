package com.aiphoneassistant.data.remote

import retrofit2.Response
import retrofit2.http.*

data class OpenAiRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<OpenAiMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 500
)

data class OpenAiMessage(
    val role: String,
    val content: String
)

data class OpenAiResponse(
    val id: String,
    val choices: List<OpenAiChoice>
)

data class OpenAiChoice(
    val message: OpenAiMessage,
    val finish_reason: String
)

interface OpenAiService {
    
    @POST("v1/chat/completions")
    @Headers("Content-Type: application/json")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: OpenAiRequest
    ): Response<OpenAiResponse>
}