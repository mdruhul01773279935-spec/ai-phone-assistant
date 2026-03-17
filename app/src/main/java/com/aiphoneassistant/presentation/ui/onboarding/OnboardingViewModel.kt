package com.aiphoneassistant.presentation.ui.onboarding

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiphoneassistant.domain.repository.AssistantRepository
import com.aiphoneassistant.service.AssistantAccessibilityService
import com.aiphoneassistant.service.FloatingBubbleService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val currentStep: Int = 0,
    val isCompleted: Boolean = false,
    val permissions: Map<String, Boolean> = emptyMap(),
    val apiKey: String = "",
    val isApiKeyValid: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: AssistantRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    
    init {
        checkPermissions()
        loadApiKey()
    }
    
    private fun checkPermissions() {
        val permissions = mapOf(
            "microphone" to (ContextCompat.checkSelfPermission(
                context, 
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED),
            "overlay" to FloatingBubbleService.canDrawOverlays(context),
            "accessibility" to AssistantAccessibilityService.isAccessibilityEnabled()
        )
        
        _uiState.update { it.copy(permissions = permissions) }
    }
    
    private fun loadApiKey() {
        viewModelScope.launch {
            val apiKey = repository.getApiKey() ?: ""
            _uiState.update { 
                it.copy(
                    apiKey = apiKey,
                    isApiKeyValid = apiKey.isNotBlank()
                )
            }
        }
    }
    
    fun nextStep() {
        _uiState.update { 
            it.copy(currentStep = (it.currentStep + 1).coerceAtMost(3))
        }
    }
    
    fun previousStep() {
        _uiState.update { 
            it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0))
        }
    }
    
    fun saveApiKey(key: String) {
        viewModelScope.launch {
            repository.saveApiKey(key)
            _uiState.update { 
                it.copy(
                    apiKey = key,
                    isApiKeyValid = key.isNotBlank()
                )
            }
        }
    }
    
    fun requestMicrophonePermission() {
        // This should be handled by the UI using ActivityResultContract
        // Here we just update the state after permission is granted
        checkPermissions()
    }
    
    fun requestOverlayPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
            data = Uri.parse("package:${context.packageName}")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
    
    fun requestAccessibilityService() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    }
    
    fun completeOnboarding() {
        _uiState.update { it.copy(isCompleted = true) }
    }
    
    fun isStepCompleted(step: Int): Boolean {
        return when (step) {
            0 -> true // Welcome step
            1 -> _uiState.value.permissions["microphone"] == true &&
                 _uiState.value.permissions["overlay"] == true
            2 -> _uiState.value.permissions["accessibility"] == true
            3 -> _uiState.value.isApiKeyValid
            else -> false
        }
    }
    
    fun canProceedToNext(): Boolean {
        return isStepCompleted(_uiState.value.currentStep)
    }
}