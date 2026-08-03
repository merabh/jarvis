import re

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()

target = """fun HomeScreen(viewModel: VoiceViewModel, onNavigateToInsights: () -> Unit = {}, onNavigateToKnowledge: () -> Unit = {}, onNavigateToSettings: () -> Unit = {}) {"""
replacement = """import androidx.compose.material.icons.filled.Shield

@Composable
fun HomeScreen(viewModel: VoiceViewModel, onNavigateToInsights: () -> Unit = {}, onNavigateToKnowledge: () -> Unit = {}, onNavigateToSettings: () -> Unit = {}, onNavigateToSecurity: () -> Unit = {}) {"""
content = content.replace(target, replacement)

target2 = """                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.primary)
                    }"""
replacement2 = """                    IconButton(onClick = onNavigateToSecurity) {
                        Icon(Icons.Default.Shield, contentDescription = "Security", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.primary)
                    }"""
content = content.replace(target2, replacement2)

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)
