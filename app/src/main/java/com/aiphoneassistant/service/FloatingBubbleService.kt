package com.aiphoneassistant.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.*
import android.widget.ImageView
import androidx.core.app.NotificationCompat
import com.aiphoneassistant.R
import com.aiphoneassistant.presentation.MainActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FloatingBubbleService : Service() {
    
    companion object {
        private const val TAG = "FloatingBubbleService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "floating_bubble_channel"
        
        fun start(context: Context) {
            if (canDrawOverlays(context)) {
                val intent = Intent(context, FloatingBubbleService::class.java)
                context.startForegroundService(intent)
            }
        }
        
        fun stop(context: Context) {
            val intent = Intent(context, FloatingBubbleService::class.java)
            context.stopService(intent)
        }
        
        fun canDrawOverlays(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.canDrawOverlays(context)
            } else {
                true
            }
        }
    }
    
    private var windowManager: WindowManager? = null
    private var floatingView: View? = null
    private var bubbleImageView: ImageView? = null
    
    private var isListening = false
    private var isProcessing = false
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createFloatingBubble()
        Log.d(TAG, "Floating bubble service created")
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification())
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        removeFloatingBubble()
        Log.d(TAG, "Floating bubble service destroyed")
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "AI Assistant Overlay",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows floating bubble for voice commands"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("AI Assistant Active")
            .setContentText("Tap the floating bubble to give voice commands")
            .setSmallIcon(R.drawable.ic_assistant)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(
                R.drawable.ic_mic,
                "Voice Command",
                createVoiceCommandIntent()
            )
            .addAction(
                R.drawable.ic_close,
                "Stop",
                createStopServiceIntent()
            )
            .build()
    }
    
    private fun createVoiceCommandIntent(): PendingIntent {
        val intent = Intent("com.aiphoneassistant.VOICE_COMMAND")
        return PendingIntent.getBroadcast(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    
    private fun createStopServiceIntent(): PendingIntent {
        val intent = Intent(this, FloatingBubbleService::class.java).apply {
            action = "STOP_SERVICE"
        }
        return PendingIntent.getService(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
    
    private fun createFloatingBubble() {
        try {
            floatingView = LayoutInflater.from(this).inflate(R.layout.floating_bubble, null)
            bubbleImageView = floatingView?.findViewById(R.id.bubble_image)
            
            val layoutParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                        WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 100
                y = 100
            }
            
            setupBubbleInteractions()
            windowManager?.addView(floatingView, layoutParams)
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create floating bubble", e)
        }
    }
    
    private fun setupBubbleInteractions() {
        floatingView?.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var isDragging = false
            
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        val params = floatingView?.layoutParams as? WindowManager.LayoutParams
                        initialX = params?.x ?: 0
                        initialY = params?.y ?: 0
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isDragging = false
                        return true
                    }
                    
                    MotionEvent.ACTION_MOVE -> {
                        val deltaX = event.rawX - initialTouchX
                        val deltaY = event.rawY - initialTouchY
                        
                        if (!isDragging && (Math.abs(deltaX) > 10 || Math.abs(deltaY) > 10)) {
                            isDragging = true
                        }
                        
                        if (isDragging) {
                            val params = floatingView?.layoutParams as? WindowManager.LayoutParams
                            params?.x = initialX + deltaX.toInt()
                            params?.y = initialY + deltaY.toInt()
                            windowManager?.updateViewLayout(floatingView, params)
                        }
                        return true
                    }
                    
                    MotionEvent.ACTION_UP -> {
                        if (!isDragging) {
                            // Single tap - start voice command
                            onBubbleTapped()
                        }
                        isDragging = false
                        return true
                    }
                }
                return false
            }
        })
        
        floatingView?.setOnLongClickListener {
            // Long press - open main app
            openMainApp()
            true
        }
    }
    
    private fun onBubbleTapped() {
        Log.d(TAG, "Bubble tapped - starting voice command")
        
        // Send broadcast to trigger voice command
        val intent = Intent("com.aiphoneassistant.VOICE_COMMAND")
        sendBroadcast(intent)
        
        // Update bubble appearance
        setBubbleState(BubbleState.LISTENING)
    }
    
    private fun openMainApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }
    
    private fun removeFloatingBubble() {
        floatingView?.let { view ->
            windowManager?.removeView(view)
            floatingView = null
        }
    }
    
    enum class BubbleState {
        IDLE,
        LISTENING,
        PROCESSING
    }
    
    fun setBubbleState(state: BubbleState) {
        bubbleImageView?.let { imageView ->
            when (state) {
                BubbleState.IDLE -> {
                    imageView.setImageResource(R.drawable.ic_assistant)
                    imageView.alpha = 0.8f
                    imageView.clearAnimation()
                }
                BubbleState.LISTENING -> {
                    imageView.setImageResource(R.drawable.ic_mic_active)
                    imageView.alpha = 1.0f
                    startPulseAnimation(imageView)
                }
                BubbleState.PROCESSING -> {
                    imageView.setImageResource(R.drawable.ic_processing)
                    imageView.alpha = 1.0f
                    startSpinAnimation(imageView)
                }
            }
        }
        
        isListening = state == BubbleState.LISTENING
        isProcessing = state == BubbleState.PROCESSING
    }
    
    private fun startPulseAnimation(view: ImageView) {
        // Simple alpha animation for pulse effect
        val animator = android.animation.ValueAnimator.ofFloat(0.5f, 1.0f).apply {
            duration = 1000
            repeatCount = android.animation.ValueAnimator.INFINITE
            repeatMode = android.animation.ValueAnimator.REVERSE
            addUpdateListener { animation ->
                view.alpha = animation.animatedValue as Float
            }
        }
        animator.start()
    }
    
    private fun startSpinAnimation(view: ImageView) {
        // Rotation animation for processing
        val animator = android.animation.ObjectAnimator.ofFloat(view, "rotation", 0f, 360f).apply {
            duration = 1000
            repeatCount = android.animation.ValueAnimator.INFINITE
        }
        animator.start()
    }
}