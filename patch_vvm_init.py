import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """    private val routineDao = memoryDatabase.routineDao()
    private val routineRepository = RoutineRepository(routineDao)"""

replacement = """    private val routineDao = memoryDatabase.routineDao()
    private val routineRepository = RoutineRepository(routineDao)
    
    private val commandDao = memoryDatabase.commandDao()
    private val commandRepository = com.example.db.CommandRepository(commandDao)
    private val localCommandEngine = com.example.modules.LocalCommandEngine(commandRepository)
    
    val networkMonitor = com.example.modules.NetworkMonitor(application)
    
    private val _offlineModeEnabled = MutableStateFlow(false)
    val offlineModeEnabled: StateFlow<Boolean> = _offlineModeEnabled.asStateFlow()
    
    fun toggleOfflineMode() {
        _offlineModeEnabled.value = !_offlineModeEnabled.value
    }
"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
