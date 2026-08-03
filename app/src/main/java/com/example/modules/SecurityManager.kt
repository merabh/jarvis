package com.example.modules

import android.app.Application
import android.content.Context
import androidx.core.content.edit
import com.example.db.SecurityLogDao
import com.example.db.SecurityLogEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

enum class RiskLevel {
    LOW, MEDIUM, HIGH
}

data class PendingAction(
    val actionType: String,
    val parameters: String,
    val riskLevel: RiskLevel,
    val originalResponse: com.example.api.AIResponse
)

class SecurityManager(private val context: Context, private val securityLogDao: SecurityLogDao) {

    private val prefs = context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)

    private val _privateModeEnabled = MutableStateFlow(prefs.getBoolean("private_mode", false))
    val privateModeEnabled: StateFlow<Boolean> = _privateModeEnabled.asStateFlow()

    private val _voiceAuthEnabled = MutableStateFlow(prefs.getBoolean("voice_auth", false))
    val voiceAuthEnabled: StateFlow<Boolean> = _voiceAuthEnabled.asStateFlow()

    var pendingAction: PendingAction? = null

    fun togglePrivateMode(enabled: Boolean) {
        _privateModeEnabled.value = enabled
        prefs.edit().putBoolean("private_mode", enabled).apply()
   }

    fun toggleVoiceAuth(enabled: Boolean) {
        _voiceAuthEnabled.value = enabled
        prefs.edit().putBoolean("voice_auth", enabled).apply()
   }

    fun evaluateRisk(actionType: String): RiskLevel {
        return when (actionType) {
            "OPEN_APP", "SET_VOLUME", "TOGGLE_FLASHLIGHT", "OPEN_CAMERA", "TELL_TIME", "TELL_BATTERY", "SCROLL_DOWN", "CLICK_TEXT" -> RiskLevel.LOW
            "CALL", "SEND_SMS", "SET_DND", "SET_ALARM", "SET_TIMER", "BLUETOOTH_SETTINGS" -> RiskLevel.MEDIUM
            "DELETE", "FORMAT", "SAVE_MEMORY" -> RiskLevel.HIGH // SAVE_MEMORY could be sensitive
            else -> RiskLevel.MEDIUM
       }
   }

    fun requiresConfirmation(riskLevel: RiskLevel): Boolean {
        if (riskLevel == RiskLevel.HIGH) return true
        if (riskLevel == RiskLevel.MEDIUM && _privateModeEnabled.value) return true
        return false
   }

    suspend fun logAction(actionType: String, parameters: String, riskLevel: RiskLevel, status: String) {
        securityLogDao.insertLog(
            SecurityLogEntity(
                actionType = actionType,
                parameters = parameters,
                riskLevel = riskLevel.name,
                status = status
            )
        )
   }
    
    fun isSensitiveMemory(key: String?, value: String?): Boolean {
        val lowerKey = key?.lowercase() ?: ""
        val lowerVal = value?.lowercase() ?: ""
        val sensitiveWords = listOf("password", "pin", "ssn", "bank", "account number", "credit card")
        for (word in sensitiveWords) {
            if (lowerKey.contains(word) || lowerVal.contains(word)) return true
       }
        return false
   }
}
