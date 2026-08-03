import re

with open("app/src/main/java/com/example/ui/theme/Theme.kt", "r") as f:
    content = f.read()

content = content.replace("window.statusBarColor = colorScheme.background.toArgb() // Deprecated but widely used in SDK < 35, alternatively use WindowInsetsController", 
'''// Suppress deprecation for statusBarColor
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()''')

with open("app/src/main/java/com/example/ui/theme/Theme.kt", "w") as f:
    f.write(content)
