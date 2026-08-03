package com.example.ui.screens

enum class JarvisStatus {
    IDLE, WAITING_FOR_WAKE_WORD, WAKE_WORD_DETECTED, LISTENING, THINKING, SPEAKING
}

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean
)
