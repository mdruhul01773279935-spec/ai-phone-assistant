package com.aiphoneassistant.actions

import android.util.Log
import com.aiphoneassistant.domain.model.IntentResult
import com.aiphoneassistant.service.AssistantAccessibilityService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActionDispatcher @Inject constructor(
    private val phoneActions: PhoneActions,
    private val systemController: SystemController,
    private val appLauncher: AppLauncher,
    private val mediaController: MediaController
) {
    
    companion object {
        private const val TAG = "ActionDispatcher"
    }
    
    suspend fun executeAction(intentResult: IntentResult): Boolean {
        Log.d(TAG, "Executing action: ${intentResult.action} with params: ${intentResult.params}")
        
        return try {
            when (intentResult.action) {
                "open_app" -> handleOpenApp(intentResult.params)
                "make_call" -> handleMakeCall(intentResult.params)
                "send_sms" -> handleSendSms(intentResult.params)
                "send_whatsapp" -> handleSendWhatsApp(intentResult.params)
                "search_web" -> handleSearchWeb(intentResult.params)
                "play_youtube" -> handlePlayYoutube(intentResult.params)
                "set_alarm" -> handleSetAlarm(intentResult.params)
                "set_timer" -> handleSetTimer(intentResult.params)
                "system_control" -> handleSystemControl(intentResult.params)
                "media_control" -> handleMediaControl(intentResult.params)
                "take_screenshot" -> handleTakeScreenshot()
                "read_screen" -> handleReadScreen()
                "tap_on" -> handleTapOn(intentResult.params)
                "type_text" -> handleTypeText(intentResult.params)
                "navigate" -> handleNavigate(intentResult.params)
                "battery_status" -> handleBatteryStatus()
                else -> {
                    Log.w(TAG, "Unknown action: ${intentResult.action}")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error executing action: ${intentResult.action}", e)
            false
        }
    }
    
    private fun handleOpenApp(params: Map<String, String>): Boolean {
        val appName = params["app"] ?: return false
        return appLauncher.openApp(appName)
    }
    
    private fun handleMakeCall(params: Map<String, String>): Boolean {
        val number = params["number"]
        val contact = params["contact"]
        
        return if (number != null) {
            phoneActions.makeCall(number)
        } else if (contact != null) {
            // TODO: Look up contact number from contacts provider
            Log.w(TAG, "Contact lookup not implemented yet: $contact")
            false
        } else {
            false
        }
    }
    
    private fun handleSendSms(params: Map<String, String>): Boolean {
        val number = params["number"] ?: return false
        val message = params["message"] ?: return false
        return phoneActions.sendSMS(number, message)
    }
    
    private fun handleSendWhatsApp(params: Map<String, String>): Boolean {
        val number = params["number"]
        val message = params["message"]
        return phoneActions.openWhatsApp(number, message)
    }
    
    private fun handleSearchWeb(params: Map<String, String>): Boolean {
        val query = params["query"] ?: return false
        return phoneActions.searchGoogle(query)
    }
    
    private fun handlePlayYoutube(params: Map<String, String>): Boolean {
        val query = params["query"]
        return phoneActions.openYouTube(query)
    }
    
    private fun handleSetAlarm(params: Map<String, String>): Boolean {
        val hour = params["hour"]?.toIntOrNull() ?: return false
        val minute = params["minute"]?.toIntOrNull() ?: return false
        val label = params["label"]
        return phoneActions.setAlarm(hour, minute, label)
    }
    
    private fun handleSetTimer(params: Map<String, String>): Boolean {
        val seconds = params["seconds"]?.toIntOrNull() ?: return false
        return phoneActions.setTimer(seconds)
    }
    
    private fun handleSystemControl(params: Map<String, String>): Boolean {
        val action = params["action"] ?: return false
        val value = params["value"]
        
        return when (action.lowercase()) {
            "wifi" -> systemController.toggleWifi()
            "bluetooth" -> systemController.toggleBluetooth()
            "flashlight" -> systemController.toggleFlashlight(value?.equals("on", ignoreCase = true))
            "brightness" -> {
                val level = value?.toIntOrNull() ?: return false
                systemController.setBrightness(level)
            }
            "volume" -> {
                val level = value?.toIntOrNull() ?: return false
                systemController.setVolume(level)
            }
            else -> false
        }
    }
    
    private fun handleMediaControl(params: Map<String, String>): Boolean {
        val action = params["action"] ?: return false
        
        return when (action.lowercase()) {
            "play" -> mediaController.playMedia()
            "pause" -> mediaController.pauseMedia()
            "play_pause" -> mediaController.playPauseMedia()
            "next" -> mediaController.nextTrack()
            "previous" -> mediaController.previousTrack()
            "stop" -> mediaController.stopMedia()
            "volume_up" -> mediaController.setVolumeUp()
            "volume_down" -> mediaController.setVolumeDown()
            else -> false
        }
    }
    
    private fun handleTakeScreenshot(): Boolean {
        val accessibilityService = AssistantAccessibilityService.instance
        return accessibilityService?.takeScreenshot() ?: false
    }
    
    private fun handleReadScreen(): Boolean {
        val accessibilityService = AssistantAccessibilityService.instance
        if (accessibilityService != null) {
            val content = accessibilityService.getScreenContent()
            Log.d(TAG, "Screen content: $content")
            return content.isNotEmpty()
        }
        return false
    }
    
    private fun handleTapOn(params: Map<String, String>): Boolean {
        val accessibilityService = AssistantAccessibilityService.instance ?: return false
        
        val text = params["text"]
        val x = params["x"]?.toIntOrNull()
        val y = params["y"]?.toIntOrNull()
        
        return when {
            text != null -> accessibilityService.findAndClick(text)
            x != null && y != null -> accessibilityService.tapAtPosition(x, y)
            else -> false
        }
    }
    
    private fun handleTypeText(params: Map<String, String>): Boolean {
        val text = params["text"] ?: return false
        val accessibilityService = AssistantAccessibilityService.instance ?: return false
        return accessibilityService.typeText(text)
    }
    
    private fun handleNavigate(params: Map<String, String>): Boolean {
        val action = params["action"] ?: return false
        val accessibilityService = AssistantAccessibilityService.instance ?: return false
        
        return when (action.lowercase()) {
            "back" -> accessibilityService.pressBack()
            "home" -> accessibilityService.pressHome()
            "recents" -> accessibilityService.pressRecents()
            "scroll_up" -> accessibilityService.scrollUp()
            "scroll_down" -> accessibilityService.scrollDown()
            else -> false
        }
    }
    
    private fun handleBatteryStatus(): Boolean {
        val batteryLevel = systemController.getBatteryLevel()
        Log.d(TAG, "Battery level: $batteryLevel%")
        return batteryLevel >= 0
    }
}