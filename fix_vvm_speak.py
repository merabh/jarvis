import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """                addMessage(localResponse.responseText, false)
                voiceManager.speak(localResponse.responseText)"""

replacement = """                if (localResponse.responseText.isNotEmpty()) {
                    addMessage(localResponse.responseText, false)
                    voiceManager.speak(localResponse.responseText)
                }"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
