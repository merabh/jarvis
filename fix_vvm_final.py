with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

bad_str = """        // Monitor STT errors
        viewModelScope.launch {
            voiceManager.sttManager.error.collect { err ->
                if (err != null) {
                    android.util.Log.e("JarvisVoice", "STT Error: $err")
                    if (_wakeWordEnabled.value && _status.value != JarvisStatus.WAITING_FOR_WAKE_WORD) {
                        _status.value = JarvisStatus.WAITING_FOR_WAKE_WORD
                        voiceManager.startWakeWord()
                    } else if (!_wakeWordEnabled.value) {
                        _status.value = JarvisStatus.IDLE
                    }
                }
            }
        }
    }

    fun startListening() {"""

good_str = """        // Monitor STT errors
        viewModelScope.launch {
            voiceManager.sttManager.error.collect { err ->
                if (err != null) {
                    android.util.Log.e("JarvisVoice", "STT Error: $err")
                    if (_wakeWordEnabled.value && _status.value != JarvisStatus.WAITING_FOR_WAKE_WORD) {
                        _status.value = JarvisStatus.WAITING_FOR_WAKE_WORD
                        voiceManager.startWakeWord()
                    } else if (!_wakeWordEnabled.value) {
                        _status.value = JarvisStatus.IDLE
                    }
                }
            }
        }
    }

    fun startListening() {"""

# Wait, the `bad_str` already has `    }` before `fun startListening()`. 
# If it needs ONE MORE brace, let's just add one more brace.
import re
content = re.sub(r"(\s*\})(\s*fun startListening\(\)\s*\{)", r"\1\n    }\2", content)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
