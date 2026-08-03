package com.example.voice

import android.content.Context

class VoiceManager(context: Context) {
    val sttManager = SpeechRecognizerManager(context)
    val ttsManager = TextToSpeechManager(context)
    val wakeWordManager = WakeWordManager(context)
    val interruptManager = VoiceInterruptManager(context, this)

    fun startListening() {
        interruptManager.stopListeningForInterrupt()
        wakeWordManager.stopListening()
        ttsManager.stop()
        sttManager.startListening()
    }

    fun stopListening() {
        sttManager.stopListening()
    }
    
    fun startWakeWord() {
        sttManager.stopListening()
        wakeWordManager.startListening()
    }
    
    fun stopWakeWord() {
        wakeWordManager.stopListening()
    }

    fun speak(text: String) {
        ttsManager.speak(text)
        interruptManager.startListeningForInterrupt()
    }

    fun destroy() {
        sttManager.destroy()
        ttsManager.shutdown()
        wakeWordManager.stopListening()
        interruptManager.stopListeningForInterrupt()
    }
}
