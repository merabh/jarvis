import re

def fix(filepath):
    with open(filepath, "r") as f:
        content = f.read()
    
    # We replaced ` }` with `.apply()`
    # Which means any space followed by } became .apply()
    # Let's fix the ones we can identify.
    content = content.replace(" .apply()", " }")
    content = content.replace("   .apply()", "   }")
    content = content.replace("  .apply()", "  }")
    content = content.replace("\n.apply()", "\n}")
    
    # Now we have to fix the real .apply() for SharedPreferences
    # We want: sharedPrefs.edit().putXXX(...).apply()
    content = re.sub(r'(prefs\.edit\(\)\.putString\(.*?\)) \}', r'\1.apply()', content)
    content = re.sub(r'(sharedPrefs\.edit\(\)\.put[A-Za-z]+\(.*?\)) \}', r'\1.apply()', content)
    content = re.sub(r'(sharedPrefs\.edit\(\)\.remove\(.*?\)) \}', r'\1.apply()', content)

    with open(filepath, "w") as f:
        f.write(content)

fix("app/src/main/java/com/example/modules/ResourceManager.kt")
fix("app/src/main/java/com/example/modules/SecurityManager.kt")
fix("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt")

