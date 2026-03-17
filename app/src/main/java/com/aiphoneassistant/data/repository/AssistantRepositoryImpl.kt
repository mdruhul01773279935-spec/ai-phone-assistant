package com.aiphoneassistant.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.aiphoneassistant.ai.IntentClassifier
import com.aiphoneassistant.data.local.ConversationDao
import com.aiphoneassistant.data.local.ConversationEntity
import com.aiphoneassistant.domain.model.ConversationMessage
import com.aiphoneassistant.domain.model.IntentResult
import com.aiphoneassistant.domain.repository.AssistantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssistantRepositoryImpl @Inject constructor(
    private val conversationDao: ConversationDao,
    private val intentClassifier: IntentClassifier,
    private val context: Context
) : AssistantRepository {
    
    private val preferences: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
            
        EncryptedSharedPreferences.create(
            context,
            "assistant_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    override fun getRecentConversations(limit: Int): Flow<List<ConversationMessage>> {
        return conversationDao.getRecentConversations(limit).map { entities ->
            entities.map { entity ->
                ConversationMessage(
                    id = entity.id,
                    message = entity.message,
                    isUser = entity.isUser,
                    timestamp = entity.timestamp,
                    actionTaken = entity.actionTaken,
                    language = entity.language
                )
            }
        }
    }
    
    override suspend fun addConversation(message: ConversationMessage): Long {
        val entity = ConversationEntity(
            message = message.message,
            isUser = message.isUser,
            timestamp = message.timestamp,
            actionTaken = message.actionTaken,
            language = message.language
        )
        return conversationDao.insertConversation(entity)
    }
    
    override suspend fun clearConversations() {
        conversationDao.clearAllConversations()
    }
    
    override suspend fun getConversationCount(): Int {
        return conversationDao.getConversationCount()
    }
    
    override suspend fun processCommand(
        command: String,
        context: List<ConversationMessage>,
        apiKey: String
    ): Result<IntentResult> {
        return intentClassifier.classifyIntent(command, context, apiKey)
    }
    
    override suspend fun saveApiKey(key: String) {
        preferences.edit().putString("openai_api_key", key).apply()
    }
    
    override suspend fun getApiKey(): String? {
        return preferences.getString("openai_api_key", null)
    }
    
    override suspend fun saveLanguagePreference(language: String) {
        preferences.edit().putString("language_preference", language).apply()
    }
    
    override suspend fun getLanguagePreference(): String {
        return preferences.getString("language_preference", "auto") ?: "auto"
    }
    
    override suspend fun saveTtsSettings(voice: String, speed: Float) {
        preferences.edit()
            .putString("tts_voice", voice)
            .putFloat("tts_speed", speed)
            .apply()
    }
    
    override suspend fun getTtsSettings(): Pair<String, Float> {
        val voice = preferences.getString("tts_voice", "default") ?: "default"
        val speed = preferences.getFloat("tts_speed", 1.0f)
        return Pair(voice, speed)
    }
}