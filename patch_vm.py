import re

with open("app/src/main/java/com/example/voice/VoiceManager.kt", "r") as f:
    content = f.read()

content = content.replace(
    "val wakeWordManager = WakeWordManager(context)",
    "val wakeWordManager = WakeWordManager(context)\n    val interruptManager = VoiceInterruptManager(context, this)"
)

content = content.replace(
    "wakeWordManager.stopListening()",
    "interruptManager.stopListeningForInterrupt()\n        wakeWordManager.stopListening()"
)

content = content.replace(
    "ttsManager.speak(text)",
    "ttsManager.speak(text)\n        interruptManager.startListeningForInterrupt()"
)

content = content.replace(
    "wakeWordManager.stopListening()",
    "wakeWordManager.stopListening()\n        interruptManager.stopListeningForInterrupt()"
)

with open("app/src/main/java/com/example/voice/VoiceManager.kt", "w") as f:
    f.write(content)
