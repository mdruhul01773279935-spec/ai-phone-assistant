package com.aiphoneassistant.ai

import android.util.Log
import com.aiphoneassistant.data.remote.OpenAiMessage
import com.aiphoneassistant.data.remote.OpenAiRequest
import com.aiphoneassistant.data.remote.OpenAiService
import com.aiphoneassistant.domain.model.ConversationMessage
import com.aiphoneassistant.domain.model.IntentResult
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IntentClassifier @Inject constructor(
    private val openAiService: OpenAiService,
    private val promptBuilder: PromptBuilder,
    private val gson: Gson
) {
    
    private companion object {
        const val TAG = "IntentClassifier"
    }
    
    suspend fun classifyIntent(
        command: String,
        context: List<ConversationMessage>,
        apiKey: String
    ): Result<IntentResult> = withContext(Dispatchers.IO) {
        try {
            val prompt = promptBuilder.buildIntentClassificationPrompt(command, context)
            
            val request = OpenAiRequest(
                model = "gpt-3.5-turbo",
                messages = listOf(
                    OpenAiMessage("system", prompt),
                    OpenAiMessage("user", command)
                ),
                temperature = 0.3,
                max_tokens = 300
            )
            
            val response = openAiService.createChatCompletion(
                authorization = "Bearer $apiKey",
                request = request
            )
            
            if (response.isSuccessful) {
                val aiResponse = response.body()
                val content = aiResponse?.choices?.firstOrNull()?.message?.content
                
                if (content != null) {
                    try {
                        val intentResult = gson.fromJson(content, IntentResult::class.java)
                        Log.d(TAG, "Classified intent: ${intentResult.action} for command: $command")
                        Result.success(intentResult)
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to parse AI response: $content", e)
                        // Fallback intent result
                        Result.success(createFallbackIntent(command, content))
                    }
                } else {
                    Log.e(TAG, "No content in AI response")
                    Result.failure(Exception("No response from AI"))
                }
            } else {
                val error = "API Error: ${response.code()} ${response.message()}"
                Log.e(TAG, error)
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error classifying intent", e)
            Result.failure(e)
        }
    }
    
    private fun createFallbackIntent(command: String, aiResponse: String?): IntentResult {
        return IntentResult(
            action = "conversation",
            params = emptyMap(),
            reply = aiResponse ?: "I'm sorry, I couldn't understand that command.",
            reply_bn = "আমি সেই কমান্ডটি বুঝতে পারিনি।",
            requires_accessibility = false,
            confidence = 0.5f
        )
    }
}