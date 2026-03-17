package com.aiphoneassistant.actions

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.util.Log
import android.view.KeyEvent
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MediaController @Inject constructor(
    private val context: Context
) {
    
    companion object {
        private const val TAG = "MediaController"
    }
    
    fun playPauseMedia(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    }
    
    fun playMedia(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PLAY)
    }
    
    fun pauseMedia(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PAUSE)
    }
    
    fun nextTrack(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_NEXT)
    }
    
    fun previousTrack(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }
    
    fun stopMedia(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_STOP)
    }
    
    fun fastForward(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD)
    }
    
    fun rewind(): Boolean {
        return sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_REWIND)
    }
    
    private fun sendMediaKeyEvent(keyCode: Int): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            
            // Send key down event
            val keyEventDown = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            audioManager.dispatchMediaKeyEvent(keyEventDown)
            
            // Send key up event
            val keyEventUp = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            audioManager.dispatchMediaKeyEvent(keyEventUp)
            
            Log.d(TAG, "Media key event sent: $keyCode")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send media key event: $keyCode", e)
            false
        }
    }
    
    fun openMusicApp(): Boolean {
        return try {
            val intent = Intent("android.intent.action.MUSIC_PLAYER").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                Log.d(TAG, "Music app opened")
                true
            } else {
                // Try to open Spotify if available
                val spotifyIntent = context.packageManager.getLaunchIntentForPackage("com.spotify.music")
                if (spotifyIntent != null) {
                    spotifyIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(spotifyIntent)
                    Log.d(TAG, "Spotify opened as music app")
                    true
                } else {
                    Log.w(TAG, "No music app found")
                    false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open music app", e)
            false
        }
    }
    
    fun setVolumeUp(): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_RAISE,
                AudioManager.FLAG_SHOW_UI
            )
            Log.d(TAG, "Volume increased")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to increase volume", e)
            false
        }
    }
    
    fun setVolumeDown(): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_LOWER,
                AudioManager.FLAG_SHOW_UI
            )
            Log.d(TAG, "Volume decreased")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decrease volume", e)
            false
        }
    }
    
    fun muteVolume(): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_MUTE,
                0
            )
            Log.d(TAG, "Volume muted")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to mute volume", e)
            false
        }
    }
    
    fun unmuteVolume(): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_UNMUTE,
                0
            )
            Log.d(TAG, "Volume unmuted")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to unmute volume", e)
            false
        }
    }
}