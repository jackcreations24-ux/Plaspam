import os
import shutil

for base_dir in ["app/src/main/java", "app/src/test/java"]:
    src_root = os.path.join(base_dir, "com", "zoutiw", "plaspam")
    dst_root = os.path.join(base_dir, "com", "gwowapp")
    os.makedirs(dst_root, exist_ok=True)
    
    if os.path.exists(src_root):
        for root, dirs, files in os.walk(src_root):
            rel_path = os.path.relpath(root, src_root)
            target_subdir = os.path.join(dst_root, rel_path if rel_path != "." else "")
            os.makedirs(target_subdir, exist_ok=True)
            for file in files:
                src_file = os.path.join(root, file)
                dst_file = os.path.join(target_subdir, file)
                with open(src_file, "r", encoding="utf-8", errors="ignore") as f:
                    content = f.read()
                # Replace package com.zoutiw.plaspam with package com.gwowapp and fix any broken references
                content = content.replace("package com.zoutiw.plaspam", "package com.gwowapp")
                content = content.replace("import com.zoutiw.plaspam.R", "import com.gwowapp.R")
                with open(dst_file, "w", encoding="utf-8") as f:
                    f.write(content)
        shutil.rmtree(os.path.join(base_dir, "com", "zoutiw"))

# Update build.gradle.kts namespace back to com.gwowapp while keeping applicationId as com.zoutiw.plaspam
gradle_path = "build.gradle.kts"
if os.path.exists(gradle_path):
    with open(gradle_path, "r", encoding="utf-8") as f:
        content = f.read()
    content = content.replace('namespace = "com.zoutiw.plaspam"', 'namespace = "com.gwowapp"')
    with open(gradle_path, "w", encoding="utf-8") as f:
        f.write(content)

print("Reverted namespace and package successfully!")
