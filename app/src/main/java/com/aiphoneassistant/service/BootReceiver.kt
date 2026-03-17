package com.aiphoneassistant.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "BootReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Boot receiver triggered: ${intent.action}")
        
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                // Auto-start services after boot/app update
                try {
                    AssistantForegroundService.start(context)
                    
                    if (FloatingBubbleService.canDrawOverlays(context)) {
                        FloatingBubbleService.start(context)
                    }
                    
                    Log.d(TAG, "Services started after boot/update")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start services after boot", e)
                }
            }
        }
    }
}