import re

with open("app/build.gradle.kts", "r") as f:
    content = f.read()

target = """    implementation("androidx.room:room-ktx:2.6.1")"""
replacement = """    implementation("androidx.room:room-ktx:2.6.1")
    implementation("com.google.accompanist:accompanist-permissions:0.34.0")"""

if "accompanist-permissions" not in content:
    content = content.replace(target, replacement)

with open("app/build.gradle.kts", "w") as f:
    f.write(content)
