import re

# OnboardingScreen.kt
with open("app/src/main/java/com/example/ui/screens/OnboardingScreen.kt", "r") as f:
    content = f.read()
content = content.replace('import androidx.core.net.toUri\n                                intent.data', 'intent.data')
if "import androidx.core.net.toUri" not in content:
    content = content.replace("import android.content.Intent", "import android.content.Intent\nimport androidx.core.net.toUri")
with open("app/src/main/java/com/example/ui/screens/OnboardingScreen.kt", "w") as f:
    f.write(content)

# For the SharedPrefs, I will revert my changes if possible.
# Actually I will just fix them manually using sed or regex.
def fix_shared_prefs(filepath):
    with open(filepath, "r") as f:
        content = f.read()
    # Find all sharedPrefs.edit { put... } and change back to sharedPrefs.edit().put...().apply()
    # Wait, my regex replaced `sharedPrefs.edit().put...` with `sharedPrefs.edit { put...` and `.apply()` with ` }`
    # Let's revert back.
    content = content.replace("sharedPrefs.edit { putInt", "sharedPrefs.edit().putInt")
    content = content.replace("sharedPrefs.edit { putBoolean", "sharedPrefs.edit().putBoolean")
    content = content.replace(" }", ".apply()")
    with open(filepath, "w") as f:
        f.write(content)

fix_shared_prefs("app/src/main/java/com/example/modules/ResourceManager.kt")
fix_shared_prefs("app/src/main/java/com/example/modules/SecurityManager.kt")
fix_shared_prefs("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt")

