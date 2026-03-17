package com.aiphoneassistant.domain.repository

import com.aiphoneassistant.domain.model.ConversationMessage
import com.aiphoneassistant.domain.model.IntentResult
import kotlinx.coroutines.flow.Flow

interface AssistantRepository {
    
    // Conversation management
    fun getRecentConversations(limit: Int = 50): Flow<List<ConversationMessage>>
    suspend fun addConversation(message: ConversationMessage): Long
    suspend fun clearConversations()
    suspend fun getConversationCount(): Int
    
    // AI processing
    suspend fun processCommand(
        command: String, 
        context: List<ConversationMessage>,
        apiKey: String
    ): Result<IntentResult>
    
    // Settings
    suspend fun saveApiKey(key: String)
    suspend fun getApiKey(): String?
    suspend fun saveLanguagePreference(language: String)
    suspend fun getLanguagePreference(): String
    suspend fun saveTtsSettings(voice: String, speed: Float)
    suspend fun getTtsSettings(): Pair<String, Float>
}