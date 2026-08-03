import re

with open("app/src/main/java/com/example/ui/screens/SecuritySettingsScreen.kt", "r") as f:
    content = f.read()

target = """isAccessibilityServiceEnabled(context, com.example.voice.JarvisAccessibilityService::class.java)"""

replacement = """isAccessibilityServiceEnabled(context, com.example.service.JarvisAccessibilityService::class.java)"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/SecuritySettingsScreen.kt", "w") as f:
    f.write(content)
