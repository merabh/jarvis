package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.modules.SmartSuggestion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(viewModel: VoiceViewModel, onBack: () -> Unit) {
    val suggestions by viewModel.proactiveAssistantManager.suggestions.collectAsState()
    val proactiveEnabled by viewModel.proactiveAssistantManager.proactiveEnabled.collectAsState()
    val reminders by viewModel.smartReminderManager.reminders.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jarvis Insights") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                },
                actions = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Proactive Mode", style = MaterialTheme.typography.bodySmall)
                        Switch(
                            checked = proactiveEnabled,
                            onCheckedChange = { viewModel.proactiveAssistantManager.setProactiveEnabled(it) },
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Text(
                    "Smart Suggestions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            
            if (suggestions.isEmpty()) {
                item {
                    Text("No new suggestions at the moment.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(suggestions) { suggestion ->
                    SuggestionCard(
                        suggestion = suggestion,
                        onExecute = { 
                            viewModel.executeTextCommand(suggestion.actionCommand)
                            viewModel.proactiveAssistantManager.removeSuggestion(suggestion.id)
                            onBack() // return to main screen to see execution
                        },
                        onDismiss = { viewModel.proactiveAssistantManager.removeSuggestion(suggestion.id) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Active Reminders",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
            
            if (reminders.isEmpty()) {
                item {
                    Text("No active reminders.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(reminders) { reminder ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(reminder.text, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.smartReminderManager.removeReminder(reminder.id) }) {
                                Icon(Icons.Default.Check, contentDescription = "Complete")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun SuggestionCard(suggestion: SmartSuggestion, onExecute: () -> Unit, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(suggestion.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(suggestion.description, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) {
                    Text("Dismiss")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = onExecute) {
                    Text("Execute")
                }
            }
        }
    }
}
