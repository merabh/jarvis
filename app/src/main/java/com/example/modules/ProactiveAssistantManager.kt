package com.example.modules

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

data class SmartSuggestion(
    val id: String,
    val title: String,
    val description: String,
    val actionCommand: String // e.g. "set battery saver"
)

class ProactiveAssistantManager(private val context: Context) {
    private val _suggestions = MutableStateFlow<List<SmartSuggestion>>(emptyList())
    val suggestions: StateFlow<List<SmartSuggestion>> = _suggestions.asStateFlow()
    
    private val _proactiveEnabled = MutableStateFlow(true)
    val proactiveEnabled: StateFlow<Boolean> = _proactiveEnabled.asStateFlow()

    private var hasSuggestedBattery = false
    private var hasSuggestedMorning = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (!_proactiveEnabled.value) return
            
            if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val batteryPct = level * 100 / scale.toFloat()
                
                if (batteryPct <= 15f && !hasSuggestedBattery) {
                    addSuggestion(
                        SmartSuggestion(
                            id = "battery_low",
                            title = "Low Battery Alert",
                            description = "Battery is at ${batteryPct.toInt()}%. Would you like to enable Battery Saver?",
                            actionCommand = "Jarvis battery saver on"
                        )
                    )
                    hasSuggestedBattery = true
                } else if (batteryPct > 20f) {
                    hasSuggestedBattery = false // Reset
                }
            }
        }
    }

    init {
        context.registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    fun setProactiveEnabled(enabled: Boolean) {
        _proactiveEnabled.value = enabled
    }

    fun addSuggestion(suggestion: SmartSuggestion) {
        val current = _suggestions.value.toMutableList()
        current.removeAll { it.id == suggestion.id } // Prevent duplicates
        current.add(0, suggestion)
        _suggestions.value = current
    }

    fun removeSuggestion(id: String) {
        _suggestions.value = _suggestions.value.filter { it.id != id }
    }

    fun checkTimeBasedSuggestions() {
        if (!_proactiveEnabled.value) return
        
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        
        if (hour in 6..9 && !hasSuggestedMorning) {
            addSuggestion(
                SmartSuggestion(
                    id = "morning_routine",
                    title = "Good Morning",
                    description = "Would you like to hear your morning schedule and reminders?",
                    actionCommand = "Good morning Jarvis"
                )
            )
            hasSuggestedMorning = true
        } else if (hour > 9) {
            hasSuggestedMorning = false
        }
    }

    fun destroy() {
        try {
            context.unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // Ignored
        }
    }
}
