import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """    init {
        // Start proactive checker"""

replacement = """    init {
        viewModelScope.launch { localCommandEngine.loadCommands() }
        // Start proactive checker"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
