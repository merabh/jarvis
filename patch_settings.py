import re

with open("app/src/main/java/com/example/ui/screens/VoiceSettingsScreen.kt", "r") as f:
    content = f.read()

target = """    val ttsMaleVoice by viewModel.ttsMaleVoice.collectAsState()"""

replacement = """    val ttsMaleVoice by viewModel.ttsMaleVoice.collectAsState()
    val offlineModeEnabled by viewModel.offlineModeEnabled.collectAsState()"""

content = content.replace(target, replacement)

target2 = """            Spacer(modifier = Modifier.height(32.dp))
            Text("Voice Synthesis", style = MaterialTheme.typography.titleLarge)"""

replacement2 = """            Spacer(modifier = Modifier.height(32.dp))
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
            Text("Voice Synthesis", style = MaterialTheme.typography.titleLarge)"""

content = content.replace(target2, replacement2)

with open("app/src/main/java/com/example/ui/screens/VoiceSettingsScreen.kt", "w") as f:
    f.write(content)
