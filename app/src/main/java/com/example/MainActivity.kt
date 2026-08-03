package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.modules.ScreenCaptureManager
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.KnowledgeCenterScreen
import com.example.ui.screens.VoiceSettingsScreen
import com.example.ui.screens.SecuritySettingsScreen
import com.example.ui.screens.DiagnosticsScreen
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.SettingsDashboardScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.VoiceViewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val voiceViewModel: VoiceViewModel by viewModels()

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            voiceViewModel.screenCaptureManager.setProjectionData(result.resultCode, result.data!!)
        } else {
            voiceViewModel.screenCaptureManager.clearProjectionData()
        }
        voiceViewModel.onScreenCaptureRequested()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GlobalErrorHandler.initialize()
        enableEdgeToEdge()
        
        lifecycleScope.launch {
            voiceViewModel.requestScreenCapture.collect { request ->
                if (request) {
                    val intent = voiceViewModel.screenCaptureManager.getScreenCaptureIntent()
                    screenCaptureLauncher.launch(intent)
                }
            }
        }

        setContent {
            MyApplicationTheme {
                val isOnboardingComplete by voiceViewModel.isOnboardingComplete.collectAsState()
                var currentScreen by remember { mutableStateOf(if (isOnboardingComplete) "home" else "onboarding") }
                
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (currentScreen == "onboarding") {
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
                        )
                    } else if (currentScreen == "insights") {
                        InsightsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "knowledge") {
                        KnowledgeCenterScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "settings") {
                        VoiceSettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "security") {
                        SecuritySettingsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    } else if (currentScreen == "diagnostics") {
                        DiagnosticsScreen(
                            viewModel = voiceViewModel,
                            onBack = { currentScreen = "home" }
                        )
                    }
                }
            }
        }
    }
}
