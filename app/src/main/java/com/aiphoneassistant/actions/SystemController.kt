package com.aiphoneassistant.actions

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemController @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "SystemController"
    }
    
    fun toggleFlashlight(enable: Boolean? = null): Boolean {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList[0]
            
            if (enable == null) {
                // Toggle - we'll just turn it on for simplicity since we can't easily track state
                cameraManager.setTorchMode(cameraId, true)
            } else {
                cameraManager.setTorchMode(cameraId, enable)
            }
            
            Log.d(TAG, "Flashlight toggled")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle flashlight", e)
            false
        }
    }
    
    fun toggleWifi(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "WiFi settings opened")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open WiFi settings", e)
            false
        }
    }
    
    fun toggleBluetooth(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Bluetooth settings opened")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open Bluetooth settings", e)
            false
        }
    }
    
    fun setBrightness(level: Int): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.System.canWrite(context)) {
                    // Open settings to grant permission
                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                    Log.d(TAG, "Brightness permission required")
                    return false
                }
            }
            
            val adjustedLevel = level.coerceIn(0, 255)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                adjustedLevel
            )
            Log.d(TAG, "Brightness set to $adjustedLevel")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set brightness", e)
            false
        }
    }
    
    fun setVolume(level: Int, streamType: Int = AudioManager.STREAM_MUSIC): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVolume = audioManager.getStreamMaxVolume(streamType)
            val adjustedLevel = (level * maxVolume / 100).coerceIn(0, maxVolume)
            
            audioManager.setStreamVolume(streamType, adjustedLevel, 0)
            Log.d(TAG, "Volume set to $adjustedLevel (${level}%)")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set volume", e)
            false
        }
    }
    
    fun getBatteryLevel(): Int {
        return try {
            val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get battery level", e)
            -1
        }
    }
    
    fun getWifiStatus(): Boolean {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifiManager.isWifiEnabled
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get WiFi status", e)
            false
        }
    }
    
    fun getCurrentTime(): String {
        return try {
            val calendar = java.util.Calendar.getInstance()
            val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
            val minute = calendar.get(java.util.Calendar.MINUTE)
            String.format("%02d:%02d", hour, minute)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get current time", e)
            ""
        }
    }
    
    fun openDisplaySettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Display settings opened")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open display settings", e)
            false
        }
    }
    
    fun openSoundSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SOUND_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Sound settings opened")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open sound settings", e)
            false
        }
    }
}