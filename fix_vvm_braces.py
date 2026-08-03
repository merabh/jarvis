with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "r") as f:
    content = f.read()

bad_str = """                        } else {
                            _status.value = JarvisStatus.IDLE
                        }
                }
            }
        }"""

good_str = """                        } else {
                            _status.value = JarvisStatus.IDLE
                        }
                    }
                }
            }
        }"""

content = content.replace(bad_str, good_str)

with open("app/src/main/java/com/example/ui/screens/VoiceViewModel.kt", "w") as f:
    f.write(content)
