package com.aiphoneassistant.actions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.telephony.SmsManager
import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhoneActions @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "PhoneActions"
    }
    
    fun makeCall(number: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$number")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Initiated call to $number")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to make call to $number", e)
            false
        }
    }
    
    fun sendSMS(number: String, message: String): Boolean {
        return try {
            val smsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(number, null, message, null, null)
            Log.d(TAG, "SMS sent to $number")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send SMS to $number", e)
            false
        }
    }
    
    fun openWhatsApp(number: String? = null, message: String? = null): Boolean {
        return try {
            val intent = if (number != null && message != null) {
                // Send specific message
                Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://wa.me/$number/?text=${Uri.encode(message)}")
                    setPackage("com.whatsapp")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            } else {
                // Just open WhatsApp
                context.packageManager.getLaunchIntentForPackage("com.whatsapp")?.apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            }
            
            if (intent != null) {
                context.startActivity(intent)
                Log.d(TAG, "Opened WhatsApp")
                true
            } else {
                Log.e(TAG, "WhatsApp not installed")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open WhatsApp", e)
            false
        }
    }
    
    fun sendEmail(to: String, subject: String, body: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                Log.d(TAG, "Email intent opened")
                true
            } else {
                Log.e(TAG, "No email app available")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email", e)
            false
        }
    }
    
    fun openCamera(): Boolean {
        return try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Camera opened")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open camera", e)
            false
        }
    }
    
    fun openBrowser(url: String? = null): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url ?: "https://www.google.com")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Browser opened with URL: $url")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open browser", e)
            false
        }
    }
    
    fun searchGoogle(query: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra("query", query)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Google search opened for: $query")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to search Google", e)
            openBrowser("https://www.google.com/search?q=${Uri.encode(query)}")
        }
    }
    
    fun openYouTube(query: String? = null): Boolean {
        return try {
            val intent = if (query != null) {
                Intent(Intent.ACTION_SEARCH).apply {
                    setPackage("com.google.android.youtube")
                    putExtra("query", query)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            } else {
                context.packageManager.getLaunchIntentForPackage("com.google.android.youtube")?.apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            }
            
            if (intent != null) {
                context.startActivity(intent)
                Log.d(TAG, "YouTube opened${if (query != null) " with search: $query" else ""}")
                true
            } else {
                // Fallback to web YouTube
                openBrowser("https://www.youtube.com${if (query != null) "/results?search_query=${Uri.encode(query)}" else ""}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open YouTube", e)
            false
        }
    }
    
    fun openSettings(): Boolean {
        return try {
            val intent = Intent(android.provider.Settings.ACTION_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Settings opened")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open settings", e)
            false
        }
    }
    
    fun setAlarm(hour: Int, minute: Int, label: String? = null): Boolean {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, hour)
                putExtra(AlarmClock.EXTRA_MINUTES, minute)
                label?.let { putExtra(AlarmClock.EXTRA_MESSAGE, it) }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Alarm set for $hour:$minute")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set alarm", e)
            false
        }
    }
    
    fun setTimer(seconds: Int): Boolean {
        return try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            Log.d(TAG, "Timer set for $seconds seconds")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set timer", e)
            false
        }
    }
}