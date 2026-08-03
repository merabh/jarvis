package com.example.modules

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class SmartReminder(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timeInMillis: Long?,
    val location: String?,
    val isActive: Boolean = true
)

class SmartReminderManager {
    private val _reminders = MutableStateFlow<List<SmartReminder>>(emptyList())
    val reminders: StateFlow<List<SmartReminder>> = _reminders.asStateFlow()

    fun addReminder(reminder: SmartReminder) {
        val current = _reminders.value.toMutableList()
        current.add(reminder)
        _reminders.value = current
    }

    fun removeReminder(id: String) {
        _reminders.value = _reminders.value.filter { it.id != id }
    }
}
