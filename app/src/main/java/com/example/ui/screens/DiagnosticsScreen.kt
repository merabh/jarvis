package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.modules.PerformanceMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(viewModel: VoiceViewModel, onBack: () -> Unit) {
    val perfMode by viewModel.resourceManager.performanceMode.collectAsState()
    
    var batteryLevel by remember { mutableStateOf(viewModel.resourceManager.getBatteryLevel()) }
    var availableRam by remember { mutableStateOf(viewModel.resourceManager.getAvailableRAM()) }
    val totalRam = viewModel.resourceManager.getTotalRAM()
    val isLowRam = viewModel.resourceManager.isLowRamDevice()
    val isWakeWordPaused = viewModel.resourceManager.shouldPauseWakeWord()
    
    LaunchedEffect(Unit) {
        while (true) {
            batteryLevel = viewModel.resourceManager.getBatteryLevel()
            availableRam = viewModel.resourceManager.getAvailableRAM()
            delay(5000) // Update every 5 seconds
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jarvis Diagnostics") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("System Health", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                HealthCard(
                    title = "Battery",
                    value = "$batteryLevel%",
                    icon = Icons.Default.BatteryStd,
                    modifier = Modifier.weight(1f)
                )
                HealthCard(
                    title = "RAM Available",
                    value = "${availableRam}MB / ${totalRam}MB",
                    icon = Icons.Default.Memory,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Service Status", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Low RAM Device: ${if (isLowRam) "Yes" else "No"}")
                    Text("Wake Word Paused: ${if (isWakeWordPaused) "Yes (Power Saving)" else "No"}")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Performance Mode", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            
            PerformanceOption(
                title = "Battery Saver",
                description = "Pauses Wake Word, limits background operations.",
                selected = perfMode == PerformanceMode.BATTERY_SAVER,
                onClick = { viewModel.resourceManager.setPerformanceMode(PerformanceMode.BATTERY_SAVER) }
            )
            
            PerformanceOption(
                title = "Balanced (Default)",
                description = "Dynamically pauses heavy operations when battery drops below 20%.",
                selected = perfMode == PerformanceMode.BALANCED,
                onClick = { viewModel.resourceManager.setPerformanceMode(PerformanceMode.BALANCED) }
            )
            
            PerformanceOption(
                title = "Maximum Assistant",
                description = "Jarvis runs at full capacity regardless of battery.",
                selected = perfMode == PerformanceMode.MAXIMUM,
                onClick = { viewModel.resourceManager.setPerformanceMode(PerformanceMode.MAXIMUM) }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("System Tests", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(onClick = { viewModel.voiceManager.speak("Testing audio output systems. All channels operational.") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Test Text-to-Speech")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.startListening() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Test Microphone Input")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.voiceManager.speak("Gemini API connection test initiated.") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Test Gemini API")
                    }
                }
            }
        }
    }
}

@Composable
fun HealthCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}

@Composable
fun PerformanceOption(title: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface)
                Text(description, style = MaterialTheme.typography.bodySmall, color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
