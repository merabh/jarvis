import re

with open("app/src/main/java/com/example/ui/screens/ActivityScreen.kt", "r") as f:
    content = f.read()

content = content.replace("ActivityItem(message: Message)", "ActivityItem(message: ChatMessage)")

with open("app/src/main/java/com/example/ui/screens/ActivityScreen.kt", "w") as f:
    f.write(content)
