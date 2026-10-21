import os

def fix_packages():
    root_dir = "/app"
    exclude_dirs = {".git", ".gradle", "build", ".aistudio"}
    
    gradle_path = os.path.join(root_dir, "app", "build.gradle.kts")
    if os.path.exists(gradle_path):
        with open(gradle_path, "r", encoding="utf-8") as f:
            content = f.read()
        content = content.replace('namespace = "com.gwowapp"', 'namespace = "com.luxapp"')
        content = content.replace('namespace = "com.gwow"', 'namespace = "com.luxapp"')
        content = content.replace('namespace = "com.pulse"', 'namespace = "com.luxapp"')
        with open(gradle_path, "w", encoding="utf-8") as f:
            f.write(content)
        print("Set namespace to com.luxapp")

    for dirpath, dirnames, filenames in os.walk(root_dir):
        dirnames[:] = [d for d in dirnames if d not in exclude_dirs]
        for filename in filenames:
            if not filename.endswith(".kt"):
                continue
            filepath = os.path.join(dirpath, filename)
            
            if "java/" in filepath:
                java_part = filepath.split("java/")[1]
                pkg_dir = os.path.dirname(java_part)
                correct_pkg = pkg_dir.replace("/", ".")
                
                with open(filepath, "r", encoding="utf-8") as f:
                    content = f.read()
                
                lines = content.splitlines()
                if lines and lines[0].startswith("package "):
                    lines[0] = f"package {correct_pkg}"
                
                new_content = "\n".join(lines) + "\n"
                new_content = new_content.replace("import com.luxappapp.", "import com.luxapp.")
                new_content = new_content.replace("import com.gwowapp.", "import com.luxapp.")
                new_content = new_content.replace("import com.gwow.", "import com.luxapp.")
                
                if new_content != content:
                    with open(filepath, "w", encoding="utf-8") as f:
                        f.write(new_content)
                    print(f"Fixed {filepath} -> package {correct_pkg}")

if __name__ == "__main__":
    fix_packages()
