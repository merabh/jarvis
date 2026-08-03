package com.example.modules

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppNotification(
    val id: String,
    val appName: String,
    val title: String,
    val content: String,
    val timestamp: Long
)

object NotificationRepository {
    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    // Smart filtering: only keep important notifications, ignore spammy words.
    private val spamKeywords = listOf("offer", "discount", "sale", "deal", "promo", "advertisement", "buy now")

    fun addNotification(notification: AppNotification) {
        val lowerContent = notification.content.lowercase()
        val lowerTitle = notification.title.lowercase()
        
        // Filter out spam
        if (spamKeywords.any { lowerContent.contains(it) || lowerTitle.contains(it) }) {
            return
        }

        val currentList = _notifications.value.toMutableList()
        
        // Remove existing notification with same ID if any, to update it
        currentList.removeAll { it.id == notification.id }
        
        // Add new at the beginning
        currentList.add(0, notification)
        
        // Keep only the last 20 notifications to save memory
        if (currentList.size > 20) {
            if (currentList.isNotEmpty()) currentList.removeAt(currentList.lastIndex)
        }
        
        _notifications.value = currentList
    }
    
    fun removeNotification(id: String) {
        val currentList = _notifications.value.toMutableList()
        currentList.removeAll { it.id == id }
        _notifications.value = currentList
    }

    fun getNotificationsContextString(): String {
        val current = _notifications.value
        if (current.isEmpty()) return "No recent notifications."
        
        return current.joinToString("\n") { 
            "- ${it.appName}: ${it.title} - ${it.content}" 
        }
    }
    
    fun clearAll() {
        _notifications.value = emptyList()
    }
}
