package com.aiphoneassistant.presentation.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.aiphoneassistant.presentation.ui.components.ChatBubble
import com.aiphoneassistant.presentation.ui.components.TypingIndicator
import com.aiphoneassistant.presentation.ui.components.VoiceButton
import com.aiphoneassistant.presentation.ui.components.VoiceButtonState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    
    // Auto-scroll to bottom when new messages arrive
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }
    
    // Update text field with voice input
    LaunchedEffect(uiState.currentInput) {
        if (uiState.currentInput.isNotEmpty()) {
            textFieldValue = textFieldValue.copy(text = uiState.currentInput)
        }
    }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("AI Assistant") },
            actions = {
                IconButton(onClick = onNavigateToSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
                IconButton(onClick = { viewModel.clearConversation() }) {
                    Icon(Icons.Default.Menu, contentDescription = "Clear Chat")
                }
            }
        )
        
        // Messages List
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(vertical = 8.dp),
            reverseLayout = false
        ) {
            items(uiState.messages) { message ->
                ChatBubble(message = message)
            }
            
            // Show typing indicator
            if (uiState.isTyping) {
                item {
                    TypingIndicator()
                }
            }
        }
        
        // Error display
        uiState.error?.let { error ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = error,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        
        // Input Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Voice Button
                val voiceButtonState = when {
                    uiState.isListening -> VoiceButtonState.LISTENING
                    uiState.isProcessing -> VoiceButtonState.PROCESSING
                    else -> VoiceButtonState.IDLE
                }
                
                VoiceButton(
                    state = voiceButtonState,
                    onStartListening = { 
                        keyboardController?.hide()
                        viewModel.startVoiceInput() 
                    },
                    onStopListening = { viewModel.stopVoiceInput() },
                    modifier = Modifier.padding(end = 8.dp)
                )
                
                // Text Input
                OutlinedTextField(
                    value = textFieldValue,
                    onValueChange = { 
                        textFieldValue = it
                        viewModel.updateInput(it.text)
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type your message...") },
                    singleLine = true,
                    enabled = !uiState.isProcessing && !uiState.isListening,
                    trailingIcon = {
                        if (textFieldValue.text.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    viewModel.sendMessage(textFieldValue.text)
                                    textFieldValue = TextFieldValue("")
                                    keyboardController?.hide()
                                },
                                enabled = !uiState.isProcessing && !uiState.isListening
                            ) {
                                Icon(Icons.Default.Send, contentDescription = "Send")
                            }
                        }
                    }
                )
            }
        }
        
        // Status indicator
        if (uiState.isListening || uiState.isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        uiState.isListening -> "🎤 Listening..."
                        uiState.isProcessing -> "⚙️ Processing..."
                        else -> ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}