import re

with open("app/src/main/java/com/example/MainActivity.kt", "r") as f:
    content = f.read()

target = """import com.example.ui.screens.SecuritySettingsScreen"""
replacement = """import com.example.ui.screens.SecuritySettingsScreen
import com.example.ui.screens.DiagnosticsScreen"""
content = content.replace(target, replacement)

target2 = """                            onNavigateToSecurity = { currentScreen = "security" }
                        )"""
replacement2 = """                            onNavigateToSecurity = { currentScreen = "security" },
                            onNavigateToDiagnostics = { currentScreen = "diagnostics" }
                        )"""
content = content.replace(target2, replacement2)

target3 = """                    } else if (currentScreen == "security") {
                        SecuritySettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    }"""
replacement3 = """                    } else if (currentScreen == "security") {
                        SecuritySettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "diagnostics") {
                        DiagnosticsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    }"""
content = content.replace(target3, replacement3)

with open("app/src/main/java/com/example/MainActivity.kt", "w") as f:
    f.write(content)
