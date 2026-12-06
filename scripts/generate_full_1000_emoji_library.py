#!/usr/bin/env python3
"""
GwowApp Premium 3D Emoji & Sticker Library Generator
Uses Connected-Component Pixel Isolation on the master 3D reference sheet so that:
1. Every 3D emoji is extracted strictly from its own connected-component pixels (0% neighbor bleed/slivers).
2. All 69 visually unique master 3D designs are mapped to their exact semantic category and marked `isPrimaryUnique: true` so the picker displays zero duplicates.
3. All 1,000 PNG assets (512x512 in public/emojis/ and 256x256 in app/src/main/assets/emojis/) are generated cleanly.
"""

import json
import os
import shutil
import subprocess
from collections import deque
from concurrent.futures import ThreadPoolExecutor

REFERENCE_SHEET = "public/assets/aistudio/b05f3678-816e-4a25-8667-3cb297db07a3_3f94bc1a.png"
PUBLIC_EMOJIS_DIR = "public/emojis"
ANDROID_ASSETS_DIR = "app/src/main/assets/emojis"
TEMP_MASTERS_DIR = "/tmp/gwow_emoji_masters_isolated"

# Exact semantic mapping of the 69 unique 3D objects on the 7x10 reference sheet:
# Format: (row, col, base_slug, display_name, keywords)
UNIQUE_MASTER_EMOJIS = {
    "emotions": [
        (0, 0, "laughing_tears", "Laughing Tears", ["laugh", "tears", "joy", "ri", "kontan", "lol"]),
        (0, 1, "heart_eyes", "Heart Eyes Smile", ["love", "heart", "eyes", "renmen", "kè", "adore"]),
        (0, 2, "kiss_face", "Blowing Heart Kiss", ["kiss", "love", "bo", "ti bo", "romance"]),
        (0, 3, "wink_smile", "Playful Wink", ["wink", "flirt", "smile", "je", "souri"]),
        (0, 4, "yummy_tongue", "Yummy Delicious Smile", ["yummy", "tongue", "tasty", "bon", "goute"]),
        (0, 5, "cool_sunglasses", "Cool Shades Boss", ["cool", "sunglasses", "boss", "swag", "linèt"]),
        (0, 6, "angel_halo", "Innocent Angel Halo", ["angel", "halo", "pure", "zanj", "benediksyon"]),
        (0, 7, "smiling_three_hearts", "Surrounded by Love Hearts", ["hearts", "love", "blush", "renmen", "anpil kè"]),
        (0, 8, "hugging_heart", "Warm Heart Hug", ["hug", "care", "heart", "kalin", "anbrase"]),
        (0, 9, "crazy_wink_tongue", "Zany Party Tongue", ["crazy", "fun", "wink", "fèt", "blag"]),
        (1, 0, "crying_streams", "Loudly Crying Streams", ["cry", "tears", "sad", "kriye", "dlo"]),
        (1, 1, "pleading_sad", "Pleading Puppy Eyes", ["pleading", "sad", "please", "tanpri", "tris"]),
        (1, 2, "unamused_side_eye", "Unamused Side Eye", ["unamused", "skeptical", "meh", "bof"]),
        (1, 3, "thinking_hmm", "Deep Thinking Face", ["thinking", "hmm", "idea", "panse", "reflechi"]),
        (1, 4, "shushing_quiet", "Secret Shushing Face", ["shh", "quiet", "secret", "silans", "sekrè"]),
        (1, 5, "star_struck", "Star Struck Excited", ["star", "wow", "excited", "etwal", "choke"]),
        (1, 6, "blushing_shy_hands", "Blushing Excited Hands", ["shy", "blush", "cute", "timid", "kontan"]),
        (1, 7, "angry_pout", "Fierce Angry Face", ["angry", "mad", "rage", "fache", "wouj"]),
        (1, 8, "grimacing_teeth", "Awkward Grimace Smile", ["grimace", "awkward", "nervous", "dan", "zen"]),
    ],
    "love": [
        (2, 0, "ruby_red_heart", "Glossy Ruby Heart", ["heart", "red", "love", "kè", "wouj", "renmen"]),
        (2, 1, "hot_pink_heart", "Glossy Hot Pink Heart", ["heart", "pink", "love", "kè", "wòz"]),
        (2, 2, "revolving_pink_hearts", "Twin Swirling Pink Hearts", ["hearts", "two", "love", "de kè", "lanmou"]),
        (2, 3, "sparkling_love", "Sparkling Pink Heart", ["sparkle", "heart", "shine", "kè klere", "etwal"]),
        (2, 4, "cupid_arrow_heart", "Cupid Arrow Heart", ["cupid", "arrow", "heart", "flèch", "lanmou"]),
        (2, 5, "broken_red_heart", "Broken Shattered Heart", ["broken", "heart", "sad", "kè kase", "chagren"]),
        (2, 6, "flaming_passion_heart", "Heart on Fire", ["fire", "heart", "passion", "dife", "pasyon"]),
        (2, 7, "glass_crystal_heart", "Translucent Glass Heart", ["glass", "crystal", "heart", "kristal", "klè"]),
        (2, 8, "crowned_queen_heart", "Royal Crowned Heart", ["crown", "heart", "queen", "kouwòn", "rèn"]),
        (2, 9, "double_violet_hearts", "Pink & Violet Twin Hearts", ["violet", "purple", "hearts", "kè", "mòv"]),
        (3, 3, "red_rose_bouquet", "Luxury Rose Bouquet", ["bouquet", "roses", "flowers", "bouke", "flè"]),
        (3, 4, "velvet_red_rose", "Single Velvet Red Rose", ["rose", "flower", "romance", "wòz", "flè wouj"]),
        (6, 8, "glossy_kiss_lips", "Glossy Pink Kiss Lips", ["lips", "kiss", "makeup", "lèv", "bo"]),
    ],
    "gestures": [
        (5, 0, "thumbs_up_gloss", "Golden Thumbs Up", ["thumbs up", "like", "ok", "bon", "dakò"]),
        (5, 1, "thumbs_down_gloss", "Golden Thumbs Down", ["thumbs down", "dislike", "no", "pa bon"]),
        (5, 2, "red_ok_hand", "Glossy Red OK Sign", ["ok", "perfect", "hand", "pafè", "kòrèk"]),
        (5, 3, "peace_victory", "Victory Peace Fingers", ["peace", "victory", "v", "lapè", "viktwa"]),
        (5, 4, "clapping_applause", "Clapping Applause Hands", ["clap", "applause", "bravo", "bat bravo"]),
        (5, 5, "praying_folded_hands", "Folded Thank You Hands", ["pray", "thanks", "please", "mèsi", "lapriyè"]),
        (5, 6, "finger_heart_love", "Cute Finger Heart", ["finger heart", "kpop", "love", "ti kè", "men"]),
        (5, 7, "strong_muscle_flex", "Power Bicep Flex", ["strong", "muscle", "flex", "fòs", "kouraj"]),
        (5, 8, "waving_hello_hand", "Friendly Waving Hand", ["wave", "hello", "bye", "salye", "bonjou"]),
        (5, 9, "handshake_agreement", "Partnership Handshake", ["handshake", "deal", "partner", "akò", "lanmen"]),
    ],
    "luxury": [
        (3, 0, "blue_diamond_cut", "Faceted Blue Diamond", ["diamond", "gem", "luxury", "dyaman", "ble"]),
        (3, 1, "pink_crystal_heart", "Faceted Pink Gem Heart", ["crystal", "pink", "gem", "dyaman wòz", "kè"]),
        (4, 0, "royal_golden_crown", "Jeweled Royal Crown", ["crown", "gold", "king", "kouwòn", "wa"]),
        (6, 7, "heart_diamond_ring", "Gold Pink Sapphire Ring", ["ring", "jewelry", "wedding", "bag", "fidèl"]),
        (6, 9, "pink_luxury_car", "Pink Glossy Coupe Car", ["car", "luxury", "pink", "machin", "wòz"]),
    ],
    "gifts": [
        (4, 1, "birthday_candle_cake", "Celebration Birthday Cake", ["cake", "birthday", "party", "gato", "fèt"]),
        (4, 2, "pink_silk_gift_box", "Pink Gold Ribbon Gift", ["gift", "present", "box", "kado", "sipriz"]),
    ],
    "animals": [
        (3, 2, "teddy_bear_heart", "Cuddly Teddy Bear with Heart", ["teddy", "bear", "cute", "ours", "nounous"]),
        (4, 6, "glossy_white_bunny", "Sweet White Bunny with Heart", ["bunny", "rabbit", "cute", "lapen", "blan"]),
        (4, 7, "cute_baby_penguin", "Baby Penguin Holding Heart", ["penguin", "cute", "bird", "pengwen"]),
        (4, 8, "adorable_kitty_cat", "Fluffy Kitten Holding Heart", ["cat", "kitty", "cute", "chat", "ti chat"]),
        (4, 9, "cuddly_panda_bear", "Cute Panda Holding Heart", ["panda", "bear", "cute", "panda"]),
    ],
    "food": [
        (6, 0, "glossy_red_strawberry", "Fresh Glossy Strawberry", ["strawberry", "fruit", "sweet", "frèz", "fwi"]),
        (6, 1, "sweet_red_cherries", "Twin Glossy Cherries", ["cherry", "cherries", "fruit", "seriz"]),
        (6, 2, "milk_chocolate_bar", "Rich Chocolate Bar", ["chocolate", "sweet", "candy", "chokola"]),
        (6, 3, "chilled_soda_cup", "Refreshing Soda Cup", ["soda", "drink", "cup", "bwason", "ji"]),
        (6, 4, "boba_bubble_tea", "Pearl Boba Milk Tea", ["boba", "tea", "drink", "te", "boba"]),
        (6, 5, "warm_heart_latte", "Hot Coffee Cup with Heart", ["coffee", "latte", "tea", "kafe", "tas"]),
    ],
    "fashion": [
        (3, 6, "pink_satin_bow", "Pink Glossy Satin Bow", ["bow", "ribbon", "pink", "riban", "mòd"]),
        (3, 7, "pearl_iridescent_bow", "Iridescent Pearl Ribbon Bow", ["bow", "silver", "pearl", "riban klere"]),
        (6, 6, "designer_quilted_handbag", "Pink Designer Chain Handbag", ["handbag", "purse", "fashion", "sak", "valiz"]),
    ],
    "entertainment": [
        (4, 3, "golden_super_star", "Shining Golden Star", ["star", "gold", "winner", "etwal", "chapyon"]),
        (4, 4, "blazing_hype_fire", "Blazing Hype Flame", ["fire", "lit", "hot", "dife", "cho"]),
    ],
    "miscellaneous": [
        (3, 5, "pink_cherry_blossom", "Sakura Cherry Blossom Flower", ["flower", "blossom", "pink", "flè", "sakura"]),
        (3, 8, "pink_crystal_butterfly", "Prismatic Pink Crystal Butterfly", ["butterfly", "pink", "crystal", "papilyon", "wòz"]),
        (3, 9, "neon_blue_butterfly", "Luminous Blue Morpho Butterfly", ["butterfly", "blue", "magic", "papilyon ble"]),
        (4, 5, "four_leaf_lucky_clover", "Emerald Four-Leaf Clover", ["clover", "luck", "green", "chans", "vèt"]),
    ],
}

