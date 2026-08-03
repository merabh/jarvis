import re

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()

target = """    val status by viewModel.status.collectAsState()"""

replacement = """    val status by viewModel.status.collectAsState()
    val isOnline by viewModel.networkMonitor.isOnline.collectAsState()
    val offlineModeEnabled by viewModel.offlineModeEnabled.collectAsState()"""

content = content.replace(target, replacement)

target2 = """            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {"""

replacement2 = """            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (!isOnline || offlineModeEnabled) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = if (offlineModeEnabled) "Offline Mode Enabled" else "No Internet Connection",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }"""

content = content.replace(target2, replacement2)

# Also fix the deprecated icon warning
content = content.replace("Icons.Filled.LibraryBooks", "androidx.compose.material.icons.automirrored.filled.LibraryBooks")
content = content.replace("Icons.Default.LibraryBooks", "androidx.compose.material.icons.automirrored.filled.LibraryBooks")

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)
