package com.example.ui.screens

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.voice.VoiceManager
import com.example.modules.AppManager
import com.example.modules.DeviceControlManager
import com.example.modules.CommunicationManager
import com.example.modules.NotificationRepository
import com.example.modules.ScreenCaptureManager
import com.example.db.MemoryDatabase
import com.example.db.MemoryRepository
import com.example.db.RoutineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import java.io.ByteArrayOutputStream

class VoiceViewModel(application: Application) : AndroidViewModel(application) {
    val proactiveAssistantManager = com.example.modules.ProactiveAssistantManager(application)
    val smartReminderManager = com.example.modules.SmartReminderManager()
    val voiceManager = VoiceManager(application)
    private val appManager = AppManager(application)
    private val deviceControlManager = DeviceControlManager(application)
    private val communicationManager = CommunicationManager(application)
    val screenCaptureManager = ScreenCaptureManager(application)
    
    private val memoryDatabase = MemoryDatabase.getDatabase(application)
    private val memoryDao = memoryDatabase.memoryDao()
    private val memoryRepository = MemoryRepository(memoryDao)
    
    private val routineDao = memoryDatabase.routineDao()
    private val routineRepository = RoutineRepository(routineDao)
    
    private val commandDao = memoryDatabase.commandDao()
    private val commandRepository = com.example.db.CommandRepository(commandDao)
    private val localCommandEngine = com.example.modules.LocalCommandEngine(commandRepository)
    
    val networkMonitor = com.example.modules.NetworkMonitor(application)
    val resourceManager = com.example.modules.ResourceManager(application)
    
    private val securityLogDao = memoryDatabase.securityLogDao()
    val securityManager = com.example.modules.SecurityManager(application, securityLogDao)
    
    private val _offlineModeEnabled = MutableStateFlow(false)
    val offlineModeEnabled: StateFlow<Boolean> = _offlineModeEnabled.asStateFlow()
    
    fun toggleOfflineMode() {
        _offlineModeEnabled.value = !_offlineModeEnabled.value
   }

    val allRoutines = routineRepository.allRoutines
    private val knowledgeDao = memoryDatabase.knowledgeDao()
    private val knowledgeRepository = com.example.db.KnowledgeRepository(knowledgeDao)
    val knowledgeManager = com.example.modules.KnowledgeManager(application, knowledgeRepository)
    
