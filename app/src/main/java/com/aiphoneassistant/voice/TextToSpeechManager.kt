package com.aiphoneassistant.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class TextToSpeechManager @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "TextToSpeechManager"
    }
    
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val eventChannel = Channel<TtsEvent>(Channel.UNLIMITED)
    
    sealed class TtsEvent {
        object Started : TtsEvent()
        object Done : TtsEvent()
        data class Error(val message: String) : TtsEvent()
    }
    
    suspend fun initialize(): Boolean = suspendCancellableCoroutine { continuation ->
        if (isInitialized) {
            continuation.resume(true)
            return@suspendCancellableCoroutine
        }
        
        tts = TextToSpeech(context) { status ->
            isInitialized = status == TextToSpeech.SUCCESS
            if (isInitialized) {
                Log.d(TAG, "TTS initialized successfully")
                setupTts()
            } else {
                Log.e(TAG, "TTS initialization failed")
            }
            continuation.resume(isInitialized)
        }
        
        continuation.invokeOnCancellation {
            if (!isInitialized) {
                tts?.shutdown()
            }
        }
    }
    
    private fun setupTts() {
        tts?.let { ttsEngine ->
            // Set default language to English
            val result = ttsEngine.setLanguage(Locale.ENGLISH)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "English language not supported, using default")
            }
            
            // Set up utterance listener
            ttsEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    eventChannel.trySend(TtsEvent.Started)
                }
                
                override fun onDone(utteranceId: String?) {
                    eventChannel.trySend(TtsEvent.Done)
                }
                
                override fun onError(utteranceId: String?) {
                    eventChannel.trySend(TtsEvent.Error("Speech synthesis error"))
                }
            })
        }
    }
    
    fun speak(text: String, language: String = "en"): Boolean {
        if (!isInitialized || tts == null) {
            Log.e(TAG, "TTS not initialized")
            return false
        }
        
        return try {
            // Set language if specified
            if (language != "en") {
                setLanguage(language)
            }
            
            val utteranceId = "tts_${System.currentTimeMillis()}"
            val result = tts!!.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            
            if (result == TextToSpeech.SUCCESS) {
                Log.d(TAG, "Speaking: $text")
                true
            } else {
                Log.e(TAG, "Failed to speak text")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error speaking text", e)
            false
        }
    }
    
    fun speakEnglish(text: String): Boolean {
        setLanguage("en")
        return speak(text, "en")
    }
    
    fun speakBengali(text: String): Boolean {
        setLanguage("bn")
        return speak(text, "bn")
    }
    
    private fun setLanguage(language: String): Boolean {
        if (!isInitialized || tts == null) return false
        
        val locale = when (language.lowercase()) {
            "bn", "bangla", "bengali" -> Locale("bn", "BD")
            "en", "english" -> Locale.ENGLISH
            "hi", "hindi" -> Locale("hi", "IN")
            else -> Locale.ENGLISH
        }
        
        return try {
            val result = tts!!.setLanguage(locale)
            when (result) {
                TextToSpeech.LANG_AVAILABLE,
                TextToSpeech.LANG_COUNTRY_AVAILABLE,
                TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> {
                    Log.d(TAG, "Language set to: ${locale.displayName}")
                    true
                }
                TextToSpeech.LANG_MISSING_DATA -> {
                    Log.w(TAG, "Language data missing for: ${locale.displayName}")
                    false
                }
                TextToSpeech.LANG_NOT_SUPPORTED -> {
                    Log.w(TAG, "Language not supported: ${locale.displayName}")
                    false
                }
                else -> {
                    Log.w(TAG, "Unknown language result: $result")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting language", e)
            false
        }
    }
    
    fun setSpeechRate(rate: Float): Boolean {
        if (!isInitialized || tts == null) return false
        
        return try {
            val result = tts!!.setSpeechRate(rate.coerceIn(0.1f, 3.0f))
            if (result == TextToSpeech.SUCCESS) {
                Log.d(TAG, "Speech rate set to: $rate")
                true
            } else {
                Log.e(TAG, "Failed to set speech rate")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting speech rate", e)
            false
        }
    }
    
    fun setPitch(pitch: Float): Boolean {
        if (!isInitialized || tts == null) return false
        
        return try {
            val result = tts!!.setPitch(pitch.coerceIn(0.1f, 2.0f))
            if (result == TextToSpeech.SUCCESS) {
                Log.d(TAG, "Pitch set to: $pitch")
                true
            } else {
                Log.e(TAG, "Failed to set pitch")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting pitch", e)
            false
        }
    }
    
    fun stop() {
        try {
            tts?.stop()
            Log.d(TAG, "TTS stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping TTS", e)
        }
    }
    
    fun isSpeaking(): Boolean {
        return try {
            tts?.isSpeaking ?: false
        } catch (e: Exception) {
            Log.e(TAG, "Error checking if speaking", e)
            false
        }
    }
    
    fun getAvailableLanguages(): Set<Locale> {
        return try {
            tts?.availableLanguages ?: emptySet()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting available languages", e)
            emptySet()
        }
    }
    
    fun getTtsEvents(): Flow<TtsEvent> = eventChannel.receiveAsFlow()
    
    fun shutdown() {
        try {
            tts?.shutdown()
            isInitialized = false
            Log.d(TAG, "TTS shutdown")
        } catch (e: Exception) {
            Log.e(TAG, "Error shutting down TTS", e)
        }
    }
}