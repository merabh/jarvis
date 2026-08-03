import re

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()

target = """import androidx.compose.foundation.shape.RoundedCornerShape"""
replacement = """import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape"""
content = content.replace(target, replacement)

target2 = """onClick = { viewModel.stopSpeaking() }"""
replacement2 = """onClick = { viewModel.voiceManager.ttsManager.stop() }"""
content = content.replace(target2, replacement2)

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)
