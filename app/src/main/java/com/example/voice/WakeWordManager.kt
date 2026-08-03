package com.example.voice

import android.content.Context
import android.os.Bundle
import android.content.Intent
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WakeWordManager(private val context: Context) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListeningForWakeWord = false

    private val _wakeWordDetected = MutableStateFlow(false)
    val wakeWordDetected: StateFlow<Boolean> = _wakeWordDetected.asStateFlow()
    
    private val mainHandler = Handler(Looper.getMainLooper())

    fun startListening() {
        if (isListeningForWakeWord) return
        
        mainHandler.post {
            Log.d("WakeWordManager", "Starting wake word detection...")
            isListeningForWakeWord = true
            setupRecognizer()
            startListeningInternal()
        }
    }

    fun stopListening() {
        mainHandler.post {
            Log.d("WakeWordManager", "Stopping wake word detection.")
            isListeningForWakeWord = false
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
            speechRecognizer = null
        }
    }

    private fun setupRecognizer() {
        if (speechRecognizer == null) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                
                override fun onError(error: Int) {
                    if (isListeningForWakeWord) {
                        // Restart listening if error (e.g., timeout)
                        restartListening()
                    }
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    var detected = false
                    if (!matches.isNullOrEmpty()) {
                        for (match in matches) {
                            if (match.contains("jarvis", ignoreCase = true) || match.contains("hey jarvis", ignoreCase = true)) {
                                detected = true
                                break
                            }
                        }
                    }
                    
                    if (detected) {
                        Log.d("WakeWordManager", "Wake word detected!")
                        _wakeWordDetected.value = true
                        // Reset after a short delay
                        mainHandler.postDelayed({ _wakeWordDetected.value = false }, 1000)
                    } else if (isListeningForWakeWord) {
                        restartListening()
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun startListeningInternal() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        speechRecognizer?.startListening(intent)
    }

    private fun restartListening() {
        mainHandler.postDelayed({
            if (isListeningForWakeWord) {
                speechRecognizer?.cancel()
                startListeningInternal()
            }
        }, 500)
    }
}
