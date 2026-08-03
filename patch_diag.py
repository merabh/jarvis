import re

with open("app/src/main/java/com/example/ui/screens/DiagnosticsScreen.kt", "r") as f:
    content = f.read()

target = """            PerformanceOption(
                title = "Maximum Assistant",
                description = "Jarvis runs at full capacity regardless of battery.",
                selected = perfMode == PerformanceMode.MAXIMUM,
                onClick = { viewModel.resourceManager.setPerformanceMode(PerformanceMode.MAXIMUM) }
            )"""

replacement = """            PerformanceOption(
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
                    Button(onClick = { viewModel.processCommand("Ping Gemini API") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Test Gemini API")
                    }
                }
            }"""

if "Test Text-to-Speech" not in content:
    content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/DiagnosticsScreen.kt", "w") as f:
    f.write(content)
