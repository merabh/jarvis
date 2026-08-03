with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

# The incorrect insertion
bad_insert = """    fun toggleContinuousConversation() {
    private val _ttsPitch = MutableStateFlow(0.9f)
    val ttsPitch: StateFlow<Float> = _ttsPitch.asStateFlow()

    private val _ttsSpeed = MutableStateFlow(1.0f)
    val ttsSpeed: StateFlow<Float> = _ttsSpeed.asStateFlow()

    private val _ttsMaleVoice = MutableStateFlow(true)
    val ttsMaleVoice: StateFlow<Boolean> = _ttsMaleVoice.asStateFlow()

    fun updateTTSPitch(pitch: Float) {
        _ttsPitch.value = pitch
        voiceManager.ttsManager.applyVoiceSettings(pitch, _ttsSpeed.value, _ttsMaleVoice.value)
    }

    fun updateTTSSpeed(speed: Float) {
        _ttsSpeed.value = speed
        voiceManager.ttsManager.applyVoiceSettings(_ttsPitch.value, speed, _ttsMaleVoice.value)
    }

    fun toggleTTSVoice() {
        _ttsMaleVoice.value = !_ttsMaleVoice.value
        voiceManager.ttsManager.applyVoiceSettings(_ttsPitch.value, _ttsSpeed.value, _ttsMaleVoice.value)
    }
        _continuousConversationEnabled.value = !_continuousConversationEnabled.value
    }"""

good_insert = """
    private val _ttsPitch = MutableStateFlow(0.9f)
    val ttsPitch: StateFlow<Float> = _ttsPitch.asStateFlow()

    private val _ttsSpeed = MutableStateFlow(1.0f)
    val ttsSpeed: StateFlow<Float> = _ttsSpeed.asStateFlow()

    private val _ttsMaleVoice = MutableStateFlow(true)
    val ttsMaleVoice: StateFlow<Boolean> = _ttsMaleVoice.asStateFlow()

    fun updateTTSPitch(pitch: Float) {
        _ttsPitch.value = pitch
        voiceManager.ttsManager.applyVoiceSettings(pitch, _ttsSpeed.value, _ttsMaleVoice.value)
    }

    fun updateTTSSpeed(speed: Float) {
        _ttsSpeed.value = speed
        voiceManager.ttsManager.applyVoiceSettings(_ttsPitch.value, speed, _ttsMaleVoice.value)
    }

    fun toggleTTSVoice() {
        _ttsMaleVoice.value = !_ttsMaleVoice.value
        voiceManager.ttsManager.applyVoiceSettings(_ttsPitch.value, _ttsSpeed.value, _ttsMaleVoice.value)
    }

    fun toggleContinuousConversation() {
        _continuousConversationEnabled.value = !_continuousConversationEnabled.value
    }"""

content = content.replace(bad_insert, good_insert)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
