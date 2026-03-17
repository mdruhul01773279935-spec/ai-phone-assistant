package com.aiphoneassistant.presentation

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.aiphoneassistant.presentation.navigation.NavGraph
import com.aiphoneassistant.presentation.navigation.Screen
import com.aiphoneassistant.presentation.theme.AiPhoneAssistantTheme
import com.aiphoneassistant.service.FloatingBubbleService
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted, can proceed
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if this is first launch to determine start destination
        val isFirstLaunch = isFirstLaunch()
        val startDestination = if (isFirstLaunch) {
            Screen.Onboarding.route
        } else {
            Screen.Chat.route
        }
        
        setContent {
            AiPhoneAssistantTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
        
        // Check and request microphone permission
        checkMicrophonePermission()
        
        // Start floating bubble if overlay permission is granted
        if (FloatingBubbleService.canDrawOverlays(this)) {
            FloatingBubbleService.start(this)
        }
    }
    
    private fun isFirstLaunch(): Boolean {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("is_first_launch", true)
        
        if (isFirstLaunch) {
            prefs.edit().putBoolean("is_first_launch", false).apply()
        }
        
        return isFirstLaunch
    }
    
    private fun checkMicrophonePermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permission already granted
            }
            else -> {
                // Request permission
                requestPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // Don't stop the floating bubble service when activity is destroyed
        // It should continue running for global access
    }
}