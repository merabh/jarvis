package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceSettingsScreen(viewModel: VoiceViewModel, onBack: () -> Unit) {
    val wakeWordEnabled by viewModel.wakeWordEnabled.collectAsState()
    val continuousConversationEnabled by viewModel.continuousConversationEnabled.collectAsState()
    val ttsPitch by viewModel.ttsPitch.collectAsState()
    val ttsSpeed by viewModel.ttsSpeed.collectAsState()
    val ttsMaleVoice by viewModel.ttsMaleVoice.collectAsState()
    val offlineModeEnabled by viewModel.offlineModeEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voice Settings") },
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
            Text("Conversation Modes", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Wake Word", style = MaterialTheme.typography.titleMedium)
                    Text("Activate Jarvis by saying 'Hey Jarvis'", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = wakeWordEnabled, onCheckedChange = { viewModel.toggleWakeWord() })
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Continuous Conversation", style = MaterialTheme.typography.titleMedium)
                    Text("Jarvis stays active for follow-up questions after speaking", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = continuousConversationEnabled, onCheckedChange = { viewModel.toggleContinuousConversation() })
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Network & Performance", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Force Offline Mode", style = MaterialTheme.typography.titleMedium)
                    Text("Only execute fast local commands. No Gemini API calls.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = offlineModeEnabled, onCheckedChange = { viewModel.toggleOfflineMode() })
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Voice Synthesis", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Male Voice", style = MaterialTheme.typography.titleMedium)
                    Text("Switch between Male and Female voices", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = ttsMaleVoice, onCheckedChange = { viewModel.toggleTTSVoice() })
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Speaking Speed: ${"%.1f".format(ttsSpeed)}x", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = ttsSpeed,
                onValueChange = { viewModel.updateTTSSpeed(it) },
                valueRange = 0.5f..2.0f,
                steps = 14
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Voice Pitch: ${"%.1f".format(ttsPitch)}", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = ttsPitch,
                onValueChange = { viewModel.updateTTSPitch(it) },
                valueRange = 0.5f..2.0f,
                steps = 14
            )

            Spacer(modifier = Modifier.height(32.dp))
            Text("Voice Interruptions", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            Text("You can interrupt Jarvis at any time while he is speaking by tapping the screen or saying 'Stop', 'Wait', or 'Cancel'.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