    val knowledgeDocumentNames: StateFlow<List<String>> = 
        knowledgeRepository.allDocumentNames.stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Lazily, emptyList())

    suspend fun importDocument(uri: android.net.Uri): Boolean {
        return knowledgeManager.importDocument(uri)
   }
    
    fun deleteDocument(fileName: String) {
        viewModelScope.launch {
            knowledgeRepository.deleteDocument(fileName)
       }
   }
    
    fun clearAllKnowledge() {
        viewModelScope.launch {
            knowledgeRepository.clearAll()
       }
   }

    private val sharedPrefs = application.getSharedPreferences("jarvis_prefs", android.content.Context.MODE_PRIVATE)
    
    private val _isOnboardingComplete = MutableStateFlow(sharedPrefs.getBoolean("onboarding_complete", false))
    val isOnboardingComplete: StateFlow<Boolean> = _isOnboardingComplete.asStateFlow()
    
    fun completeOnboarding() {
        sharedPrefs.edit().putBoolean("onboarding_complete", true).apply()
        _isOnboardingComplete.value = true
   }

    private val _status = MutableStateFlow(JarvisStatus.IDLE)
    val status: StateFlow<JarvisStatus> = _status.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("0", "Namaste! I am Jarvis. How can I help you today?", false)
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _voicePitch = MutableStateFlow(0.9f)
    val voicePitch: StateFlow<Float> = _voicePitch.asStateFlow()

    private val _voiceSpeed = MutableStateFlow(1.0f)
    val voiceSpeed: StateFlow<Float> = _voiceSpeed.asStateFlow()
    
    private val _isMaleVoice = MutableStateFlow(true)
    val isMaleVoice: StateFlow<Boolean> = _isMaleVoice.asStateFlow()
    
    private val _wakeWordEnabled = MutableStateFlow(false)
    private val _continuousConversationEnabled = MutableStateFlow(true)
    val continuousConversationEnabled: StateFlow<Boolean> = _continuousConversationEnabled.asStateFlow()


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
   }
    val wakeWordEnabled: StateFlow<Boolean> = _wakeWordEnabled.asStateFlow()
    fun toggleWakeWord() {
        _wakeWordEnabled.value = !_wakeWordEnabled.value
   }

    // Used to signal MainActivity to launch projection intent
    private val _requestScreenCapture = MutableStateFlow(false)
    val requestScreenCapture: StateFlow<Boolean> = _requestScreenCapture.asStateFlow()

    fun triggerScreenCaptureRequest() {
        _requestScreenCapture.value = true
   }

    fun onScreenCaptureRequested() {
        _requestScreenCapture.value = false
   }

    fun updateVoiceSettings(pitch: Float, speed: Float, isMale: Boolean) {
        _voicePitch.value = pitch
        _voiceSpeed.value = speed
        _isMaleVoice.value = isMale
        voiceManager.ttsManager.applyVoiceSettings(pitch, speed, isMale)
   }

    fun testVoice() {
        voiceManager.ttsManager.applyVoiceSettings(_voicePitch.value, _voiceSpeed.value, _isMaleVoice.value)
        voiceManager.speak("This is a test of my current voice configuration.")
   }

    fun updateWakeWordEnabled(enabled: Boolean) {
        _wakeWordEnabled.value = enabled
        if (enabled && _status.value == JarvisStatus.IDLE) {
            _status.value = JarvisStatus.WAITING_FOR_WAKE_WORD
            voiceManager.startWakeWord()
       } else if (!enabled && _status.value == JarvisStatus.WAITING_FOR_WAKE_WORD) {
            _status.value = JarvisStatus.IDLE
            voiceManager.stopWakeWord()
       } else if (!enabled) {
            voiceManager.stopWakeWord()
       }
   }

    init {
        viewModelScope.launch { localCommandEngine.loadCommands() }
        // Start proactive checker
        viewModelScope.launch {
            while(true) {
                proactiveAssistantManager.checkTimeBasedSuggestions()
                delay(60 * 1000) // check every minute
           }
       }
        viewModelScope.launch { routineRepository.seedDefaultRoutines() }
        // Monitor Wake Word
        viewModelScope.launch {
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
       }
        
        // Collect STT text
        viewModelScope.launch {
            voiceManager.sttManager.spokenText.collect { text ->
                if (text.isNotBlank()) {
                    addMessage(text, true)
                    processUserQuery(text)
               }
           }
       }

        // Monitor STT status
        viewModelScope.launch {
            voiceManager.sttManager.isListening.collect { isListening ->
                if (isListening) {
                    _status.value = JarvisStatus.LISTENING
               } else if (_status.value == JarvisStatus.LISTENING) {
                    if (_wakeWordEnabled.value) {
                        _status.value = JarvisStatus.WAITING_FOR_WAKE_WORD
                        voiceManager.startWakeWord()
                   } else {
                        _status.value = JarvisStatus.IDLE
                   }
               }
           }
       }
        
        // Monitor TTS status
        viewModelScope.launch {
            voiceManager.ttsManager.isSpeaking.collect { isSpeaking ->
                if (isSpeaking) {
                    if (_status.value != JarvisStatus.WAKE_WORD_DETECTED) {
                        _status.value = JarvisStatus.SPEAKING
                   }
               } else if (!isSpeaking) {
                    if (_status.value == JarvisStatus.WAKE_WORD_DETECTED) {
                        startListening()
                   } else if (_status.value == JarvisStatus.SPEAKING) {
                        if (_continuousConversationEnabled.value) {
                            startListening()
                       } else if (_wakeWordEnabled.value) {
                            _status.value = JarvisStatus.WAITING_FOR_WAKE_WORD
                            voiceManager.startWakeWord()
                       } else {
                            _status.value = JarvisStatus.IDLE
                       }

               }
           }
       }

        // Monitor STT errors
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
   }

    fun startListening() {
        voiceManager.startListening()
   }

    fun stopListening() {
        voiceManager.stopListening()
   }

    fun executeTextCommand(text: String) {
        addMessage(text, true)
        processUserQuery(text)
   }
    fun toggleListening() {
        if (_status.value == JarvisStatus.LISTENING) {
            stopListening()
       } else {
            startListening()
       }
   }

    private fun addMessage(text: String, isUser: Boolean) {
        val newMessage = ChatMessage(
            id = System.currentTimeMillis().toString(),
            text = text,
            isUser = isUser
        )
        _messages.value = listOf(newMessage) + _messages.value
   }

    private val aiRepository = com.example.api.AIRepository()

    private suspend fun bitmapToBase64(bitmap: Bitmap): String = withContext(kotlinx.coroutines.Dispatchers.Default) {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
   }

    private fun processUserQuery(query: String) {
        _status.value = JarvisStatus.THINKING
        
        viewModelScope.launch {
            // Check for pending security confirmations
            if (securityManager.pendingAction != null) {
                val p = securityManager.pendingAction!!
                val lowerQ = query.lowercase().trim()
                if (lowerQ == "yes" || lowerQ.contains("yes") || lowerQ.contains("continue") || lowerQ.contains("do it")) {
                    securityManager.pendingAction = null
                    securityManager.logAction(p.actionType, p.parameters, p.riskLevel, "CONFIRMED")
                    executeAction(p.actionType, p.parameters, p.originalResponse)
                    
                    val resText = p.originalResponse.responseText
                    if (resText.isNotEmpty()) {
                        addMessage(resText, false)
                        voiceManager.speak(resText)
                   } else {
                        addMessage("Action confirmed and executed.", false)
                        voiceManager.speak("Action confirmed and executed.")
                   }
                    _status.value = JarvisStatus.IDLE
                    return@launch
               } else if (lowerQ == "no" || lowerQ.contains("no") || lowerQ.contains("cancel") || lowerQ.contains("stop")) {
                    securityManager.pendingAction = null
                    securityManager.logAction(p.actionType, p.parameters, p.riskLevel, "DENIED")
                    addMessage("Action cancelled.", false)
                    voiceManager.speak("Action cancelled.")
                    _status.value = JarvisStatus.IDLE
                    return@launch
               }
           }

            // First check local command engine
            val localResponse = localCommandEngine.processQuery(query)
            if (localResponse != null) {
                var localBlocked = false
                for (actionObj in localResponse.actionList) {
                    val risk = securityManager.evaluateRisk(actionObj.action)
                    if (securityManager.requiresConfirmation(risk)) {
                        securityManager.pendingAction = com.example.modules.PendingAction(actionObj.action, actionObj.parameter, risk, localResponse)
                        val confirmMsg = "Sir, this action requires confirmation. Do you want me to proceed with ${actionObj.action}?"
                        addMessage(confirmMsg, false)
                        voiceManager.speak(confirmMsg)
                        _status.value = JarvisStatus.IDLE
                        localBlocked = true
                        break
                   }
               }
                
                if (!localBlocked) {
                    for (actionObj in localResponse.actionList) {
                        val risk = securityManager.evaluateRisk(actionObj.action)
                        securityManager.logAction(actionObj.action, actionObj.parameter, risk, "EXECUTED")
                        executeAction(actionObj.action, actionObj.parameter, localResponse)
                   }
                    if (localResponse.responseText.isNotEmpty()) {
                        addMessage(localResponse.responseText, false)
                        voiceManager.speak(localResponse.responseText)
                   }
               }
                return@launch
           }
            
            // If offline mode is forced, or network is down, we cannot reach Gemini
            if (_offlineModeEnabled.value || !networkMonitor.isOnline.value) {
                val errorMsg = "I am currently offline sir, and cannot process complex queries."
                addMessage(errorMsg, false)
                voiceManager.speak(errorMsg)
                _status.value = JarvisStatus.IDLE
                return@launch
           }

            // Check if user is asking about the screen
            val isScreenQuery = query.lowercase().contains("screen") || query.lowercase().contains("click")
            var imageBase64: String? = null
            
            if (isScreenQuery && ScreenCaptureManager.isPermissionGranted) {
                val bitmap = screenCaptureManager.captureScreen()
                if (bitmap != null) {
                    imageBase64 = bitmapToBase64(bitmap)
                    bitmap.recycle() // free memory
               } else {
                    addMessage("Screen capture failed.", false)
               }
           } else if (isScreenQuery && !ScreenCaptureManager.isPermissionGranted) {
                addMessage("Please enable Screen Vision permission first.", false)
                voiceManager.speak("Please enable Screen Vision permission first sir.")
                _status.value = JarvisStatus.IDLE
                return@launch
           }

            var knowledgeContext = ""
            if (query.lowercase().contains("document") || 
                query.lowercase().contains("notes") || 
                query.lowercase().contains("pdf") || 
                query.lowercase().contains("search") || 
                query.lowercase().contains("file")) {
                val chunks = knowledgeRepository.searchKnowledge(query)
                if (chunks.isNotEmpty()) {
                    knowledgeContext = chunks.joinToString("\n---\n") { 
                        "Source: ${it.fileName}\nContent: ${it.contentChunk}"
                   }
               }
           }
            val memoryContext = memoryRepository.getMemoryContextString()
            val notificationContext = NotificationRepository.getNotificationsContextString()
            val aiResponse = aiRepository.generateResponse(query, _messages.value, memoryContext, notificationContext, knowledgeContext, imageBase64)
            
            // Check security for actions
            var blockedBySecurity = false
            for (actionObj in aiResponse.actionList) {
                val risk = securityManager.evaluateRisk(actionObj.action)
                if (securityManager.requiresConfirmation(risk)) {
                    securityManager.pendingAction = com.example.modules.PendingAction(actionObj.action, actionObj.parameter, risk, aiResponse)
                    val confirmMsg = "Sir, this action requires confirmation. Do you want me to proceed with ${actionObj.action}?"
                    addMessage(confirmMsg, false)
                    voiceManager.speak(confirmMsg)
                    _status.value = JarvisStatus.IDLE
                    blockedBySecurity = true
                    break
               }
           }
            
            if (!blockedBySecurity && aiResponse.actionList.isEmpty() && aiResponse.memoryCategory != null) {
                 val risk = securityManager.evaluateRisk("SAVE_MEMORY")
                 if (securityManager.isSensitiveMemory(aiResponse.memoryKey, aiResponse.memoryValue)) {
                      val blockMsg = "I cannot store sensitive information like passwords or banking details sir."
                      addMessage(blockMsg, false)
                      voiceManager.speak(blockMsg)
                      securityManager.logAction("SAVE_MEMORY", "BLOCKED_SENSITIVE", com.example.modules.RiskLevel.HIGH, "BLOCKED")
                      blockedBySecurity = true
                } else if (securityManager.requiresConfirmation(risk)) {
                    securityManager.pendingAction = com.example.modules.PendingAction("SAVE_MEMORY", "", risk, aiResponse)
                    val confirmMsg = "Do you want me to save this memory sir?"
                    addMessage(confirmMsg, false)
                    voiceManager.speak(confirmMsg)
                    _status.value = JarvisStatus.IDLE
                    blockedBySecurity = true
                }
           }
            
            if (!blockedBySecurity) {
                // Execute multiple actions safely
                for (actionObj in aiResponse.actionList) {
                    val risk = securityManager.evaluateRisk(actionObj.action)
                    securityManager.logAction(actionObj.action, actionObj.parameter, risk, "EXECUTED")
                    executeAction(actionObj.action, actionObj.parameter, aiResponse)
                    delay(500) // Small delay between actions
               }
                if (aiResponse.actionList.isEmpty() && aiResponse.memoryCategory != null) {
                    val risk = securityManager.evaluateRisk("SAVE_MEMORY")
                    securityManager.logAction("SAVE_MEMORY", "", risk, "EXECUTED")
                    executeAction("SAVE_MEMORY", "", aiResponse)
               }
                addMessage(aiResponse.responseText, false)
                voiceManager.speak(aiResponse.responseText)
           }
       }
   }
    
    private suspend fun executeAction(action: String, parameter: String, aiResponse: com.example.api.AIResponse) {
        try {
            when (action) {
                "OPEN_APP" -> appManager.openApp(parameter)
                "SET_VOLUME" -> {
                    val vol = parameter.toIntOrNull() ?: 50
                    deviceControlManager.setVolume(vol)
               }
                "TOGGLE_FLASHLIGHT" -> deviceControlManager.toggleFlashlight(parameter == "true" || parameter == "on")
                "OPEN_CAMERA" -> appManager.openCamera()
                "TELL_TIME" -> {
                    val time = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                    voiceManager.speak("The time is $time")
               }
                "TELL_BATTERY" -> {
                    val bm = getApplication<Application>().getSystemService(android.content.Context.BATTERY_SERVICE) as android.os.BatteryManager
                    val level = bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
                    voiceManager.speak("Battery is at $level percent.")
               }
                "STOP_SPEAKING" -> voiceManager.ttsManager.stop()
                "BLUETOOTH_SETTINGS" -> deviceControlManager.openBluetoothSettings()
                "CALL" -> communicationManager.openDialer(parameter)
                "SEND_SMS" -> {
                    val parts = parameter.split("|")
                    if (parts.size >= 2) {
                        communicationManager.sendSMS(parts[0], parts.drop(1).joinToString("|"))
                   } else {
                        communicationManager.sendSMS(parameter, "")
                   }
               }
                "SET_DND" -> deviceControlManager.setDND(parameter == "true")
                "SET_ALARM" -> {
                    val parts = parameter.split(":")
                    if (parts.size == 2) {
                        val h = parts[0].toIntOrNull() ?: 7
                        val m = parts[1].toIntOrNull() ?: 0
                        deviceControlManager.setAlarm(h, m, "Jarvis Alarm")
                   }
               }
                "SET_TIMER" -> {
                    val minutes = parameter.toIntOrNull() ?: 5
                    deviceControlManager.setTimer(minutes)
               }
                "CLICK_TEXT" -> {
                    val intent = Intent("com.example.ACTION_CLICK_TEXT")
                    intent.putExtra("text", parameter)
                    getApplication<Application>().sendBroadcast(intent)
               }
                "SCROLL_DOWN" -> {
                    val intent = Intent("com.example.ACTION_SCROLL_DOWN")
                    getApplication<Application>().sendBroadcast(intent)
               }
                "SAVE_MEMORY" -> {
                    val category = aiResponse.memoryCategory
                    val key = aiResponse.memoryKey
                    val value = aiResponse.memoryValue
                    if (category != null && key != null && value != null) {
                        if (!key.lowercase().contains("password") && !key.lowercase().contains("pin")) {
                            memoryRepository.saveMemory(category, key, value)
                       } else {
                            android.util.Log.w("JarvisVoice", "Blocked attempt to save sensitive information.")
                       }
                   }
               }
           }
       } catch (e: Exception) {
            android.util.Log.e("JarvisVoice", "Error executing action: $action", e)
       }
   }

    fun clearAllMemories() {
        viewModelScope.launch {
            memoryRepository.clearAll()
       }
   }
    
    fun clearNotifications() {
        NotificationRepository.clearAll()
   }
    
    fun deleteRoutine(id: Int) {
        viewModelScope.launch {
            routineRepository.deleteRoutine(id)
       }
   }

    override fun onCleared() {
        super.onCleared()
        voiceManager.destroy()
        screenCaptureManager.stopCapture()
   }
}
