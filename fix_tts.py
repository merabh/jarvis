with open("app/src/main/java/com/example/voice/TextToSpeechManager.kt", "r") as f:
    content = f.read()

bad_str = """            Log.e("TTSManager", "speak: TTS is not initialized yet!")
        }
    }
            Log.e("TTSManager", "speak: TTS is not initialized yet!")
        }
    }"""

good_str = """            Log.e("TTSManager", "speak: TTS is not initialized yet!")
        }
    }"""

content = content.replace(bad_str, good_str)

with open("app/src/main/java/com/example/voice/TextToSpeechManager.kt", "w") as f:
    f.write(content)