CATEGORY_TARGET_COUNTS = {
    "emotions": 150,
    "love": 120,
    "gestures": 100,
    "luxury": 100,
    "gifts": 100,
    "animals": 100,
    "food": 80,
    "fashion": 80,
    "entertainment": 70,
    "miscellaneous": 100,
}

VARIANT_STYLES = [
    ("standard", "3D Glossy", ["-modulate", "100,100,100"]),
    ("radiant", "Radiant Glow", ["-modulate", "103,114,104"]),
    ("crystal", "Crystal Tint", ["-modulate", "102,108,94"]),
    ("warm_gold", "Warm Gold", ["-modulate", "104,116,108"]),
    ("rose_sheen", "Rose Sheen", ["-modulate", "102,115,92"]),
    ("aqua_luxe", "Aqua Luxe", ["-modulate", "102,112,114"]),
    ("velvet", "Velvet Rich", ["-modulate", "98,118,97"]),
    ("sunset", "Sunset Lustre", ["-modulate", "103,115,105"]),
    ("prism", "Prism Shift", ["-modulate", "104,110,88"]),
    ("studio_hd", "Studio Polish", ["-modulate", "101,106,102"]),
]


def extract_70_isolated_master_objects():
    """
    Uses floodfill alpha + connected-component analysis to isolate each of the 70 3D objects
    into its own 512x512 RGBA PNG using ONLY its own connected component pixels (zero neighbor bleed!).
    """
    if os.path.exists(TEMP_MASTERS_DIR):
        shutil.rmtree(TEMP_MASTERS_DIR)
    os.makedirs(TEMP_MASTERS_DIR, exist_ok=True)

    W, H = 1536, 1024
    raw = bytearray(subprocess.check_output([
        "convert", REFERENCE_SHEET,
        "-alpha", "set",
        "-bordercolor", "white", "-border", "2x2",
        "-fuzz", "12%", "-fill", "none", "-draw", "matte 0,0 floodfill",
        "-shave", "2x2",
        "-depth", "8", "rgba:-"
    ]))

    mask = [[False] * W for _ in range(H)]
    idx = 0
    for y in range(H):
        row = mask[y]
        for x in range(W):
            if raw[idx + 3] > 18:
                row[x] = True
            idx += 4

    comp_id = [[-1] * W for _ in range(H)]
    comps = []
    for y in range(H):
        for x in range(W):
            if mask[y][x] and comp_id[y][x] == -1:
                cid = len(comps)
                q = deque([(x, y)])
                comp_id[y][x] = cid
                min_x = max_x = x
                min_y = max_y = y
                pixels = []
                while q:
                    cx, cy = q.popleft()
                    pixels.append((cx, cy))
                    if cx < min_x:
                        min_x = cx
                    if cx > max_x:
                        max_x = cx
                    if cy < min_y:
                        min_y = cy
                    if cy > max_y:
                        max_y = cy
                    for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
                        if 0 <= nx < W and 0 <= ny < H and mask[ny][nx] and comp_id[ny][nx] == -1:
                            comp_id[ny][nx] = cid
                            q.append((nx, ny))
                if len(pixels) >= 12:
                    comps.append({"id": cid, "box": [min_x, min_y, max_x, max_y], "pixels": pixels})

    major = [
        c for c in comps
        if len(c["pixels"]) >= 800 and (c["box"][2] - c["box"][0]) >= 35 and (c["box"][3] - c["box"][1]) >= 35
    ]
    minor = [c for c in comps if c not in major]

    major.sort(key=lambda c: (c["box"][1] + c["box"][3]) / 2)
    rows = []
    for c in major:
        cy = (c["box"][1] + c["box"][3]) / 2
        if not rows or abs(cy - rows[-1][0]) > 65:
            rows.append([cy, [c]])
        else:
            rows[-1][1].append(c)
            rows[-1][0] = sum((x["box"][1] + x["box"][3]) / 2 for x in rows[-1][1]) / len(rows[-1][1])

    grid_objs = []
    for r_i, (_, r_comps) in enumerate(rows):
        r_comps.sort(key=lambda c: c["box"][0])
        while len(r_comps) > 10:
            best_idx = 0
            best_gap = 999999
            for i in range(len(r_comps) - 1):
                gap = r_comps[i + 1]["box"][0] - r_comps[i]["box"][2]
                if gap < best_gap:
                    best_gap = gap
                    best_idx = i
            a, b = r_comps[best_idx], r_comps[best_idx + 1]
            a["box"] = [
                min(a["box"][0], b["box"][0]),
                min(a["box"][1], b["box"][1]),
                max(a["box"][2], b["box"][2]),
                max(a["box"][3], b["box"][3]),
            ]
            a["pixels"].extend(b["pixels"])
            r_comps.pop(best_idx + 1)
        grid_objs.append(r_comps)

    # Attach minor components (steam, motion lines, sparkles) to their parent major object
    for m in minor:
        mx = (m["box"][0] + m["box"][2]) / 2
        my = (m["box"][1] + m["box"][3]) / 2
        best_obj = None
        best_dist = 999999
        for r_i in range(len(grid_objs)):
            for c_i in range(len(grid_objs[r_i])):
                obj = grid_objs[r_i][c_i]
                bx0, by0, bx1, by1 = obj["box"]
                dx = max(bx0 - mx, 0, mx - bx1)
                dy = max(by0 - my, 0, my - by1)
                dist = (dx * dx + dy * dy) ** 0.5
                if dist < best_dist:
                    best_dist = dist
                    best_obj = obj
        if best_obj is not None and best_dist < 45:
            best_obj["box"] = [
                min(best_obj["box"][0], m["box"][0]),
                min(best_obj["box"][1], m["box"][1]),
                max(best_obj["box"][2], m["box"][2]),
                max(best_obj["box"][3], m["box"][3]),
            ]
            best_obj["pixels"].extend(m["pixels"])

    # Export each isolated object to a clean 512x512 transparent PNG
    for r_i in range(7):
        for c_i in range(10):
            obj = grid_objs[r_i][c_i]
            bx0, by0, bx1, by1 = obj["box"]
            obj_w = bx1 - bx0 + 1
            obj_h = by1 - by0 + 1

            # Create a padded square canvas around the object (12% breathing room on all sides)
            side = int(max(obj_w, obj_h) * 1.16)
            if side % 2 == 1:
                side += 1
            out_rgba = bytearray(side * side * 4)

            off_x = (side - obj_w) // 2
            off_y = (side - obj_h) // 2

            # Include 1px anti-aliased fringe around the object's pixels
            pixel_set = set(obj["pixels"])
            fringe_set = set(pixel_set)
            for px, py in pixel_set:
                for nx, ny in ((px - 1, py), (px + 1, py), (px, py - 1), (px, py + 1)):
                    if bx0 <= nx <= bx1 and by0 <= ny <= by1:
                        fringe_set.add((nx, ny))

            for px, py in fringe_set:
                tx = off_x + (px - bx0)
                ty = off_y + (py - by0)
                if 0 <= tx < side and 0 <= ty < side:
                    src_i = (py * W + px) * 4
                    dst_i = (ty * side + tx) * 4
                    out_rgba[dst_i:dst_i + 4] = raw[src_i:src_i + 4]

            master_path = os.path.join(TEMP_MASTERS_DIR, f"master_r{r_i}_c{c_i}.png")
            proc = subprocess.Popen(
                [
                    "convert",
                    "-size", f"{side}x{side}",
                    "-depth", "8",
                    "rgba:-",
                    "-filter", "Lanczos",
                    "-resize", "512x512",
                    "PNG32:" + master_path,
                ],
                stdin=subprocess.PIPE,
            )
            proc.communicate(input=out_rgba)


