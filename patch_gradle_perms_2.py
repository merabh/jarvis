import re

with open("app/build.gradle.kts", "r") as f:
    content = f.read()

content = content.replace("// implementation(libs.accompanist.permissions)", "implementation(libs.accompanist.permissions)")
content = content.replace('implementation("com.google.accompanist:accompanist-permissions:0.34.0")', '')

with open("app/build.gradle.kts", "w") as f:
    f.write(content)
