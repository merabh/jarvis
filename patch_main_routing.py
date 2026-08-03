import re

with open("app/src/main/java/com/example/MainActivity.kt", "r") as f:
    content = f.read()

target = """import com.example.ui.screens.DiagnosticsScreen"""
replacement = """import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.SettingsDashboardScreen
import com.example.ui.screens.OnboardingScreen"""

content = content.replace(target, replacement)

target2 = """                var currentScreen by remember { mutableStateOf("home") }"""
replacement2 = """                val isOnboardingComplete by voiceViewModel.isOnboardingComplete.collectAsState()
                var currentScreen by remember { mutableStateOf(if (isOnboardingComplete) "home" else "onboarding") }"""

content = content.replace(target2, replacement2)

target3 = """                    if (currentScreen == "home") {
                        HomeScreen(
                            viewModel = voiceViewModel,
                            onNavigateToInsights = { currentScreen = "insights" },
                            onNavigateToKnowledge = { currentScreen = "knowledge" },
                            onNavigateToSettings = { currentScreen = "settings" },
                            onNavigateToSecurity = { currentScreen = "security" },
                            onNavigateToDiagnostics = { currentScreen = "diagnostics" }
                        )"""
replacement3 = """                    if (currentScreen == "onboarding") {
                        OnboardingScreen(
                            viewModel = voiceViewModel,
                            onComplete = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "home") {
                        HomeScreen(
                            viewModel = voiceViewModel,
                            onNavigateToInsights = { currentScreen = "insights" },
                            onNavigateToKnowledge = { currentScreen = "knowledge" },
                            onNavigateToSettings = { currentScreen = "settings_dashboard" },
                            onNavigateToActivity = { currentScreen = "activity" }
                        )
                    } else if (currentScreen == "activity") {
                        ActivityScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "settings_dashboard") {
                        SettingsDashboardScreen(
                            onBack = { currentScreen = "home" },
                            onNavigateToVoiceSettings = { currentScreen = "settings" },
                            onNavigateToKnowledge = { currentScreen = "knowledge" },
                            onNavigateToSecurity = { currentScreen = "security" },
                            onNavigateToDiagnostics = { currentScreen = "diagnostics" }
                        )"""

content = content.replace(target3, replacement3)

with open("app/src/main/java/com/example/MainActivity.kt", "w") as f:
    f.write(content)
