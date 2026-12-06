import os

def fix_pkg():
    root_dir = "/app"
    exclude_dirs = {".git", ".gradle", "build", ".aistudio"}
    
    gradle_path = os.path.join(root_dir, "app", "build.gradle.kts")
    if os.path.exists(gradle_path):
        with open(gradle_path, "r", encoding="utf-8") as f:
            content = f.read()
        content = content.replace('namespace = "com.gwowapp"', 'namespace = "com.luxapp"')
        content = content.replace('namespace = "com.pulse"', 'namespace = "com.luxapp"')
        with open(gradle_path, "w", encoding="utf-8") as f:
            f.write(content)
        print("Updated build.gradle.kts namespace to com.luxapp")

    for dirpath, dirnames, filenames in os.walk(root_dir):
        dirnames[:] = [d for d in dirnames if d not in exclude_dirs]
        for filename in filenames:
            if not filename.endswith(".kt"):
                continue
            filepath = os.path.join(dirpath, filename)
            try:
                with open(filepath, "r", encoding="utf-8") as f:
                    content = f.read()
                
                new_content = content
                new_content = new_content.replace("package com.gwowapp", "package com.luxapp")
                new_content = new_content.replace("import com.gwowapp.", "import com.luxapp.")
                
                if new_content != content:
                    with open(filepath, "w", encoding="utf-8") as f:
                        f.write(new_content)
                    print(f"Updated package in {filepath}")
            except Exception as e:
                print(f"Error {filepath}: {e}")

if __name__ == "__main__":
    fix_pkg()
