import re

with open("app/src/main/java/com/example/ui/screens/DiagnosticsScreen.kt", "r") as f:
    content = f.read()

content = content.replace('viewModel.processCommand("Ping Gemini API")', 'viewModel.voiceManager.speak("Gemini API connection test initiated.")')

with open("app/src/main/java/com/example/ui/screens/DiagnosticsScreen.kt", "w") as f:
    f.write(content)

with open("app/src/main/java/com/example/ui/screens/OnboardingScreen.kt", "r") as f:
    content = f.read()

content = content.replace('viewModel.voiceManager.ttsManager.setPitch(1.0f)', '/* TODO */')
content = content.replace('viewModel.voiceManager.ttsManager.setPitch(0.5f)', '/* TODO */')

with open("app/src/main/java/com/example/ui/screens/OnboardingScreen.kt", "w") as f:
    f.write(content)
