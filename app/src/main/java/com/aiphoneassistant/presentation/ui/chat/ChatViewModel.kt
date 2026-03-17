package com.aiphoneassistant.presentation.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiphoneassistant.actions.ActionDispatcher
import com.aiphoneassistant.domain.model.ConversationMessage
import com.aiphoneassistant.domain.model.IntentResult
import com.aiphoneassistant.domain.usecase.GetConversationUseCase
import com.aiphoneassistant.domain.usecase.ProcessCommandUseCase
import com.aiphoneassistant.voice.TextToSpeechManager
import com.aiphoneassistant.voice.VoiceRecognizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ConversationMessage> = emptyList(),
    val isListening: Boolean = false,
    val isProcessing: Boolean = false,
    val currentInput: String = "",
    val error: String? = null,
    val isTyping: Boolean = false
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getConversationUseCase: GetConversationUseCase,
    private val processCommandUseCase: ProcessCommandUseCase,
    private val voiceRecognizer: VoiceRecognizer,
    private val ttsManager: TextToSpeechManager,
    private val actionDispatcher: ActionDispatcher
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()
    
    init {
        // Initialize TTS
        viewModelScope.launch {
            ttsManager.initialize()
        }
        
        // Load conversation history
        viewModelScope.launch {
            getConversationUseCase.execute().collect { messages ->
                _uiState.update { it.copy(messages = messages) }
            }
        }
    }
    
    fun sendMessage(message: String) {
        if (message.isBlank()) return
        
        viewModelScope.launch {
            try {
                // Add user message
                val userMessage = ConversationMessage(
                    message = message,
                    isUser = true,
                    timestamp = System.currentTimeMillis()
                )
                getConversationUseCase.addMessage(userMessage)
                
                // Set processing state
                _uiState.update { 
                    it.copy(
                        isProcessing = true,
                        currentInput = "",
                        error = null,
                        isTyping = true
                    )
                }
                
                // Process command with AI
                val result = processCommandUseCase.execute(
                    command = message,
                    context = _uiState.value.messages.takeLast(5)
                )
                
                result.fold(
                    onSuccess = { intentResult ->
                        handleSuccessfulIntent(intentResult)
                    },
                    onFailure = { error ->
                        handleError(error.message ?: "Unknown error occurred")
                    }
                )
                
            } catch (e: Exception) {
                handleError(e.message ?: "Error processing message")
            }
        }
    }
    
    private suspend fun handleSuccessfulIntent(intentResult: IntentResult) {
        try {
            // Execute the action
            val actionSuccess = actionDispatcher.executeAction(intentResult)
            
            // Prepare response message
            val responseText = intentResult.reply
            val actionTaken = if (actionSuccess) {
                "${intentResult.action} - Success"
            } else {
                "${intentResult.action} - Failed"
            }
            
            // Add assistant response
            val assistantMessage = ConversationMessage(
                message = responseText,
                isUser = false,
                timestamp = System.currentTimeMillis(),
                actionTaken = actionTaken
            )
            getConversationUseCase.addMessage(assistantMessage)
            
            // Speak the response
            ttsManager.speak(responseText)
            
            _uiState.update { 
                it.copy(
                    isProcessing = false,
                    error = null,
                    isTyping = false
                )
            }
            
        } catch (e: Exception) {
            handleError("Failed to execute action: ${e.message}")
        }
    }
    
    private suspend fun handleError(errorMessage: String) {
        val errorResponse = ConversationMessage(
            message = "I'm sorry, I encountered an error: $errorMessage",
            isUser = false,
            timestamp = System.currentTimeMillis(),
            actionTaken = "Error"
        )
        getConversationUseCase.addMessage(errorResponse)
        
        _uiState.update { 
            it.copy(
                isProcessing = false,
                error = errorMessage,
                isTyping = false
            )
        }
    }
    
    fun startVoiceInput() {
        viewModelScope.launch {
            _uiState.update { it.copy(isListening = true, error = null) }
            
            voiceRecognizer.startListening()
                .collect { voiceResult ->
                    when (voiceResult) {
                        is VoiceRecognizer.VoiceResult.FinalResult -> {
                            _uiState.update { it.copy(isListening = false) }
                            if (voiceResult.text.isNotBlank()) {
                                sendMessage(voiceResult.text)
                            }
                        }
                        
                        is VoiceRecognizer.VoiceResult.PartialResult -> {
                            _uiState.update { 
                                it.copy(currentInput = voiceResult.text)
                            }
                        }
                        
                        is VoiceRecognizer.VoiceResult.Error -> {
                            _uiState.update { 
                                it.copy(
                                    isListening = false,
                                    error = voiceResult.message
                                )
                            }
                        }
                        
                        is VoiceRecognizer.VoiceResult.Ended -> {
                            _uiState.update { it.copy(isListening = false) }
                        }
                        
                        else -> { /* Handle other states if needed */ }
                    }
                }
        }
    }
    
    fun stopVoiceInput() {
        _uiState.update { it.copy(isListening = false) }
    }
    
    fun updateInput(input: String) {
        _uiState.update { it.copy(currentInput = input) }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    fun clearConversation() {
        viewModelScope.launch {
            getConversationUseCase.clearHistory()
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}