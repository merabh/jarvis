package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.JarvisOrb
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: VoiceViewModel,
    onNavigateToInsights: () -> Unit = {},
    onNavigateToKnowledge: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToActivity: () -> Unit = {}
) {
    val status by viewModel.status.collectAsState()
    val isOnline by viewModel.networkMonitor.isOnline.collectAsState()
    val offlineModeEnabled by viewModel.offlineModeEnabled.collectAsState()
    val context = LocalContext.current
    
    var batteryLevel by remember { mutableStateOf(viewModel.resourceManager.getBatteryLevel()) }
    
    LaunchedEffect(Unit) {
        while(true) {
            batteryLevel = viewModel.resourceManager.getBatteryLevel()
            delay(60000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("J.A.R.V.I.S.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 2.sp) 
                },
                actions = {
                    IconButton(onClick = onNavigateToActivity) {
                        Icon(Icons.Default.History, contentDescription = "Activity", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Orb Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                contentAlignment = Alignment.Center
            ) {
                JarvisOrb(status = status)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Status Text
            Text(
                text = status.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                letterSpacing = 4.sp
            )
            Text(
                text = if (isOnline && !offlineModeEnabled) "SYSTEM ONLINE" else "OFFLINE MODE",
                style = MaterialTheme.typography.labelMedium,
                color = if (isOnline && !offlineModeEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                letterSpacing = 2.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickActionButton(
                    icon = if (status == JarvisStatus.LISTENING || status == JarvisStatus.WAKE_WORD_DETECTED) Icons.Default.MicOff else Icons.Default.Mic,
                    label = if (status == JarvisStatus.LISTENING || status == JarvisStatus.WAKE_WORD_DETECTED) "Stop" else "Listen",
                    onClick = { 
                        if (status == JarvisStatus.LISTENING || status == JarvisStatus.WAKE_WORD_DETECTED) {
                            viewModel.stopListening()
                        } else {
                            viewModel.startListening()
                        }
                    }
                )
                QuickActionButton(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    label = "Chat",
                    onClick = { /* Could open a text input dialog */ }
                )
                QuickActionButton(
                    icon = Icons.Default.StopCircle,
                    label = "Halt",
                    onClick = { viewModel.voiceManager.ttsManager.stop() }
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Smart Widgets
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SmartWidget(
                    title = "System Status",
                    icon = Icons.Default.Memory,
                    content = "Battery: $batteryLevel%\nMemory: Optimal"
                )
                
                SmartWidget(
                    title = "Recent Automation",
                    icon = Icons.Default.AutoAwesome,
                    content = "Study Mode activated at 8:00 AM",
                    onClick = onNavigateToActivity
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedIconButton(
            onClick = onClick,
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
            colors = IconButtonDefaults.outlinedIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SmartWidget(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
        onClick = { onClick?.invoke() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text(content, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
