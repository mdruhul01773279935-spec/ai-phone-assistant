package com.aiphoneassistant.presentation.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiphoneassistant.domain.repository.AssistantRepository
import com.aiphoneassistant.service.AssistantAccessibilityService
import com.aiphoneassistant.service.FloatingBubbleService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val apiKey: String = "",
    val language: String = "auto",
    val ttsVoice: String = "default",
    val ttsSpeed: Float = 1.0f,
    val isFloatingBubbleEnabled: Boolean = false,
    val isAccessibilityServiceEnabled: Boolean = false,
    val conversationCount: Int = 0
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: AssistantRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
        checkServiceStatus()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            val apiKey = repository.getApiKey() ?: ""
            val language = repository.getLanguagePreference()
            val (voice, speed) = repository.getTtsSettings()
            val conversationCount = repository.getConversationCount()
            
            _uiState.update { 
                it.copy(
                    apiKey = apiKey,
                    language = language,
                    ttsVoice = voice,
                    ttsSpeed = speed,
                    conversationCount = conversationCount
                )
            }
        }
    }
    
    private fun checkServiceStatus() {
        _uiState.update { 
            it.copy(
                isFloatingBubbleEnabled = true, // Service status check would be complex
                isAccessibilityServiceEnabled = AssistantAccessibilityService.isAccessibilityEnabled()
            )
        }
    }
    
    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
            _uiState.update { it.copy(apiKey = key) }
        }
    }
    
    fun saveLanguagePreference(language: String) {
        viewModelScope.launch {
            repository.saveLanguagePreference(language)
            _uiState.update { it.copy(language = language) }
        }
    }
    
    fun saveTtsSettings(voice: String, speed: Float) {
        viewModelScope.launch {
            repository.saveTtsSettings(voice, speed)
            _uiState.update { 
                it.copy(
                    ttsVoice = voice,
                    ttsSpeed = speed
                )
            }
        }
    }
    
    fun clearConversationHistory() {
        viewModelScope.launch {
            repository.clearConversations()
            _uiState.update { it.copy(conversationCount = 0) }
        }
    }
}