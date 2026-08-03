import re

with open("app/src/main/java/com/example/MainActivity.kt", "r") as f:
    content = f.read()

target = """import com.example.ui.screens.VoiceSettingsScreen"""
replacement = """import com.example.ui.screens.VoiceSettingsScreen
import com.example.ui.screens.SecuritySettingsScreen"""
content = content.replace(target, replacement)

target2 = """                            onNavigateToSettings = { currentScreen = "settings" }
                        )"""
replacement2 = """                            onNavigateToSettings = { currentScreen = "settings" },
                            onNavigateToSecurity = { currentScreen = "security" }
                        )"""
content = content.replace(target2, replacement2)

target3 = """                    } else if (currentScreen == "settings") {
                        VoiceSettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    }"""
replacement3 = """                    } else if (currentScreen == "settings") {
                        VoiceSettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "security") {
                        SecuritySettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    }"""
content = content.replace(target3, replacement3)

with open("app/src/main/java/com/example/MainActivity.kt", "w") as f:
    f.write(content)
