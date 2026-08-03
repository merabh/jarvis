import re

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()
if "import androidx.compose.material.icons.automirrored.filled.Chat" not in content:
    content = content.replace("import androidx.compose.material.icons.filled.*", "import androidx.compose.material.icons.filled.*\nimport androidx.compose.material.icons.automirrored.filled.Chat")
with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)

with open("app/src/main/java/com/example/ui/screens/SettingsDashboardScreen.kt", "r") as f:
    content = f.read()
if "import androidx.compose.material.icons.automirrored.filled.ArrowBack" not in content:
    content = content.replace("import androidx.compose.material.icons.filled.*", "import androidx.compose.material.icons.filled.*\nimport androidx.compose.material.icons.automirrored.filled.ArrowBack\nimport androidx.compose.material.icons.automirrored.filled.LibraryBooks")
with open("app/src/main/java/com/example/ui/screens/SettingsDashboardScreen.kt", "w") as f:
    f.write(content)
