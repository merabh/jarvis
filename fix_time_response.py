import re

with open("app/src/main/java/com/example/modules/LocalCommandEngine.kt", "r") as f:
    content = f.read()

target = """            "TELL_TIME" -> "I can only execute this action offline, not tell time yet." // Need real time, let's inject it
            "TELL_BATTERY" -> "Checking battery status." """

replacement = """            "TELL_TIME" -> "" 
            "TELL_BATTERY" -> "" """

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/modules/LocalCommandEngine.kt", "w") as f:
    f.write(content)