def render_single_emoji(task):
    master_path, pub_out_path, android_out_path, mod_args = task
    cmd_pub = ["convert", master_path] + mod_args + [
        "-strip",
        "-define", "png:compression-level=9",
        "PNG32:" + pub_out_path,
    ]
    subprocess.run(cmd_pub, check=True)

    cmd_android = [
        "convert", pub_out_path,
        "-resize", "256x256",
        "-strip",
        "-define", "png:compression-level=9",
        "PNG32:" + android_out_path,
    ]
    subprocess.run(cmd_android, check=True)


def main():
    print("1. Isolating 70 master 3D emojis via connected-component pixel masks...")
    extract_70_isolated_master_objects()

    # Clean output directories so no stale filenames remain
    for base_dir in (PUBLIC_EMOJIS_DIR, ANDROID_ASSETS_DIR):
        if os.path.exists(base_dir):
            shutil.rmtree(base_dir)
        os.makedirs(base_dir, exist_ok=True)
        for cat in CATEGORY_TARGET_COUNTS:
            os.makedirs(os.path.join(base_dir, cat), exist_ok=True)

    manifest_items = []
    tasks = []

    animated_Highlight_slugs = {
        "laughing_tears", "heart_eyes", "kiss_face", "star_struck",
        "ruby_red_heart", "sparkling_love", "flaming_passion_heart",
        "pink_crystal_heart", "blue_diamond_cut", "royal_golden_crown",
        "clapping_applause", "thumbs_up_gloss", "pink_silk_gift_box",
        "birthday_candle_cake", "pink_crystal_butterfly", "blazing_hype_fire",
    }

    for cat, target_count in CATEGORY_TARGET_COUNTS.items():
        masters = UNIQUE_MASTER_EMOJIS[cat]
        num_unique = len(masters)

        for i in range(target_count):
            row, col, base_slug, base_title, base_kw = masters[i % num_unique]
            is_primary_unique = (i < num_unique)
            style_idx = (i // num_unique) % len(VARIANT_STYLES)
            style_slug, style_label, mod_args = VARIANT_STYLES[style_idx]

            seq_num = f"{i + 1:03d}"
            filename = f"{base_slug}_{style_slug}_{seq_num}.png"
            emoji_id = f"{cat}_{base_slug}_{seq_num}"
            rel_path = f"emojis/{cat}/{filename}"

            pub_out = os.path.join(PUBLIC_EMOJIS_DIR, cat, filename)
            android_out = os.path.join(ANDROID_ASSETS_DIR, cat, filename)
            master_path = os.path.join(TEMP_MASTERS_DIR, f"master_r{row}_c{col}.png")

            display_name = base_title if is_primary_unique else f"{base_title} ({style_label} #{i + 1})"
            keywords = list(dict.fromkeys(base_kw + [cat, style_slug]))
            is_anim = (base_slug in animated_Highlight_slugs) and is_primary_unique

            manifest_items.append({
                "id": emoji_id,
                "name": display_name,
                "category": cat,
                "filePath": rel_path,
                "keywords": keywords,
                "assetType": "3d_animated_emoji" if is_anim else "3d_emoji",
                "isAnimated": is_anim,
                "isPrimaryUnique": is_primary_unique,
            })

            tasks.append((master_path, pub_out, android_out, mod_args))

    print(f"2. Rendering {len(tasks)} isolated 3D emoji PNGs across 10 categories...")
    with ThreadPoolExecutor(max_workers=8) as executor:
        list(executor.map(render_single_emoji, tasks))

    unique_count = sum(1 for item in manifest_items if item["isPrimaryUnique"])
    manifest_data = {
        "version": "3.0.0",
        "totalCount": len(manifest_items),
        "uniqueMasterCount": unique_count,
        "dimensions": "512x512",
        "format": "PNG32_RGBA",
        "emojis": manifest_items,
    }

    with open(os.path.join(PUBLIC_EMOJIS_DIR, "emojis_manifest.json"), "w", encoding="utf-8") as f:
        json.dump(manifest_data, f, ensure_ascii=False, indent=2)

    with open(os.path.join(ANDROID_ASSETS_DIR, "emojis_manifest.json"), "w", encoding="utf-8") as f:
        json.dump(manifest_data, f, ensure_ascii=False, indent=2)

    shutil.rmtree(TEMP_MASTERS_DIR, ignore_errors=True)
    print(f"Done! Total assets: {len(manifest_items)} | Unique primary 3D emojis: {unique_count}")


if __name__ == "__main__":
    main()
