import re

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "r") as f:
    content = f.read()

target = """import androidx.compose.material.icons.filled.Shield
@OptIn(ExperimentalMaterial3Api::class)
import androidx.compose.material.icons.filled.Speed
@Composable
fun HomeScreen"""

replacement = """import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/HomeScreen.kt", "w") as f:
    f.write(content)
