package com.aiphoneassistant.domain.usecase

import com.aiphoneassistant.domain.model.ConversationMessage
import com.aiphoneassistant.domain.model.IntentResult
import com.aiphoneassistant.domain.repository.AssistantRepository
import javax.inject.Inject

class ProcessCommandUseCase @Inject constructor(
    private val repository: AssistantRepository
) {
    
    suspend fun execute(
        command: String,
        context: List<ConversationMessage> = emptyList()
    ): Result<IntentResult> {
        val apiKey = repository.getApiKey()
            ?: return Result.failure(Exception("OpenAI API key not configured"))
        
        return repository.processCommand(command, context, apiKey)
    }
}