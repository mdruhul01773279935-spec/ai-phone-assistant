package com.aiphoneassistant.presentation.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aiphoneassistant.presentation.theme.ActiveColor
import com.aiphoneassistant.presentation.theme.InactiveColor
import com.aiphoneassistant.presentation.theme.ErrorColor

enum class PermissionStatus {
    GRANTED,
    NOT_GRANTED,
    ERROR
}

@Composable
fun PermissionCard(
    title: String,
    description: String,
    status: PermissionStatus,
    icon: ImageVector,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    actionText: String = "Grant Permission"
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = when (status) {
                        PermissionStatus.GRANTED -> ActiveColor
                        PermissionStatus.NOT_GRANTED -> InactiveColor
                        PermissionStatus.ERROR -> ErrorColor
                    },
                    modifier = Modifier.size(24.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                
                // Status indicator
                Icon(
                    imageVector = when (status) {
                        PermissionStatus.GRANTED -> Icons.Default.CheckCircle
                        PermissionStatus.NOT_GRANTED -> Icons.Default.RadioButtonUnchecked
                        PermissionStatus.ERROR -> Icons.Default.Error
                    },
                    contentDescription = status.name,
                    tint = when (status) {
                        PermissionStatus.GRANTED -> ActiveColor
                        PermissionStatus.NOT_GRANTED -> InactiveColor
                        PermissionStatus.ERROR -> ErrorColor
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            
            if (status != PermissionStatus.GRANTED) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (status) {
                            PermissionStatus.NOT_GRANTED -> MaterialTheme.colorScheme.primary
                            PermissionStatus.ERROR -> ErrorColor
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text(text = actionText)
                }
            }
        }
    }
}

@Composable
fun PermissionsList(
    permissions: List<PermissionItem>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(permissions.size) { index ->
            val permission = permissions[index]
            PermissionCard(
                title = permission.title,
                description = permission.description,
                status = permission.status,
                icon = permission.icon,
                onActionClick = permission.onActionClick,
                actionText = permission.actionText
            )
        }
    }
}

data class PermissionItem(
    val title: String,
    val description: String,
    val status: PermissionStatus,
    val icon: ImageVector,
    val onActionClick: () -> Unit,
    val actionText: String = "Grant Permission"
)

// Import LazyColumn
import androidx.compose.foundation.lazy.LazyColumn