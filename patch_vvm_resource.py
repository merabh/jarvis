import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """    val networkMonitor = com.example.modules.NetworkMonitor(application)"""
replacement = """    val networkMonitor = com.example.modules.NetworkMonitor(application)
    val resourceManager = com.example.modules.ResourceManager(application)"""
content = content.replace(target, replacement)

target2 = """        viewModelScope.launch {
            voiceManager.wakeWordManager.wakeWordDetected.collect { detected ->
                if (detected) {
                    _status.value = JarvisStatus.WAKE_WORD_DETECTED
                    voiceManager.speak("Yes sir, I'm listening.")
                }
            }
        }"""
replacement2 = """        viewModelScope.launch {
            voiceManager.wakeWordManager.wakeWordDetected.collect { detected ->
                if (detected) {
                    if (resourceManager.shouldPauseWakeWord()) {
                        // Suppress wake word if battery mode demands it
                        // (Ideally we would pause the recognizer entirely, but we handle it here for logic flow)
                    } else {
                        _status.value = JarvisStatus.WAKE_WORD_DETECTED
                        voiceManager.speak("Yes sir, I'm listening.")
                    }
                }
            }
        }"""
content = content.replace(target2, replacement2)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
