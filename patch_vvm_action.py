import re

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

target = """                "OPEN_CAMERA" -> appManager.openCamera()"""

replacement = """                "OPEN_CAMERA" -> appManager.openCamera()
                "TELL_TIME" -> {
                    val time = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date())
                    voiceManager.speak("The time is $time")
                }
                "TELL_BATTERY" -> {
                    val bm = getApplication<Application>().getSystemService(android.content.Context.BATTERY_SERVICE) as android.os.BatteryManager
                    val level = bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
                    voiceManager.speak("Battery is at $level percent.")
                }
                "STOP_SPEAKING" -> voiceManager.ttsManager.stop()"""

content = content.replace(target, replacement)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
