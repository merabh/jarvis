package com.example.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class TextToSpeechManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        tts = TextToSpeech(context, this)
    }

    private var currentPitch = 0.9f
    private var currentSpeechRate = 1.0f
    private var isMale = true

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.d("TTSManager", "TextToSpeech initialized successfully")
            // Try to set Indian English locale for Hinglish-like pronunciation
            val locale = Locale.forLanguageTag("en-IN")
            val result = tts?.setLanguage(locale)
            
            applyVoiceSettings()
            
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTSManager", "The en-IN Language is not supported! Falling back to US")
                // Fallback to default
                tts?.setLanguage(Locale.US)
            } else {
                isInitialized = true
            }
            
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    Log.d("TTSManager", "onStart: Speaking started")
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    Log.d("TTSManager", "onDone: Speaking finished")
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    Log.e("TTSManager", "onError: Speaking failed")
                    _isSpeaking.value = false
                }
            })
        } else {
            Log.e("TTSManager", "Initialization Failed!")
        }
    }

    fun applyVoiceSettings(pitch: Float = currentPitch, rate: Float = currentSpeechRate, maleVoice: Boolean = isMale) {
        currentPitch = pitch
        currentSpeechRate = rate
        isMale = maleVoice
        
        try {
            val voices = tts?.voices
            if (voices != null) {
                var selectedVoice = voices.firstOrNull { it.name.contains(if (maleVoice) "male" else "female", ignoreCase = true) && it.name.contains("en-in", ignoreCase = true) }
                if (selectedVoice == null) {
                    selectedVoice = voices.firstOrNull { it.name.contains("en-in-x-end", ignoreCase = true) } // Fallback to any en-IN network voice
                }
                if (selectedVoice != null) {
                    tts?.voice = selectedVoice
                    Log.d("TTSManager", "Selected voice: ${selectedVoice.name}")
                }
            }
        } catch (e: Exception) {
            Log.e("TTSManager", "Error setting custom voice", e)
        }
        
        tts?.setPitch(currentPitch)
        tts?.setSpeechRate(currentSpeechRate)
    }

    fun speak(text: String) {
        if (isInitialized) {
            Log.d("TTSManager", "speak: AI response generated -> $text")
            val cleanText = text.replace("*", "").replace("~", "")
            val utteranceId = hashCode().toString()
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } else {
            Log.e("TTSManager", "speak: TTS is not initialized yet!")
        }
    }
    
    fun stop() {
        if (isInitialized && tts?.isSpeaking == true) {
            tts?.stop()
        }
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
