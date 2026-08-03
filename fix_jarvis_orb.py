import re

with open("app/src/main/java/com/example/ui/components/JarvisOrb.kt", "r") as f:
    content = f.read()

target = """    val baseColor = when (status) {
        JarvisStatus.IDLE -> JarvisBlue
        JarvisStatus.LISTENING, JarvisStatus.WAKE_WORD_DETECTED -> JarvisCyan
        JarvisStatus.THINKING -> JarvisPurple
        JarvisStatus.SPEAKING -> JarvisCyan
        JarvisStatus.ERROR -> Color.Red
    }"""
replacement = """    val baseColor = when (status) {
        JarvisStatus.IDLE, JarvisStatus.WAITING_FOR_WAKE_WORD -> JarvisBlue
        JarvisStatus.LISTENING, JarvisStatus.WAKE_WORD_DETECTED -> JarvisCyan
        JarvisStatus.THINKING -> JarvisPurple
        JarvisStatus.SPEAKING -> JarvisCyan
    }"""
content = content.replace(target, replacement)

target2 = """targetValue = if (status == JarvisStatus.IDLE) 0.95f else 1.1f,"""
replacement2 = """targetValue = if (status == JarvisStatus.IDLE || status == JarvisStatus.WAITING_FOR_WAKE_WORD) 0.95f else 1.1f,"""
content = content.replace(target2, replacement2)

target3 = """targetValue = if (status == JarvisStatus.IDLE) 0.7f else 1.0f,"""
replacement3 = """targetValue = if (status == JarvisStatus.IDLE || status == JarvisStatus.WAITING_FOR_WAKE_WORD) 0.7f else 1.0f,"""
content = content.replace(target3, replacement3)

target4 = """            if (status != JarvisStatus.IDLE) {"""
replacement4 = """            if (status != JarvisStatus.IDLE && status != JarvisStatus.WAITING_FOR_WAKE_WORD) {"""
content = content.replace(target4, replacement4)


with open("app/src/main/java/com/example/ui/components/JarvisOrb.kt", "w") as f:
    f.write(content)
