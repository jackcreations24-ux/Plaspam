import os

gradle_path = "/app/app/build.gradle.kts"
with open(gradle_path, "r", encoding="utf-8") as f:
    content = f.read()

content = content.replace('namespace = "com.gwowapp"', 'namespace = "com.luxapp"')

with open(gradle_path, "w", encoding="utf-8") as f:
    f.write(content)
print("Set namespace to com.luxapp in build.gradle.kts")
