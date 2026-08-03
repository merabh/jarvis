import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """    val networkMonitor = com.example.modules.NetworkMonitor(application)"""

replacement = """    val networkMonitor = com.example.modules.NetworkMonitor(application)
    
    private val securityLogDao = memoryDatabase.securityLogDao()
    val securityManager = com.example.modules.SecurityManager(application, securityLogDao)"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
