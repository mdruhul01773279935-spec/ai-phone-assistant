package com.aiphoneassistant.domain.usecase

import com.aiphoneassistant.domain.model.ConversationMessage
import com.aiphoneassistant.domain.repository.AssistantRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetConversationUseCase @Inject constructor(
    private val repository: AssistantRepository
) {
    
    fun execute(limit: Int = 50): Flow<List<ConversationMessage>> {
        return repository.getRecentConversations(limit)
    }
    
    suspend fun addMessage(message: ConversationMessage): Long {
        return repository.addConversation(message)
    }
    
    suspend fun clearHistory() {
        repository.clearConversations()
    }
}