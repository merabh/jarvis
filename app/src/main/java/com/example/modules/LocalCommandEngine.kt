package com.example.modules

import com.example.api.AIAction
import com.example.api.AIResponse
import com.example.db.CommandEntity
import com.example.db.CommandRepository
import java.util.regex.Pattern

class LocalCommandEngine(private val commandRepository: CommandRepository) {

    private var activeCommands = emptyList<CommandEntity>()

    suspend fun loadCommands() {
        commandRepository.seedDefaultCommandsIfNeeded()
        activeCommands = commandRepository.getEnabledCommands()
    }

    fun processQuery(query: String): AIResponse? {
        val lowerQuery = query.lowercase().trim()
        
        for (cmd in activeCommands) {
            val pattern = Pattern.compile(cmd.commandPattern)
            val matcher = pattern.matcher(lowerQuery)
            if (matcher.matches()) {
                val actionList = listOf(AIAction(cmd.actionType, cmd.parameters))
                val responseText = getResponseForAction(cmd.actionType, cmd.parameters)
                return AIResponse(responseText = responseText, actionList = actionList)
            }
        }
        
        return null // No local match
    }

    private fun getResponseForAction(actionType: String, parameters: String): String {
        return when (actionType) {
            "TOGGLE_FLASHLIGHT" -> if (parameters == "on") "Turning on the flashlight sir." else "Turning off the flashlight sir."
            "SET_VOLUME" -> "Adjusting volume to $parameters percent."
            "OPEN_CAMERA" -> "Opening the camera."
            "TELL_TIME" -> "I can only execute this action offline, not tell time yet." // Need real time, let's inject it
            "TELL_BATTERY" -> "Checking battery status."
            "STOP_SPEAKING" -> "Stopping."
            else -> "Executing command locally."
        }
    }
}
