with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

# Fix the extra braces around isListening block
bad_str1 = """                    } else {
                        _status.value = JarvisStatus.IDLE
                    }
                    }
                }
            }
        }"""

good_str1 = """                    } else {
                        _status.value = JarvisStatus.IDLE
                    }
                }
            }
        }"""

content = content.replace(bad_str1, good_str1)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
