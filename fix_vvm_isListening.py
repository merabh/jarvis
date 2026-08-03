import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

pattern = r"(\s*}\s*else\s*\{\s*_status\.value\s*=\s*JarvisStatus\.IDLE\s*\})(\s*\})(\s*\})(\s*\})(\s*\})"

match = re.search(pattern, content)
if match:
    replacement = match.group(1) + "\n                }" + "\n            }" + "\n        }"
    content = content[:match.start()] + replacement + content[match.end():]
    with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
        f.write(content)
    print("Fixed!")
else:
    print("Not found.")

