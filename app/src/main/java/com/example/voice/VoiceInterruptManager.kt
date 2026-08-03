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

class VoiceInterruptManager(private val context: Context, private val voiceManager: VoiceManager) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var isListeningForInterrupt = false
    private val mainHandler = Handler(Looper.getMainLooper())

    fun startListeningForInterrupt() {
        if (isListeningForInterrupt) return
        
        mainHandler.post {
            Log.d("VoiceInterrupt", "Starting interrupt detection...")
            isListeningForInterrupt = true
            setupRecognizer()
            startListeningInternal()
        }
    }

    fun stopListeningForInterrupt() {
        mainHandler.post {
            Log.d("VoiceInterrupt", "Stopping interrupt detection.")
            isListeningForInterrupt = false
            speechRecognizer?.stopListening()
            speechRecognizer?.destroy()
            speechRecognizer = null
        }
    }
    
    fun forceInterrupt() {
        Log.d("VoiceInterrupt", "Force interrupt triggered (UI Tap)")
        voiceManager.ttsManager.stop()
        stopListeningForInterrupt()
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
                    if (isListeningForInterrupt) {
                        restartListening()
                    }
                }

                override fun onResults(results: Bundle?) {
                    handleResults(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION))
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    handleResults(partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION))
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
                
                private fun handleResults(matches: ArrayList<String>?) {
                    var interrupted = false
                    if (!matches.isNullOrEmpty()) {
                        for (match in matches) {
                            if (match.contains("stop", ignoreCase = true) || 
                                match.contains("wait", ignoreCase = true) ||
                                match.contains("cancel", ignoreCase = true) ||
                                match.contains("jarvis stop", ignoreCase = true)) {
                                interrupted = true
                                break
                            }
                        }
                    }
                    
                    if (interrupted) {
                        Log.d("VoiceInterrupt", "Barge-in detected! Stopping TTS.")
                        voiceManager.ttsManager.stop()
                        stopListeningForInterrupt()
                        // Automatically return to listening mode handled by VoiceViewModel observing isSpeaking
                    } else if (isListeningForInterrupt) {
                        restartListening()
                    }
                }
            })
        }
    }

    private fun startListeningInternal() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(intent)
    }

    private fun restartListening() {
        mainHandler.postDelayed({
            if (isListeningForInterrupt) {
                speechRecognizer?.cancel()
                startListeningInternal()
            }
        }, 300)
    }
}
