package com.aiphoneassistant.voice

import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WakeWordDetector @Inject constructor(
    private val voiceRecognizer: VoiceRecognizer
) {
    
    companion object {
        private const val TAG = "WakeWordDetector"
        private val WAKE_WORDS = listOf(
            "hey assistant",
            "ok assistant",
            "assistant",
            "হে অ্যাসিস্ট্যান্ট",
            "অ্যাসিস্ট্যান্ট"
        )
    }
    
    private var isListening = false
    private var detectionJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    
    sealed class WakeWordEvent {
        object Detected : WakeWordEvent()
        object NotDetected : WakeWordEvent()
        data class Error(val message: String) : WakeWordEvent()
    }
    
    fun startWakeWordDetection(): Flow<WakeWordEvent> = flow {
        if (isListening) {
            emit(WakeWordEvent.Error("Already listening for wake words"))
            return@flow
        }
        
        isListening = true
        Log.d(TAG, "Starting wake word detection")
        
        try {
            while (isListening) {
                voiceRecognizer.startListening("auto")
                    .collect { voiceResult ->
                        when (voiceResult) {
                            is VoiceRecognizer.VoiceResult.FinalResult -> {
                                val detected = isWakeWordDetected(voiceResult.text)
                                if (detected) {
                                    Log.d(TAG, "Wake word detected: ${voiceResult.text}")
                                    emit(WakeWordEvent.Detected)
                                } else {
                                    Log.v(TAG, "No wake word in: ${voiceResult.text}")
                                    emit(WakeWordEvent.NotDetected)
                                }
                                
                                // Short delay before listening again
                                delay(1000)
                            }
                            
                            is VoiceRecognizer.VoiceResult.Error -> {
                                Log.e(TAG, "Voice recognition error: ${voiceResult.message}")
                                emit(WakeWordEvent.Error(voiceResult.message))
                                delay(2000) // Wait longer on error
                            }
                            
                            else -> {
                                // Ignore other events (Started, ReadyForSpeech, etc.)
                            }
                        }
                    }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in wake word detection", e)
            emit(WakeWordEvent.Error(e.message ?: "Unknown error"))
        } finally {
            isListening = false
        }
    }.flowOn(Dispatchers.IO)
    
    fun stopWakeWordDetection() {
        Log.d(TAG, "Stopping wake word detection")
        isListening = false
        detectionJob?.cancel()
        detectionJob = null
    }
    
    fun startContinuousDetection(onWakeWordDetected: () -> Unit) {
        if (detectionJob?.isActive == true) {
            return
        }
        
        detectionJob = scope.launch {
            startWakeWordDetection()
                .collect { event ->
                    when (event) {
                        is WakeWordEvent.Detected -> {
                            withContext(Dispatchers.Main) {
                                onWakeWordDetected()
                            }
                        }
                        is WakeWordEvent.Error -> {
                            Log.e(TAG, "Wake word detection error: ${event.message}")
                        }
                        is WakeWordEvent.NotDetected -> {
                            // Continue listening
                        }
                    }
                }
        }
    }
    
    private fun isWakeWordDetected(text: String): Boolean {
        val normalizedText = text.lowercase().trim()
        
        return WAKE_WORDS.any { wakeWord ->
            normalizedText.contains(wakeWord.lowercase())
        }
    }
    
    fun addCustomWakeWord(wakeWord: String) {
        // For future enhancement - custom wake words
        Log.d(TAG, "Custom wake word feature not implemented yet: $wakeWord")
    }
    
    fun isCurrentlyListening(): Boolean = isListening
    
    fun getSupportedWakeWords(): List<String> = WAKE_WORDS.toList()
}