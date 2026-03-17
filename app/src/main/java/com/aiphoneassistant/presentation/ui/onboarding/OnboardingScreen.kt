package com.aiphoneassistant.presentation.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aiphoneassistant.presentation.ui.components.PermissionCard
import com.aiphoneassistant.presentation.ui.components.PermissionItem
import com.aiphoneassistant.presentation.ui.components.PermissionStatus

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(uiState.isCompleted) {
        if (uiState.isCompleted) {
            onNavigateToChat()
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (uiState.currentStep) {
            0 -> WelcomeStep(
                onNext = viewModel::nextStep
            )
            1 -> PermissionsStep(
                permissions = uiState.permissions,
                onRequestMicrophone = viewModel::requestMicrophonePermission,
                onRequestOverlay = viewModel::requestOverlayPermission,
                onNext = viewModel::nextStep,
                onBack = viewModel::previousStep,
                canProceed = viewModel.canProceedToNext()
            )
            2 -> AccessibilityStep(
                isEnabled = uiState.permissions["accessibility"] == true,
                onRequestAccessibility = viewModel::requestAccessibilityService,
                onNext = viewModel::nextStep,
                onBack = viewModel::previousStep,
                canProceed = viewModel.canProceedToNext()
            )
            3 -> ApiKeyStep(
                apiKey = uiState.apiKey,
                isValid = uiState.isApiKeyValid,
                onSaveApiKey = viewModel::saveApiKey,
                onComplete = viewModel::completeOnboarding,
                onBack = viewModel::previousStep,
                canProceed = viewModel.canProceedToNext()
            )
        }
    }
}

@Composable
fun WelcomeStep(
    onNext: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Icon(
            imageVector = Icons.Default.SmartToy,
            contentDescription = "AI Assistant",
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Welcome to AI Phone Assistant",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Your personal AI assistant that can control your phone with voice commands in English and Bangla.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Get Started")
        }
    }
}

@Composable
fun PermissionsStep(
    permissions: Map<String, Boolean>,
    onRequestMicrophone: () -> Unit,
    onRequestOverlay: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    Column {
        Text(
            text = "Required Permissions",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = "These permissions are required for the app to function properly.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        val permissionItems = listOf(
            PermissionItem(
                title = "Microphone",
                description = "Required for voice commands",
                status = if (permissions["microphone"] == true) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                icon = Icons.Default.Mic,
                onActionClick = onRequestMicrophone
            ),
            PermissionItem(
                title = "Display over other apps",
                description = "Required for floating bubble",
                status = if (permissions["overlay"] == true) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
                icon = Icons.Default.Visibility,
                onActionClick = onRequestOverlay
            )
        )
        
        permissionItems.forEach { item ->
            PermissionCard(
                title = item.title,
                description = item.description,
                status = item.status,
                icon = item.icon,
                onActionClick = item.onActionClick,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            
            Button(
                onClick = onNext,
                enabled = canProceed
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
fun AccessibilityStep(
    isEnabled: Boolean,
    onRequestAccessibility: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    Column {
        Text(
            text = "Enable Accessibility Service",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = "This service allows the app to control your phone (tap, swipe, type, etc.) without requiring root access.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        PermissionCard(
            title = "Accessibility Service",
            description = "Enables phone control for voice commands",
            status = if (isEnabled) PermissionStatus.GRANTED else PermissionStatus.NOT_GRANTED,
            icon = Icons.Default.Accessibility,
            onActionClick = onRequestAccessibility,
            actionText = "Open Accessibility Settings"
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            
            Button(
                onClick = onNext,
                enabled = canProceed
            ) {
                Text("Next")
            }
        }
    }
}

@Composable
fun ApiKeyStep(
    apiKey: String,
    isValid: Boolean,
    onSaveApiKey: (String) -> Unit,
    onComplete: () -> Unit,
    onBack: () -> Unit,
    canProceed: Boolean
) {
    var keyInput by remember { mutableStateOf(apiKey) }
    
    Column {
        Text(
            text = "OpenAI API Key",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = "Enter your OpenAI API key to enable AI-powered voice command processing. You can get one from platform.openai.com",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        OutlinedTextField(
            value = keyInput,
            onValueChange = { 
                keyInput = it
                onSaveApiKey(it)
            },
            label = { Text("API Key") },
            placeholder = { Text("sk-...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            trailingIcon = {
                if (isValid) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Valid",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
            
            Button(
                onClick = onComplete,
                enabled = canProceed
            ) {
                Text("Complete Setup")
            }
        }
    }
}