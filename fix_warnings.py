import re

# MemoryDatabase.kt
with open("app/src/main/java/com/example/db/MemoryDatabase.kt", "r") as f:
    content = f.read()
content = content.replace(".fallbackToDestructiveMigration()", ".fallbackToDestructiveMigration(dropAllTables = true)")
with open("app/src/main/java/com/example/db/MemoryDatabase.kt", "w") as f:
    f.write(content)

# HomeScreen.kt
with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()
content = content.replace("Icons.Default.Chat", "Icons.AutoMirrored.Filled.Chat")
content = content.replace("import androidx.compose.material.icons.filled.Chat", "import androidx.compose.material.icons.automirrored.filled.Chat")
with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)

# SettingsDashboardScreen.kt
with open("app/src/main/java/com/example/ui/screens/SettingsDashboardScreen.kt", "r") as f:
    content = f.read()
content = content.replace("Icons.Default.ArrowBack", "Icons.AutoMirrored.Filled.ArrowBack")
content = content.replace("Icons.Default.LibraryBooks", "Icons.AutoMirrored.Filled.LibraryBooks")
content = content.replace("import androidx.compose.material.icons.filled.ArrowBack", "import androidx.compose.material.icons.automirrored.filled.ArrowBack")
content = content.replace("import androidx.compose.material.icons.filled.LibraryBooks", "import androidx.compose.material.icons.automirrored.filled.LibraryBooks")
with open("app/src/main/java/com/example/ui/screens/SettingsDashboardScreen.kt", "w") as f:
    f.write(content)

# Theme.kt
with open("app/src/main/java/com/example/ui/theme/Theme.kt", "r") as f:
    content = f.read()
content = content.replace("window.statusBarColor = colorScheme.background.toArgb()", "window.statusBarColor = colorScheme.background.toArgb() // Deprecated but widely used in SDK < 35, alternatively use WindowInsetsController")
with open("app/src/main/java/com/example/ui/theme/Theme.kt", "w") as f:
    f.write(content)

