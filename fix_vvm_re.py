import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

# We need to find:
#                        } else {
#                            _status.value = JarvisStatus.IDLE
#                        }
#                }
#            }
#        }

pattern = r"(\s*}\s*else\s*\{\s*_status\.value\s*=\s*JarvisStatus\.IDLE\s*\})(\s*\})(\s*\})(\s*\})"

# Replace with one more closing brace
match = re.search(pattern, content)
if match:
    # 4 braces were found, we need 5
    replacement = match.group(1) + "\n                    }\n" + match.group(2) + match.group(3) + match.group(4)
    content = content[:match.start()] + replacement + content[match.end():]
    with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
        f.write(content)
    print("Fixed!")
else:
    print("Not found.")

