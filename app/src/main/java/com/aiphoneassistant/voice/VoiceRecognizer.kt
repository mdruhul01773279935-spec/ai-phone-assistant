package com.aiphoneassistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoiceRecognizer @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "VoiceRecognizer"
    }
    
    sealed class VoiceResult {
        object Started : VoiceResult()
        object ReadyForSpeech : VoiceResult()
        data class PartialResult(val text: String) : VoiceResult()
        data class FinalResult(val text: String, val confidence: Float) : VoiceResult()
        data class Error(val errorCode: Int, val message: String) : VoiceResult()
        object Ended : VoiceResult()
    }
    
    fun startListening(language: String = "auto"): Flow<VoiceResult> = callbackFlow {
        val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            trySend(VoiceResult.Error(-1, "Speech recognition not available"))
            close()
            return@callbackFlow
        }
        
        val recognitionListener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.d(TAG, "Ready for speech")
                trySend(VoiceResult.ReadyForSpeech)
            }
            
            override fun onBeginningOfSpeech() {
                Log.d(TAG, "Beginning of speech")
                trySend(VoiceResult.Started)
            }
            
            override fun onRmsChanged(rmsdB: Float) {
                // Can be used for volume visualization
            }
            
            override fun onBufferReceived(buffer: ByteArray?) {
                // Raw audio buffer - not needed for basic functionality
            }
            
            override fun onEndOfSpeech() {
                Log.d(TAG, "End of speech")
                trySend(VoiceResult.Ended)
            }
            
            override fun onError(error: Int) {
                val errorMessage = when (error) {
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_SERVER -> "Server error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client error"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech match"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                    else -> "Unknown error: $error"
                }
                Log.e(TAG, "Speech recognition error: $errorMessage")
                trySend(VoiceResult.Error(error, errorMessage))
            }
            
            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val scores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                
                if (!matches.isNullOrEmpty()) {
                    val bestMatch = matches[0]
                    val confidence = scores?.getOrNull(0) ?: 1.0f
                    Log.d(TAG, "Speech result: $bestMatch (confidence: $confidence)")
                    trySend(VoiceResult.FinalResult(bestMatch, confidence))
                } else {
                    Log.w(TAG, "No speech results")
                    trySend(VoiceResult.Error(SpeechRecognizer.ERROR_NO_MATCH, "No speech recognized"))
                }
            }
            
            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val partialText = matches[0]
                    Log.v(TAG, "Partial result: $partialText")
                    trySend(VoiceResult.PartialResult(partialText))
                }
            }
            
            override fun onEvent(eventType: Int, params: Bundle?) {
                // Additional events - not commonly used
            }
        }
        
        speechRecognizer.setRecognitionListener(recognitionListener)
        
        val intent = createRecognitionIntent(language)
        speechRecognizer.startListening(intent)
        
        awaitClose {
            try {
                speechRecognizer.stopListening()
                speechRecognizer.destroy()
            } catch (e: Exception) {
                Log.e(TAG, "Error cleaning up speech recognizer", e)
            }
        }
    }
    
    private fun createRecognitionIntent(language: String): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            
            // Set language
            val locale = when (language.lowercase()) {
                "bn", "bangla", "bengali" -> Locale("bn", "BD")
                "auto" -> Locale.getDefault()
                "en", "english" -> Locale.ENGLISH
                else -> Locale.getDefault()
            }
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toString())
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale.toString())
            
            // Additional settings for better recognition
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1000)
        }
    }
    
    fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }
    
    fun getSupportedLanguages(): List<String> {
        return listOf(
            "en-US",
            "bn-BD",
            "en-GB",
            "en-IN"
        )
    }
}