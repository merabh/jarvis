import re

with open("app/src/main/java/com/example/modules/CommunicationManager.kt", "r") as f:
    content = f.read()
content = content.replace('data = "tel:$numberOrName")', 'data = Uri.parse("tel:$numberOrName")')
content = content.replace('data = "smsto:$numberOrName")', 'data = Uri.parse("smsto:$numberOrName")')
content = content.replace('data = "smsto:")', 'data = Uri.parse("smsto:")')
content = content.replace('data = "mailto:$email")', 'data = Uri.parse("mailto:$email")')
with open("app/src/main/java/com/example/modules/CommunicationManager.kt", "w") as f:
    f.write(content)

with open("app/src/main/java/com/example/modules/ScreenCaptureManager.kt", "r") as f:
    content = f.read()
content = content.replace('androidx.core.graphics.createBitmap(', 'Bitmap.createBitmap(')
content = content.replace('androidx.core.graphics.scale(', 'Bitmap.createScaledBitmap(')
with open("app/src/main/java/com/example/modules/ScreenCaptureManager.kt", "w") as f:
    f.write(content)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()
content = content.replace('localCommandEngine.loadCommands().apply()', 'localCommandEngine.loadCommands() }')
content = content.replace('routineRepository.seedDefaultRoutines().apply()', 'routineRepository.seedDefaultRoutines() }')
content = content.replace('import androidx.core.content.edit', '')
with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)

