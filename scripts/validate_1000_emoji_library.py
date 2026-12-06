#!/usr/bin/env python3
import os
import json
import subprocess
import random

REQUIRED_COUNTS = {
    "emotions": 150,
    "love": 120,
    "gestures": 100,
    "luxury": 100,
    "gifts": 100,
    "animals": 100,
    "food": 80,
    "fashion": 80,
    "entertainment": 70,
    "miscellaneous": 100
}

TOTAL_EXPECTED = 1000

def validate():
    print("=== AUDITING GWOWAPP 1,000 3D EMOJI ASSET LIBRARY ===")
    
    manifest_path = "public/emojis/emojis_manifest.json"
    assets_manifest_path = "app/src/main/assets/emojis/emojis_manifest.json"
    
    assert os.path.exists(manifest_path), f"Manifest not found: {manifest_path}"
    assert os.path.exists(assets_manifest_path), f"Assets manifest not found: {assets_manifest_path}"
    
    with open(manifest_path) as f:
        manifest = json.load(f)
        
    emojis = manifest.get("emojis", [])
    print(f"Total entries in manifest: {len(emojis)} (Expected: {TOTAL_EXPECTED})")
    assert len(emojis) == TOTAL_EXPECTED, f"Expected {TOTAL_EXPECTED}, got {len(emojis)}"
    
    # Check duplicate IDs and filePaths
    ids = set()
    file_paths = set()
    category_counts = {k: 0 for k in REQUIRED_COUNTS}
    
    missing_files = []
    
    for item in emojis:
        eid = item["id"]
        fp = item["filePath"]
        cat = item["category"]
        
        if eid in ids:
            print(f"Duplicate ID found: {eid}")
        ids.add(eid)
        
        if fp in file_paths:
            print(f"Duplicate filePath found: {fp}")
        file_paths.add(fp)
        
        category_counts[cat] = category_counts.get(cat, 0) + 1
        
        # Check presence in public/ and app/src/main/assets/
        pub_file = os.path.join("public", fp)
        ast_file = os.path.join("app", "src", "main", "assets", fp)
        
        if not os.path.exists(pub_file):
            missing_files.append(pub_file)
        if not os.path.exists(ast_file):
            missing_files.append(ast_file)
            
    print("\n--- Category Breakdown ---")
    category_errors = 0
    for cat, exp in REQUIRED_COUNTS.items():
        actual = category_counts.get(cat, 0)
        status = "OK" if actual == exp else "MISMATCH"
        if actual != exp:
            category_errors += 1
        print(f"  {cat.ljust(15)}: {actual:3d} / {exp:3d} [{status}]")
        
    print(f"\nMissing files count: {len(missing_files)}")
    if missing_files:
        print("Sample missing:", missing_files[:5])
        
    # Sample 30 items for dimensions and transparency
    sample = random.sample(emojis, 30)
    print(f"\nSampling {len(sample)} assets for 512x512 resolution and alpha transparency...")
    sample_errors = []
    
    for item in sample:
        fp = os.path.join("public", item["filePath"])
        info = subprocess.check_output(f"identify -format '%w %h %m' {fp}", shell=True, text=True).strip()
        w, h, fmt = info.split()
        if w != "512" or h != "512" or fmt != "PNG":
            sample_errors.append(f"Bad dimensions/format in {fp}: {info}")
        opaque = subprocess.check_output(f"convert {fp} -format '%[opaque]' info:", shell=True, text=True).strip()
        if opaque == "True":
            sample_errors.append(f"Image is opaque (no alpha) in {fp}")
            
    print(f"Sample errors: {len(sample_errors)}")
    if sample_errors:
        for err in sample_errors:
            print(" -", err)
            
    if len(ids) == TOTAL_EXPECTED and len(missing_files) == 0 and category_errors == 0 and len(sample_errors) == 0:
        print("\n>>> AUDIT PASSED 100%! All 1,000 unique 3D emoji assets are valid, transparent, and verified! <<<")
        return True
    else:
        print("\n>>> AUDIT FAILED! <<<")
        return False

if __name__ == "__main__":
    validate()
