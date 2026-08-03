import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """    private val _status = MutableStateFlow(JarvisStatus.IDLE)"""
replacement = """    private val sharedPrefs = application.getSharedPreferences("jarvis_prefs", android.content.Context.MODE_PRIVATE)
    
    private val _isOnboardingComplete = MutableStateFlow(sharedPrefs.getBoolean("onboarding_complete", false))
    val isOnboardingComplete: StateFlow<Boolean> = _isOnboardingComplete.asStateFlow()
    
    fun completeOnboarding() {
        sharedPrefs.edit().putBoolean("onboarding_complete", true).apply()
        _isOnboardingComplete.value = true
    }

    private val _status = MutableStateFlow(JarvisStatus.IDLE)"""

if "isOnboardingComplete" not in content:
    content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
