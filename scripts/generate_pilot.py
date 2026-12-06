import os
import json
import subprocess

def run_cmd(cmd):
    res = subprocess.run(cmd, shell=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
    if res.returncode != 0:
        print(f"Error executing: {cmd}\n{res.stderr}")
    return res.stdout.strip()

# Pilot definitions (20 emojis across key categories)
PILOT_EMOJIS = [
    # Emotions (4)
    {"id": "emotions_laughing_tears_001", "name": "Laughing with Tears", "category": "emotions", "cell": 0, "file": "laughing_tears_001.png", "keywords": ["laugh", "tears", "joy", "funny", "lol"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "emotions_heart_eyes_001", "name": "Heart Eyes Smiling", "category": "emotions", "cell": 1, "file": "heart_eyes_001.png", "keywords": ["love", "heart", "eyes", "in love", "adore"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "emotions_kiss_face_001", "name": "Kissing Heart Face", "category": "emotions", "cell": 2, "file": "kiss_face_001.png", "keywords": ["kiss", "smooch", "love", "affection"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "emotions_cool_sunglasses_001", "name": "Cool Sunglasses", "category": "emotions", "cell": 3, "file": "cool_sunglasses_001.png", "keywords": ["cool", "sunglasses", "swag", "awesome"], "assetType": "3d_emoji", "isAnimated": False},
    
    # Love & Romance (4)
    {"id": "love_pink_crystal_heart_001", "name": "Pink Crystal Heart", "category": "love", "cell": 10, "file": "pink_crystal_heart_001.png", "keywords": ["heart", "crystal", "pink", "romance", "gem"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "love_sparkling_heart_001", "name": "Sparkling Love Heart", "category": "love", "cell": 11, "file": "sparkling_heart_001.png", "keywords": ["sparkle", "love", "heart", "glitter"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "love_red_rose_blossom_001", "name": "Red Rose Blossom", "category": "love", "cell": 12, "file": "red_rose_blossom_001.png", "keywords": ["rose", "flower", "love", "romance", "red"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "love_pink_bow_ribbon_001", "name": "Pink Silk Ribbon Bow", "category": "love", "cell": 13, "file": "pink_bow_ribbon_001.png", "keywords": ["ribbon", "bow", "pink", "cute", "gift"], "assetType": "3d_emoji", "isAnimated": False},

    # Hand Gestures & Reactions (3)
    {"id": "gestures_thumbs_up_3d_001", "name": "Glossy Thumbs Up", "category": "gestures", "cell": 20, "file": "thumbs_up_3d_001.png", "keywords": ["thumbs up", "like", "approve", "yes", "good"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "gestures_peace_sign_001", "name": "Victory Peace Sign", "category": "gestures", "cell": 21, "file": "peace_sign_001.png", "keywords": ["peace", "victory", "two", "hand"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "gestures_clapping_hands_001", "name": "Clapping Applause", "category": "gestures", "cell": 22, "file": "clapping_hands_001.png", "keywords": ["clap", "applause", "bravo", "cheer"], "assetType": "3d_emoji", "isAnimated": False},

    # Luxury, Crystals & Glass (2)
    {"id": "luxury_blue_diamond_001", "name": "Blue Faceted Diamond", "category": "luxury", "cell": 30, "file": "blue_diamond_001.png", "keywords": ["diamond", "gem", "luxury", "crystal", "blue"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "luxury_golden_crown_001", "name": "Golden Royal Crown", "category": "luxury", "cell": 31, "file": "golden_crown_001.png", "keywords": ["crown", "gold", "king", "queen", "royal"], "assetType": "3d_emoji", "isAnimated": False},

    # Gifts & Celebrations (2)
    {"id": "gifts_pink_gift_box_001", "name": "Pink Celebration Gift Box", "category": "gifts", "cell": 40, "file": "pink_gift_box_001.png", "keywords": ["gift", "present", "box", "birthday", "party"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "gifts_party_popper_001", "name": "Celebration Party Popper", "category": "gifts", "cell": 41, "file": "party_popper_001.png", "keywords": ["popper", "confetti", "party", "celebration", "fete"], "assetType": "3d_emoji", "isAnimated": False},

    # Cute Animals & Characters (2)
    {"id": "animals_teddy_bear_heart_001", "name": "Teddy Bear with Heart", "category": "animals", "cell": 50, "file": "teddy_bear_heart_001.png", "keywords": ["bear", "teddy", "cute", "animal", "sweet"], "assetType": "3d_emoji", "isAnimated": False},
    {"id": "animals_glossy_bunny_001", "name": "Cute Glossy Bunny", "category": "animals", "cell": 51, "file": "glossy_bunny_001.png", "keywords": ["bunny", "rabbit", "cute", "animal"], "assetType": "3d_emoji", "isAnimated": False},

    # Food & Beverages (1)
    {"id": "food_glossy_strawberry_001", "name": "Glossy Red Strawberry", "category": "food", "cell": 60, "file": "glossy_strawberry_001.png", "keywords": ["strawberry", "berry", "fruit", "food", "sweet"], "assetType": "3d_emoji", "isAnimated": False},

    # Fashion & Accessories (1)
    {"id": "fashion_luxury_handbag_001", "name": "Designer Luxury Handbag", "category": "fashion", "cell": 70, "file": "luxury_handbag_001.png", "keywords": ["bag", "handbag", "purse", "fashion", "luxury"], "assetType": "3d_emoji", "isAnimated": False},

    # Miscellaneous & Nature (1)
    {"id": "miscellaneous_crystal_butterfly_001", "name": "Crystal Glass Butterfly", "category": "miscellaneous", "cell": 71, "file": "crystal_butterfly_001.png", "keywords": ["butterfly", "crystal", "glass", "nature", "wings"], "assetType": "3d_emoji", "isAnimated": False}
]

def main():
    print("Generating Pilot Batch of 20 Emojis...")
    manifest_entries = []
    
    for item in PILOT_EMOJIS:
        cat_dir = os.path.join("public", "emojis", item["category"])
        os.makedirs(cat_dir, exist_ok=True)
        out_path = os.path.join(cat_dir, item["file"])
        rel_asset_path = f"emojis/{item['category']}/{item['file']}"
        
        # Crop source cell, trim transparency, scale proportionally to 440x440 with smooth filtering, center in 512x512 transparent canvas
        src_cell = f"test_crops/cell_{item['cell']:02d}.png"
        cmd = f"convert {src_cell} -trim +repage -filter Lanczos -resize 440x440 -gravity center -background none -extent 512x512 {out_path}"
        run_cmd(cmd)
        
        manifest_entries.append({
            "id": item["id"],
            "name": item["name"],
            "category": item["category"],
            "filePath": rel_asset_path,
            "keywords": item["keywords"],
            "assetType": item["assetType"],
            "isAnimated": item["isAnimated"]
        })
        print(f"Generated: {out_path}")
        
    pilot_manifest = {
        "version": "1.0.0",
        "totalCount": len(manifest_entries),
        "pilotBatch": True,
        "emojis": manifest_entries
    }
    
    with open("public/emojis/pilot_manifest.json", "w") as f:
        json.dump(pilot_manifest, f, indent=2)
    print("Saved pilot_manifest.json with 20 items.")

if __name__ == "__main__":
    main()
