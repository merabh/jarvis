package com.example.db

class CommandRepository(private val dao: CommandDao) {
    suspend fun getEnabledCommands(): List<CommandEntity> {
        return dao.getEnabledCommands()
    }

    suspend fun insertCommand(command: CommandEntity) {
        dao.insertCommand(command)
    }
    
    suspend fun seedDefaultCommandsIfNeeded() {
        if (dao.getCommandCount() == 0) {
            val defaults = listOf(
                CommandEntity(commandPattern = ".*(light|flashlight|torch).*(on|jala|chalu).*", actionType = "TOGGLE_FLASHLIGHT", parameters = "on", language = "en-hi"),
                CommandEntity(commandPattern = ".*(light|flashlight|torch).*(off|band|bhuja).*", actionType = "TOGGLE_FLASHLIGHT", parameters = "off", language = "en-hi"),
                CommandEntity(commandPattern = ".*(volume|awaz).*(up|increase|badha|jyada).*", actionType = "SET_VOLUME", parameters = "80", language = "en-hi"),
                CommandEntity(commandPattern = ".*(volume|awaz).*(down|decrease|kam|ghata).*", actionType = "SET_VOLUME", parameters = "20", language = "en-hi"),
                CommandEntity(commandPattern = ".*(camera).*(open|kholo|start|chalu).*", actionType = "OPEN_CAMERA", parameters = "", language = "en-hi"),
                CommandEntity(commandPattern = ".*(time|samay).*(kya|what).*", actionType = "TELL_TIME", parameters = "", language = "en-hi"),
                CommandEntity(commandPattern = ".*(battery).*(status|kitni).*", actionType = "TELL_BATTERY", parameters = "", language = "en-hi"),
                CommandEntity(commandPattern = ".*(stop|wait|cancel).*(speaking|bolna).*", actionType = "STOP_SPEAKING", parameters = "", language = "en-hi")
            )
            dao.insertCommands(defaults)
        }
    }
}
