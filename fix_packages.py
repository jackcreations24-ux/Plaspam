import os

for base_dir in ["app/src/main/java", "app/src/test/java"]:
    root_path = os.path.join(base_dir, "com", "zoutiw", "plaspam")
    if not os.path.exists(root_path):
        continue
    for root, dirs, files in os.walk(root_path):
        rel_dir = os.path.relpath(root, base_dir)
        expected_pkg = rel_dir.replace(os.sep, ".")
        for file in files:
            if file.endswith(".kt"):
                filepath = os.path.join(root, file)
                with open(filepath, "r", encoding="utf-8", errors="ignore") as f:
                    lines = f.readlines()
                
                # Update or insert package declaration
                has_package = False
                new_lines = []
                for line in lines:
                    stripped = line.strip()
                    if stripped.startswith("package "):
                        new_lines.append(f"package {expected_pkg}\n")
                        has_package = True
                    else:
                        new_lines.append(line)
                
                if not has_package:
                    new_lines.insert(0, f"package {expected_pkg}\n")
                
                content = "".join(new_lines)
                
                # Check if R is used and import com.zoutiw.plaspam.R is missing
                if "R." in content and "import com.zoutiw.plaspam.R" not in content:
                    # insert after package
                    pkg_line_idx = -1
                    for i, l in enumerate(new_lines):
                        if l.strip().startswith("package "):
                            pkg_line_idx = i
                            break
                    if pkg_line_idx != -1:
                        new_lines.insert(pkg_line_idx + 1, "import com.zoutiw.plaspam.R\n")
                    content = "".join(new_lines)

                with open(filepath, "w", encoding="utf-8") as f:
                    f.write(content)

print("Package declarations fixed successfully!")
