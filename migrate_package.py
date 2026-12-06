import os
import shutil

for test_base in ["app/src/main/java", "app/src/test/java"]:
    old_dir = os.path.join(test_base, "com", "gwowapp")
    new_dir = os.path.join(test_base, "com", "zoutiw", "plaspam")
    os.makedirs(new_dir, exist_ok=True)
    if os.path.exists(old_dir):
        for root, dirs, files in os.walk(old_dir):
            rel_path = os.path.relpath(root, old_dir)
            target_subdir = os.path.join(new_dir, rel_path if rel_path != "." else "")
            os.makedirs(target_subdir, exist_ok=True)
            for file in files:
                src_file = os.path.join(root, file)
                dst_file = os.path.join(target_subdir, file)
                with open(src_file, "r", encoding="utf-8", errors="ignore") as f:
                    content = f.read()
                content = content.replace("package com.gwowapp", "package com.zoutiw.plaspam")
                content = content.replace("com.gwowapp", "com.zoutiw.plaspam")
                with open(dst_file, "w", encoding="utf-8") as f:
                    f.write(content)
        shutil.rmtree(old_dir)

files_to_update = []
for base in ["app/src/main", "app/src/test"]:
    for root, dirs, files in os.walk(base):
        for file in files:
            if file.endswith((".xml", ".kts", ".properties", ".kt")):
                files_to_update.append(os.path.join(root, file))

for filepath in set(files_to_update):
    if os.path.exists(filepath):
        with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
            content = f.read()
        new_content = content.replace("com.gwowapp", "com.zoutiw.plaspam")
        if new_content != content:
            with open(filepath, "w", encoding="utf-8") as f:
                f.write(new_content)
            print(f"Updated {filepath}")

print("Full package migration completed successfully!")
