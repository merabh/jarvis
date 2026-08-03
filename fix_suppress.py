import re

with open("app/src/main/java/com/example/ui/theme/Theme.kt", "r") as f:
    content = f.read()

target = """    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {"""
replacement = """    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            @Suppress("DEPRECATION")"""

if "@Suppress" not in content:
    content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/theme/Theme.kt", "w") as f:
    f.write(content)

