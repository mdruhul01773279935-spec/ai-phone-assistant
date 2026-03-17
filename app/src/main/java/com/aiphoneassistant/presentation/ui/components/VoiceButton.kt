package com.aiphoneassistant.presentation.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aiphoneassistant.presentation.theme.AIRed
import com.aiphoneassistant.presentation.theme.AIBlue

enum class VoiceButtonState {
    IDLE,
    LISTENING,
    PROCESSING
}

@Composable
fun VoiceButton(
    state: VoiceButtonState,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_button_animation")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (state == VoiceButtonState.LISTENING) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale_animation"
    )
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (state == VoiceButtonState.PROCESSING) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_animation"
    )
    
    val buttonColor = when (state) {
        VoiceButtonState.IDLE -> AIBlue
        VoiceButtonState.LISTENING -> AIRed
        VoiceButtonState.PROCESSING -> Color.Gray
    }
    
    val icon = when (state) {
        VoiceButtonState.IDLE -> Icons.Default.Mic
        VoiceButtonState.LISTENING -> Icons.Default.Stop
        VoiceButtonState.PROCESSING -> Icons.Default.Mic
    }
    
    FloatingActionButton(
        onClick = {
            when (state) {
                VoiceButtonState.IDLE -> onStartListening()
                VoiceButtonState.LISTENING -> onStopListening()
                VoiceButtonState.PROCESSING -> { /* Do nothing */ }
            }
        },
        modifier = modifier
            .size(56.dp)
            .scale(if (state == VoiceButtonState.LISTENING) scale else 1f),
        shape = CircleShape,
        containerColor = buttonColor,
        contentColor = Color.White
    ) {
        Icon(
            imageVector = icon,
            contentDescription = when (state) {
                VoiceButtonState.IDLE -> "Start voice input"
                VoiceButtonState.LISTENING -> "Stop voice input"
                VoiceButtonState.PROCESSING -> "Processing..."
            },
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun VoiceButtonWithIndicator(
    state: VoiceButtonState,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    modifier: Modifier = Modifier
) {
    VoiceButton(
        state = state,
        onStartListening = onStartListening,
        onStopListening = onStopListening,
        modifier = modifier
    )
}