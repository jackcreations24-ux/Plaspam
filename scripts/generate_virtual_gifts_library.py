#!/usr/bin/env python3
"""
GwowApp Complete 3D Virtual Gifts Asset Library Processor (Multi-Sheet Edition)
Processes all 5 3D gift collection sheets:
- Sheet 0: public/assets/aistudio/image_16851921.png (28 gifts)
- Sheet 1: public/assets/aistudio/2509bbe3-c6c4-4536-bb28-fd12e7489184_50da2aaf.png (24 gifts)
- Sheet 2: public/assets/aistudio/7e5f6598-e166-475a-990d-3d869c9f3bd1_eef724f0.png (40 gifts)
- Sheet 3: public/assets/aistudio/d1aa078b-026b-49cb-bde0-b9a10094ddb7_d20f72e6.png (24 gifts)
- Sheet 4: public/assets/aistudio/e2d4aa6c-0f2a-4ec9-ad3c-889238e91aaa_de39a98c.png (8 unique crest/knowledge gifts)
Total = 124 isolated 3D RGBA PNG Virtual Gifts across the 6 official GwowApp Gift Categories:
1. Richès & Lajan (riches_lajan)
2. Diamonds & Bijou (diamonds_bijou)
3. Luxury & Lifestyle (luxury_lifestyle)
4. Gifts & Surprises (gifts_surprises)
5. VIP & Premium (vip_premium)
6. Achievements & Rewards (achievements_rewards)
"""

import json
import os
import shutil
import subprocess
from collections import deque

SHEET_0 = "public/assets/aistudio/image_16851921.png"
SHEET_1 = "public/assets/aistudio/2509bbe3-c6c4-4536-bb28-fd12e7489184_50da2aaf.png"
SHEET_2 = "public/assets/aistudio/7e5f6598-e166-475a-990d-3d869c9f3bd1_eef724f0.png"
SHEET_3 = "public/assets/aistudio/d1aa078b-026b-49cb-bde0-b9a10094ddb7_d20f72e6.png"
SHEET_4 = "public/assets/aistudio/e2d4aa6c-0f2a-4ec9-ad3c-889238e91aaa_de39a98c.png"

PUBLIC_GIFTS_DIR = "public/gifts"
ANDROID_GIFTS_DIR = "app/src/main/assets/gifts"

CATEGORY_TITLES = {
    "riches_lajan": "Richès & Lajan",
    "diamonds_bijou": "Diamonds & Bijou",
    "luxury_lifestyle": "Luxury & Lifestyle",
    "gifts_surprises": "Gifts & Surprises",
    "vip_premium": "VIP & Premium",
    "achievements_rewards": "Achievements & Rewards",
}


def gdef(slug, name, subtitle, category, coins, p_hex, s_hex, vip=False, showcase=False, kw=None):
    return {
        "id": f"gift_{slug}",
        "slug": slug,
        "name": name,
        "subtitle": subtitle,
        "category": category,
        "categoryTitle": CATEGORY_TITLES[category],
        "coinValue": coins,
        "primaryColorHex": p_hex,
        "secondaryColorHex": s_hex,
        "isVip": vip,
        "isFullScreenShowcase": showcase,
        "keywords": kw or [slug.replace("_", " "), category],
    }


# ==============================================================================
# SHEET 0: 28 Classic 3D Wealth, Diamonds, Luxury & VIP Gifts (4x7)
# ==============================================================================
SHEET_0_DEFS = {
    (0, 0): gdef("ruby_money_bag", "Sak Lajan Rwayal", "Ruby Fortune Money Bag", "riches_lajan", 100, 0xFFE11D48, 0xFFF59E0B, False, False, ["money", "bag", "lajan", "sak", "riches", "dollar"]),
    (0, 1): gdef("gold_coin_stacks", "Pil Pyès Lò", "Golden Dollar Coin Stacks", "riches_lajan", 50, 0xFFF59E0B, 0xFFFBBF24, False, False, ["coins", "gold", "pyès", "lò", "lajan", "riches"]),
    (0, 2): gdef("gold_bullion_bars", "Lengò Lò 24K", "24K Pure Gold Bullion", "riches_lajan", 500, 0xFFD97706, 0xFFFDE047, False, True, ["gold", "bars", "bullion", "lengò", "lò", "riches"]),
    (0, 3): gdef("sapphire_blue_diamond", "Dyaman Ble Rwayal", "Imperial Cut Blue Diamond", "diamonds_bijou", 450, 0xFF00E5FF, 0xFF2563EB, False, True, ["diamond", "blue", "dyaman", "ble", "bijou", "gem"]),
    (0, 4): gdef("pink_rose_diamond", "Dyaman Wòz Enperyal", "Radiant Pink Rose Diamond", "diamonds_bijou", 550, 0xFFEC4899, 0xFFF43F5E, False, True, ["diamond", "pink", "dyaman", "wòz", "bijou", "crystal"]),
    (0, 5): gdef("imperial_royal_crown", "Kouwòn Enperyal VIP", "Sovereign Jeweled Crown", "vip_premium", 2500, 0xFFFFD700, 0xFF9333EA, True, True, ["crown", "vip", "king", "queen", "kouwòn", "rwayal"]),
    (0, 6): gdef("golden_treasure_chest", "Kòf Trezò Lò", "Overflowing Royal Treasure Chest", "gifts_surprises", 1000, 0xFFF59E0B, 0xFFB45309, False, True, ["treasure", "chest", "kòf", "trezò", "kado", "surprise"]),
    (1, 0): gdef("cash_bundle_stack", "Lyas Dola Vèt", "Crisp Dollar Bill Stack", "riches_lajan", 150, 0xFF16A34A, 0xFFFACC15, False, False, ["cash", "bills", "dollar", "lyas", "dola", "lajan"]),
    (1, 1): gdef("double_gold_coins", "Trezò Pyès Lò", "Twin Golden Coin Towers", "riches_lajan", 80, 0xFFEAB308, 0xFFF59E0B, False, False, ["coins", "gold", "tower", "pyès", "lò", "trezò"]),
    (1, 2): gdef("amethyst_money_bag", "Sak Fòtin Mòv VIP", "Amethyst VIP Fortune Sack", "vip_premium", 750, 0xFF9333EA, 0xFFF59E0B, True, True, ["vip", "purple", "bag", "sak", "fòtin", "mòv"]),
    (1, 3): gdef("luxury_cash_wallet", "Bous Liks Dola", "Executive Leather Cash Wallet", "riches_lajan", 120, 0xFFDC2626, 0xFF16A34A, False, False, ["wallet", "cash", "bous", "dola", "lajan"]),
    (1, 4): gdef("vip_platinum_card", "Kat Kredi Platinum VIP", "Unlimited VIP Sapphire Card", "vip_premium", 1800, 0xFF2563EB, 0xFFFACC15, True, True, ["card", "credit", "vip", "kat", "platinum", "bank"]),
    (1, 5): gdef("golden_piggy_bank", "Tireli Fòtin Lò", "Lucky Golden Coin Piggy Bank", "riches_lajan", 60, 0xFFF43F5E, 0xFFFBBF24, False, False, ["piggy", "bank", "savings", "tireli", "ekonomi", "lò"]),
    (1, 6): gdef("titanium_vault_safe", "Kòfrefò Sekirite", "Titanium Gold-Wheel Vault", "riches_lajan", 600, 0xFF6366F1, 0xFFF59E0B, False, True, ["safe", "vault", "kòfrefò", "sekirite", "bank", "lò"]),
    (2, 0): gdef("central_wealth_bank", "Bank Santral Richès", "Grand Imperial Wealth Bank", "riches_lajan", 1200, 0xFF6366F1, 0xFFFACC15, False, True, ["bank", "empire", "wealth", "riches", "santral", "finans"]),
    (2, 1): gdef("golden_growth_chart", "Grafik Siksè Lò", "Golden Breakout Growth Chart", "achievements_rewards", 300, 0xFFF59E0B, 0xFFFDE047, False, False, ["chart", "growth", "success", "grafik", "siksè", "monte"]),
    (2, 2): gdef("prosperity_money_tree", "Pyebwa Pwosperite", "Blooming Golden Coin Tree", "achievements_rewards", 400, 0xFF16A34A, 0xFFFACC15, False, False, ["tree", "prosperity", "growth", "pyebwa", "pwosperite", "lò"]),
    (2, 3): gdef("creator_tip_hand", "Men Sipò Kreyatè", "Direct Creator Gold Coin Tip", "gifts_surprises", 99, 0xFFF59E0B, 0xFFFB923C, False, False, ["support", "creator", "tip", "hand", "sipò", "kreyatè", "men"]),
    (2, 4): gdef("winged_flying_cash", "Lajan ak Zèl", "Winged Turbo Cash Boost", "gifts_surprises", 250, 0xFF22C55E, 0xFFFACC15, False, False, ["flying", "cash", "wings", "boost", "lajan", "zèl", "kado"]),
    (2, 5): gdef("blue_diamond_ring", "Bag Dyaman Solitè", "24K Gold Sapphire Diamond Ring", "diamonds_bijou", 880, 0xFF00E5FF, 0xFFF59E0B, False, True, ["ring", "diamond", "jewelry", "bag", "dyaman", "bijou"]),
    (2, 6): gdef("golden_champion_trophy", "Tròfe Chanpyon Lò", "Supreme Champion Gold Cup", "achievements_rewards", 1600, 0xFFFFD700, 0xFFD97706, False, True, ["trophy", "champion", "winner", "tròfe", "chanpyon", "prim"]),
    (3, 0): gdef("luxury_pool_villa", "Vila Liks ak Pisin", "Tropical Oceanfront Pool Estate", "luxury_lifestyle", 5000, 0xFFF59E0B, 0xFF06B6D4, True, True, ["villa", "mansion", "house", "pool", "vila", "kay", "liks"]),
    (3, 1): gdef("golden_supercar", "Supermachin Lò", "Golden V12 Exotic Hypercar", "luxury_lifestyle", 2200, 0xFFFACC15, 0xFFEA580C, False, True, ["car", "supercar", "sports car", "machin", "liks", "lò"]),
    (3, 2): gdef("mega_luxury_yacht", "Yatch Liks Rwayal", "Sovereign Ocean Mega Yacht", "luxury_lifestyle", 2800, 0xFF0EA5E9, 0xFF38BDF8, False, True, ["yacht", "boat", "cruise", "yatch", "bato", "liks"]),
    (3, 3): gdef("vip_private_jet", "Jet Prive VIP", "Supersonic VIP Executive Jet", "luxury_lifestyle", 3500, 0xFF8B5CF6, 0xFF38BDF8, True, True, ["jet", "plane", "airplane", "avyon", "prive", "liks", "vip"]),
    (3, 4): gdef("luxury_shopping_bags", "Sak Shopping Liks", "Designer VIP Couture Bags", "luxury_lifestyle", 350, 0xFF9333EA, 0xFFEC4899, False, False, ["shopping", "bags", "fashion", "sak", "mòd", "liks"]),
    (3, 5): gdef("royal_surprise_box", "Bwat Kado Sipriz", "Golden Ribbon Surprise Box", "gifts_surprises", 200, 0xFFEF4444, 0xFFF59E0B, False, False, ["gift", "box", "surprise", "present", "kado", "bwat", "sipriz"]),
    (3, 6): gdef("diamond_treasure_sack", "Sak Dyaman Rwayal", "Golden Sack Overflowing with Diamonds", "diamonds_bijou", 1500, 0xFF00E5FF, 0xFFF59E0B, True, True, ["diamonds", "sack", "treasure", "dyaman", "sak", "bijou"]),
}

# ==============================================================================
# SHEET 1: 24 3D Education, Science, Knowledge & Academic Achievement Gifts
# ==============================================================================
SHEET_1_DEFS = [
    # Row 0 (6 items)
    gdef("graduation_cap_royal", "Tokè Gradyasyon Rwayal", "Royal Violet & Gold Mortarboard", "achievements_rewards", 450, 0xFF7C3AED, 0xFFF59E0B, False, True, ["graduation", "cap", "ediksyon", "lekòl", "diplòm", "siksè"]),
    gdef("diploma_scroll_seal", "Diplòm Sètifye Lò", "Sealed Honor Diploma Scroll", "achievements_rewards", 380, 0xFFF59E0B, 0xFFEF4444, False, False, ["diploma", "scroll", "certificate", "ediksyon", "diplòm", "siksè"]),
    gdef("royal_book_stack", "Pil Liv Konesans", "Trilogy of Knowledge Books", "achievements_rewards", 220, 0xFF2563EB, 0xFFEF4444, False, False, ["books", "library", "study", "liv", "ediksyon", "konesans"]),
    gdef("glowing_book_of_knowledge", "Liv Limyè Sajès", "Radiant Open Book of Wisdom", "achievements_rewards", 650, 0xFFFACC15, 0xFF7C3AED, False, True, ["book", "wisdom", "light", "liv", "konesans", "sajès", "ediksyon"]),
    gdef("elearning_graduation_laptop", "Laptop Akademi VIP", "Masterclass E-Learning Laptop", "luxury_lifestyle", 950, 0xFF6366F1, 0xFF8B5CF6, False, True, ["laptop", "computer", "course", "ediksyon", "teknoloji", "liks"]),
    gdef("golden_world_globe", "Glòb Mondyal Lò", "Golden Sovereign World Globe", "achievements_rewards", 520, 0xFF0EA5E9, 0xFFF59E0B, False, True, ["globe", "world", "earth", "monn", "ediksyon", "konesans"]),
    # Row 1 (8 items)
    gdef("gwow_scholar_backpack", "Valiz Gwow Akademi", "Violet & Gold Gwow Scholar Backpack", "gifts_surprises", 280, 0xFF7C3AED, 0xFFF59E0B, False, False, ["backpack", "bag", "school", "valiz", "gwow", "ediksyon"]),
    gdef("creative_art_pencil_cup", "Bwat Kreyon Kreyatif", "Creator Art Pencils & Brush Cup", "gifts_surprises", 120, 0xFF9333EA, 0xFFFACC15, False, False, ["pencils", "art", "ruler", "brush", "kreyon", "ediksyon"]),
    gdef("science_lab_microscope", "Mikwoskòp Laboratwa", "Precision 3D Research Microscope", "achievements_rewards", 420, 0xFF8B5CF6, 0xFF6366F1, False, False, ["microscope", "science", "lab", "syans", "konesans", "ediksyon"]),
    gdef("chemistry_lab_flasks", "Flakon Chimi Lumine", "Neon Blue & Pink Alchemy Flasks", "gifts_surprises", 260, 0xFF06B6D4, 0xFFEC4899, False, False, ["chemistry", "flasks", "science", "lab", "chimi", "konesans"]),
    gdef("quantum_atom_model", "Atòm Enèji Kwantik", "Golden & Cyan Quantum Atom", "achievements_rewards", 480, 0xFFF59E0B, 0xFF0EA5E9, False, True, ["atom", "physics", "quantum", "science", "syans", "konesans"]),
    gdef("dna_double_helix", "ADN Jeni Kreyatè", "Glowing Violet & Cyan DNA Helix", "vip_premium", 580, 0xFF9333EA, 0xFF00E5FF, False, True, ["dna", "genetics", "science", "geni", "syans", "konesans"]),
    gdef("bright_idea_lightbulb", "Anpoul Gwo Ide Lò", "Brilliant Golden Idea Bulb", "achievements_rewards", 320, 0xFFFACC15, 0xFFF59E0B, False, False, ["idea", "lightbulb", "innovation", "ide", "limyè", "konesans"]),
    gdef("aplus_honor_chalkboard", "Tablo A+ Ekselans", "Golden Frame A+ Honor Board", "achievements_rewards", 360, 0xFF16A34A, 0xFFF59E0B, False, False, ["aplus", "board", "grade", "school", "tablo", "ekselans", "ediksyon"]),
    # Row 2 (6 items)
    gdef("academy_schoolhouse", "Akademi Ekselans", "Grand Golden Bell Academy", "achievements_rewards", 850, 0xFFF59E0B, 0xFFEF4444, False, True, ["school", "academy", "campus", "lekòl", "akademi", "ediksyon"]),
    gdef("audiobook_headphones_stack", "Kask Odyo & Liv", "Golden Studio Headphones & Books", "luxury_lifestyle", 390, 0xFFF59E0B, 0xFF9333EA, False, False, ["headphones", "audiobook", "music", "kask", "liv", "ediksyon"]),
    gdef("astronomy_star_telescope", "Teleskòp Etwal Lò", "Golden Observatory Star Telescope", "luxury_lifestyle", 620, 0xFFF59E0B, 0xFF6366F1, False, True, ["telescope", "stars", "astronomy", "teleskòp", "konesans"]),
    gdef("golden_smart_calculator", "Kalkilatris Finans Lò", "24K Gold & Violet Smart Calculator", "riches_lajan", 180, 0xFFF59E0B, 0xFF9333EA, False, False, ["calculator", "math", "finance", "kalkilatris", "lajan", "ediksyon"]),
    gdef("geometry_compass_set", "Konpa Achitèk Lò", "Golden Architect Compass & Set Square", "achievements_rewards", 240, 0xFFF59E0B, 0xFFD97706, False, False, ["compass", "geometry", "ruler", "konpa", "matematik", "ediksyon"]),
    gdef("master_checklist_notepad", "Kayè Plan Siksè", "Verified Master Plan Notepad", "achievements_rewards", 190, 0xFF8B5CF6, 0xFF22C55E, False, False, ["notepad", "checklist", "plan", "kayè", "siksè", "ediksyon"]),
    # Row 3 (4 items)
    gdef("graduation_milestone_calendar", "Kalandriye Gradyasyon", "Academic Milestone Calendar", "gifts_surprises", 210, 0xFF8B5CF6, 0xFFF59E0B, False, False, ["calendar", "graduation", "date", "kalandriye", "ediksyon"]),
    gdef("laurel_graduation_trophy", "Tròfe Loreya Akademik", "Golden Laurel Scholar Trophy Cup", "achievements_rewards", 1400, 0xFFFFD700, 0xFF7C3AED, True, True, ["trophy", "graduation", "laurel", "tròfe", "loreya", "siksè"]),
    gdef("violet_genius_brain", "Sèvo Jeni Mòv 3D", "Hyper-Intelligent Violet Brain", "achievements_rewards", 780, 0xFF9333EA, 0xFFD946EF, False, True, ["brain", "genius", "mind", "sèvo", "jeni", "konesans"]),
    gdef("graduating_scholars_duo", "Elèv Loreya GwowApp", "Graduating Honors Scholars Duo", "vip_premium", 1900, 0xFF7C3AED, 0xFFF59E0B, True, True, ["graduates", "students", "scholars", "elèv", "loreya", "ediksyon"]),
]

# ==============================================================================
# SHEET 2: 40 GwowApp Branded 3D Coins, Diamond Chests, Jars, Wallets, Gifts & VIP Badges (5x8)
# ==============================================================================
SHEET_2_DEFS = [
    # Row 0 (8 items)
    gdef("gwow_gold_g_coin", "Pyès Lò Gwow 'G'", "Official GwowApp 24K Gold Coin", "riches_lajan", 100, 0xFFF59E0B, 0xFF7C3AED, False, False, ["coin", "gwow", "gold", "pyès", "lò", "riches"]),
    gdef("gwow_crown_gold_medallion", "Medayon Kouwòn GwowApp", "Crowned GwowApp Gold Medallion", "vip_premium", 350, 0xFFFFD700, 0xFF9333EA, True, False, ["medallion", "crown", "gwowapp", "gold", "vip", "pyès"]),
    gdef("gwow_diamond_gold_coin", "Pyès Lò Dyaman", "Diamond-Embossed Gold Coin", "diamonds_bijou", 280, 0xFFF59E0B, 0xFFFDE047, False, False, ["coin", "diamond", "gold", "dyaman", "pyès", "bijou"]),
    gdef("gwow_star_gold_coin", "Pyès Lò Etwal", "Golden Star Crest Token", "achievements_rewards", 160, 0xFFF59E0B, 0xFFD97706, False, False, ["coin", "star", "gold", "etwal", "pyès", "prim"]),
    gdef("gwow_silver_g_coin", "Pyès Ajan Gwow 'G'", "Platinum Silver Gwow Token", "riches_lajan", 75, 0xFF94A3B8, 0xFF6366F1, False, False, ["silver", "coin", "gwow", "ajan", "pyès", "lajan"]),
    gdef("gwow_silver_laurel_medallion", "Medayon Ajan GwowApp", "Silver Laurel GwowApp Medallion", "achievements_rewards", 220, 0xFFCBD5E1, 0xFF4F46E5, False, False, ["silver", "medallion", "laurel", "gwowapp", "meday"]),
    gdef("gwow_violet_crown_coin", "Pyès Kouwòn Mòv VIP", "Amethyst Crown Royal Token", "vip_premium", 420, 0xFFA855F7, 0xFFF59E0B, True, False, ["violet", "crown", "coin", "vip", "kouwòn", "mòv"]),
    gdef("gwow_blue_lightning_coin", "Pyès Zèklè Ble", "Electric Cyan Turbo Boost Coin", "gifts_surprises", 190, 0xFF0EA5E9, 0xFFFACC15, False, False, ["lightning", "boost", "blue", "coin", "zèklè", "vitès"]),
    # Row 1 (8 items)
    gdef("gwow_gold_coin_stack", "Pil Pyès Gwow Lò", "Stacked Gold Gwow 'G' Coins", "riches_lajan", 240, 0xFFF59E0B, 0xFF7C3AED, False, False, ["stack", "coins", "gwow", "gold", "pil", "lò"]),
    gdef("gwow_triple_gold_stack", " Trezò 3 Pil Gwow Lò", "Triple Tower of Gold Gwow Coins", "riches_lajan", 320, 0xFFD97706, 0xFF9333EA, False, False, ["triple", "stack", "coins", "gwow", "trezò", "lò"]),
    gdef("gwow_silver_coin_stack", "Pil Pyès Gwow Ajan", "Triple Tower of Silver Gwow Coins", "riches_lajan", 210, 0xFF94A3B8, 0xFF3B82F6, False, False, ["silver", "stack", "coins", "gwow", "ajan"]),
    gdef("gwow_mixed_coin_stacks", "Pil Lò & Ajan Gwow", "Gold & Silver Gwow Reserve Stacks", "riches_lajan", 380, 0xFFF59E0B, 0xFF94A3B8, False, False, ["mixed", "gold", "silver", "coins", "gwow", "riches"]),
    gdef("gwow_violet_money_sack", "Sak Fòtin Gwow Mòv", "Royal Violet Gwow 'G' Money Bag", "riches_lajan", 520, 0xFF9333EA, 0xFFFACC15, False, True, ["sack", "bag", "violet", "gwow", "sak", "lajan"]),
    gdef("gwow_blue_money_sack", "Sak Fòtin GwowApp Ble", "Sapphire Blue GwowApp Fortune Bag", "riches_lajan", 540, 0xFF0284C7, 0xFFF59E0B, False, True, ["sack", "bag", "blue", "gwowapp", "sak", "fòtin"]),
    gdef("gwow_golden_diamond_sack", "Sak Lò & Dyaman Gwow", "Golden Gwow Sack Overflowing with Gems", "diamonds_bijou", 1250, 0xFFF59E0B, 0xFF38BDF8, True, True, ["sack", "diamonds", "gold", "gwow", "dyaman", "bijou"]),
    gdef("royal_diamond_cluster", "Bouchon Dyaman Rwayal", "Multi-Carat Blue & Amethyst Diamonds", "diamonds_bijou", 1100, 0xFF00E5FF, 0xFFA855F7, False, True, ["diamonds", "cluster", "gems", "dyaman", "bijou", "kristal"]),
    # Row 2 (8 items)
    gdef("gwow_coin_treasure_chest", "Kòf Pyès Lò Gwow", "Violet & Gold Gwow Coin Chest", "riches_lajan", 1350, 0xFFF59E0B, 0xFF7C3AED, False, True, ["chest", "treasure", "coins", "gwow", "kòf", "lò"]),
    gdef("gwow_diamond_treasure_chest", "Kòf Dyaman Ble Gwow", "Overflowing Sapphire Diamond Chest", "diamonds_bijou", 1650, 0xFF00E5FF, 0xFF7C3AED, True, True, ["chest", "diamonds", "sapphire", "gwow", "kòf", "dyaman"]),
    gdef("gwowapp_royal_treasure_chest", "Kòf Enperyal GwowApp", "Official GwowApp Grand Treasure Chest", "vip_premium", 2100, 0xFFFFD700, 0xFF9333EA, True, True, ["chest", "gwowapp", "royal", "vip", "kòf", "trezò"]),
    gdef("gwow_gold_coin_jar", "Bokal Pyès Lò Gwow", "Crystal Reserve Jar of Gold Coins", "riches_lajan", 460, 0xFFF59E0B, 0xFFFDE047, False, False, ["jar", "coins", "gold", "savings", "bokal", "lò"]),
    gdef("gwow_blue_diamond_jar", "Bokal Dyaman Safi", "Crystal Jar of Blue Diamonds", "diamonds_bijou", 680, 0xFF00E5FF, 0xFF3B82F6, False, True, ["jar", "diamonds", "blue", "bokal", "dyaman", "bijou"]),
    gdef("gwow_pink_gem_jar", "Bokal Rubi Kouwòn", "Crystal Jar of Pink Crown Gems", "diamonds_bijou", 720, 0xFFEC4899, 0xFFA855F7, False, True, ["jar", "pink", "gems", "crown", "bokal", "bijou"]),
    gdef("gwow_violet_leather_wallet", "Bous Mòv Gwow VIP", "Stitched Violet Leather Gwow Wallet", "luxury_lifestyle", 340, 0xFF7C3AED, 0xFFFACC15, False, False, ["wallet", "leather", "violet", "gwow", "bous", "liks"]),
    gdef("gwow_pink_heart_wallet", "Bous Wòz Kè Liks", "Rose Couture Heart Leather Wallet", "luxury_lifestyle", 360, 0xFFEC4899, 0xFFF43F5E, False, False, ["wallet", "pink", "heart", "fashion", "bous", "kè", "liks"]),
    # Row 3 (8 items)
    gdef("gwowapp_violet_vip_card", "Kat VIP GwowApp Mòv", "Contactless GwowApp Royal Gold Card", "vip_premium", 1450, 0xFF7C3AED, 0xFFF59E0B, True, True, ["card", "vip", "gwowapp", "credit", "kat", "premium"]),
    gdef("gwow_violet_gold_gift_box", "Bwat Kado Gwow Mòv", "Violet Box with Golden Bow & Coin", "gifts_surprises", 290, 0xFF9333EA, 0xFFF59E0B, False, False, ["gift", "box", "violet", "gwow", "kado", "bwat", "sipriz"]),
    gdef("gwow_blue_silver_gift_box", "Bwat Kado Gwow Safi", "Sapphire Blue Box with Silver Ribbon", "gifts_surprises", 310, 0xFF0284C7, 0xFFE2E8F0, False, False, ["gift", "box", "blue", "gwow", "kado", "sipriz"]),
    gdef("gwow_pink_heart_gift_box", "Bwat Kado Wòz Kè", "Pink Romance Gift Box with Heart Bow", "gifts_surprises", 330, 0xFFEC4899, 0xFFFACC15, False, False, ["gift", "box", "pink", "heart", "kado", "wòz", "kè"]),
    gdef("gwow_reward_calendar", "Kalandriye Rekonpans", "Daily Gwow Coin Bonus Calendar", "gifts_surprises", 175, 0xFF9333EA, 0xFFF59E0B, False, False, ["calendar", "daily", "bonus", "reward", "kalandriye", "kado"]),
    gdef("gwow_violet_growth_chart", "Grafik Kwasans Gwow", "Violet & Gold Ascending Coin Chart", "achievements_rewards", 410, 0xFFA855F7, 0xFFF59E0B, False, False, ["chart", "growth", "coins", "gwow", "grafik", "siksè"]),
    gdef("gwow_coin_cycle_boost", "Sikilasyon Fòtin Gwow", "Infinite Gwow Coin Multiplier Loop", "riches_lajan", 370, 0xFF8B5CF6, 0xFFF59E0B, False, False, ["cycle", "exchange", "boost", "coin", "lajan", "gwow"]),
    gdef("gwow_gold_rosette_medal", "Meday Rozèt Lò Gwow", "Golden Ribbon Seal of Excellence", "achievements_rewards", 490, 0xFFF59E0B, 0xFF7C3AED, False, False, ["medal", "rosette", "ribbon", "gold", "meday", "prim"]),
    # Row 4 (8 items)
    gdef("gwow_crowned_laurel_emblem", "Anblèm Loreya Kouwòn", "Crowned Golden Laurel Gwow Crest", "vip_premium", 1550, 0xFFFFD700, 0xFF7C3AED, True, True, ["laurel", "crown", "crest", "vip", "kouwòn", "loreya"]),
    gdef("gwow_violet_gold_shield", "Boukliye Rwayal Gwow", "Golden-Framed Violet Gwow Shield", "vip_premium", 820, 0xFF9333EA, 0xFFF59E0B, True, True, ["shield", "crest", "protection", "vip", "boukliye", "gwow"]),
    gdef("gwow_diamond_royal_shield", "Boukliye Dyaman Safi", "Imperial Gold & Blue Diamond Shield", "diamonds_bijou", 1150, 0xFF0284C7, 0xFFFFD700, True, True, ["shield", "diamond", "blue", "boukliye", "dyaman", "bijou"]),
    gdef("gwow_pink_crystal_heart", "Kè Kristal Wòz Gwow", "Faceted Ruby Pink Crystal Heart", "diamonds_bijou", 640, 0xFFEC4899, 0xFFF59E0B, False, True, ["heart", "crystal", "pink", "gem", "kè", "kristal", "bijou"]),
    gdef("gwow_golden_star_emblem", "Etwal Lò Chanpyon", "Five-Point 24K Gold Gwow Star", "achievements_rewards", 530, 0xFFFFD700, 0xFF9333EA, False, True, ["star", "gold", "champion", "etwal", "lò", "chanpyon"]),
    gdef("gwow_vip_laurel_medallion", "Medayon Souvren VIP", "Crowned VIP Golden Laurel Badge", "vip_premium", 2400, 0xFFFFD700, 0xFF7C3AED, True, True, ["vip", "crown", "laurel", "badge", "medayon", "premium"]),
    gdef("gwow_verified_royal_badge", "Badj Sètifye Gwow Lò", "Official Verified Violet & Gold Seal", "achievements_rewards", 600, 0xFF8B5CF6, 0xFFFACC15, False, False, ["verified", "check", "badge", "seal", "sètifye", "badj"]),
    gdef("gwow_levelup_arrow_badge", "Flèch Nivo Siperyè", "Golden Level-Up Ascendant Emblem", "achievements_rewards", 440, 0xFFF59E0B, 0xFF7C3AED, False, False, ["levelup", "arrow", "upgrade", "boost", "nivo", "siksè"]),
]

# ==============================================================================
# SHEET 3: 24 Ultra-Glossy GwowApp 3D Luxury, VIP, Tech & Trophy Gifts (4x6)
# ==============================================================================
SHEET_3_DEFS = [
    # Row 0 (6 items)
    gdef("grand_laurel_gold_g_coin", "Gran Pyès Loreya Lò", "Imperial Laurel Wreath Gold Gwow Coin", "riches_lajan", 400, 0xFFF59E0B, 0xFF7C3AED, False, False, ["gold", "coin", "laurel", "gwow", "pyès", "lò"]),
    gdef("gwowapp_crowned_reserve_coin", "Pyès Rezèv Kouwòn Lò", "GwowApp Sovereign Reserve Gold Coin", "vip_premium", 650, 0xFFFFD700, 0xFFD97706, True, True, ["reserve", "crown", "coin", "gwowapp", "vip", "lò"]),
    gdef("gwowapp_neon_violet_coin", "Pyès Neyon Mòv GwowApp", "Glowing Amethyst GwowApp Master Coin", "vip_premium", 580, 0xFF9333EA, 0xFFD946EF, True, False, ["neon", "violet", "coin", "gwowapp", "vip", "mòv"]),
    gdef("gwow_crystal_blue_coin", "Pyès Kristal Safi Gwow", "Faceted Sapphire Crystal Gwow Coin", "diamonds_bijou", 620, 0xFF00E5FF, 0xFF2563EB, False, True, ["crystal", "sapphire", "coin", "blue", "dyaman", "bijou"]),
    gdef("gwow_platinum_silver_coin", "Pyès Platin Ajan Gwow", "Pure Brushed Platinum Gwow Coin", "riches_lajan", 290, 0xFFCBD5E1, 0xFF64748B, False, False, ["platinum", "silver", "coin", "gwow", "platin", "ajan"]),
    gdef("gleaming_gold_g_stack", " Kòlòn Pyès Lò Gwow", "Gleaming 5-Coin Gold Gwow Pillar", "riches_lajan", 360, 0xFFFACC15, 0xFFD97706, False, False, ["stack", "gold", "coins", "pillar", "pil", "lò"]),
    # Row 1 (6 items)
    gdef("triple_gold_g_reserve", "Rezèv Rwayal Pyès Lò", "Triple Bullion Gold Coin Stacks", "riches_lajan", 480, 0xFFF59E0B, 0xFFB45309, False, False, ["reserve", "gold", "stacks", "coins", "trezò", "lò"]),
    gdef("triple_silver_g_reserve", "Rezèv Platin Ajan", "Triple Brushed Silver Coin Stacks", "riches_lajan", 340, 0xFF94A3B8, 0xFF475569, False, False, ["reserve", "silver", "platinum", "stacks", "ajan"]),
    gdef("bimetallic_gwow_coin_stack", " Trezò Bi-Metalik Gwow", "Gold & Platinum Bi-Metallic Reserve", "riches_lajan", 550, 0xFFF59E0B, 0xFF94A3B8, False, True, ["bimetallic", "gold", "silver", "coins", "riches"]),
    gdef("gwowapp_violet_fortune_sack", "Gwo Sak Fòtin GwowApp", "Deluxe Violet GwowApp Money Bag", "vip_premium", 890, 0xFF7C3AED, 0xFFF59E0B, True, True, ["sack", "fortune", "gwowapp", "violet", "vip", "sak"]),
    gdef("gwow_sapphire_fortune_sack", "Sak Safi Ble Gwow", "Luminous Sapphire Blue Fortune Sack", "riches_lajan", 670, 0xFF0284C7, 0xFFFACC15, False, True, ["sack", "sapphire", "blue", "fortune", "sak", "lajan"]),
    gdef("gwow_executive_card_wallet", "Bous Egzekitif & Pyès Lò", "Executive Gwow Wallet with Cards & Coins", "luxury_lifestyle", 740, 0xFF7C3AED, 0xFFF59E0B, False, True, ["wallet", "cards", "coins", "executive", "bous", "liks"]),
    # Row 2 (6 items)
    gdef("glowing_gold_gwow_chest", "Kòf Lò Lumine Gwow", "Radiant Wooden & Gold Gwow Treasure Chest", "gifts_surprises", 1750, 0xFFF59E0B, 0xFFB45309, False, True, ["chest", "gold", "glowing", "treasure", "kòf", "kado"]),
    gdef("cyber_silver_violet_chest", "Kòf Platin & Mòv VIP", "Cyber Platinum & Amethyst Coin Chest", "vip_premium", 1950, 0xFF8B5CF6, 0xFFCBD5E1, True, True, ["chest", "platinum", "violet", "vip", "kòf", "trezò"]),
    gdef("iridescent_chrome_vault_safe", "Kòfrefò Kwòm & Lò", "Iridescent Chrome Vault with Gold Wheel", "riches_lajan", 1100, 0xFF818CF8, 0xFFF59E0B, False, True, ["safe", "vault", "chrome", "gold", "kòfrefò", "bank"]),
    gdef("gwowapp_contactless_vip_card", "Kat Bankè GwowApp VIP", "Holographic Violet GwowApp Smart Card", "vip_premium", 1650, 0xFF7C3AED, 0xFFEC4899, True, True, ["card", "smartcard", "vip", "gwowapp", "kat", "liks"]),
    gdef("gwow_floating_coins_phone", " telefòn Gwow Lajan", "Smartphone Orbiting Golden Gwow Coins", "luxury_lifestyle", 1300, 0xFF9333EA, 0xFFFACC15, False, True, ["phone", "smartphone", "mobile", "coins", "telefòn", "liks"]),
    gdef("gwow_gold_shopping_cart", "Charyo Liks Pyès Lò", "VIP Shopping Cart Overflowing with Gold", "luxury_lifestyle", 980, 0xFF7C3AED, 0xFFF59E0B, False, True, ["cart", "shopping", "gold", "luxury", "charyo", "liks"]),
    # Row 3 (6 items)
    gdef("radiant_magenta_gwow_box", "Bwat Sipriz Magenta Lò", "Glowing Magenta & Gold Ribbon Gift Box", "gifts_surprises", 560, 0xFFD946EF, 0xFFF59E0B, False, True, ["gift", "box", "magenta", "surprise", "kado", "sipriz"]),
    gdef("grand_gwow_champion_cup", "Koup Chanpyon Gwow Lò", "Grand Golden Gwow 'G' Trophy Cup", "achievements_rewards", 2000, 0xFFFFD700, 0xFF7C3AED, True, True, ["cup", "trophy", "champion", "gwow", "koup", "tròfe"]),
    gdef("gwow_ribbon_medal_of_honor", "Meday Onè Ruban Mòv", "Golden Laurel Medal with Violet Neck Ribbon", "achievements_rewards", 760, 0xFFF59E0B, 0xFF7C3AED, False, True, ["medal", "ribbon", "honor", "award", "meday", "onè"]),
    gdef("supreme_golden_gwow_star", "Gwo Etwal Souvren Lò", "Supreme Beveled 24K Gold Gwow Star", "achievements_rewards", 690, 0xFFFFD700, 0xFF9333EA, False, True, ["star", "supreme", "gold", "gwow", "etwal", "prim"]),
    gdef("imperial_gwow_crest_shield", "Boukliye Enperyal Gwow", "Royal Gold & Violet Armor Crest Shield", "vip_premium", 1250, 0xFF7C3AED, 0xFFFFD700, True, True, ["shield", "imperial", "armor", "vip", "boukliye", "rwayal"]),
    gdef("violet_laurel_grand_rosette", "Gran Sòt Loreya Gwow", "Golden Rosette Seal with Violet Laurel Ribbons", "achievements_rewards", 840, 0xFFF59E0B, 0xFF8B5CF6, False, True, ["rosette", "seal", "laurel", "medal", "meday", "siksè"]),
]

# ==============================================================================
# SHEET 4: 8 Unique Category Crest Badges & Knowledge 3D Gifts
# ==============================================================================
SHEET_4_BOX_DEFS = [
    ((4, 15, 298, 292), gdef("riches_royal_crest_badge", "Anblèm Rwayal Richès", "Crowned Diamond 'Richès' 3D Crest Badge", "riches_lajan", 1500, 0xFFFFD700, 0xFF7C3AED, True, True, ["riches", "crest", "crown", "diamond", "anblèm", "lajan"])),
    ((1252, 35, 1532, 292), gdef("modern_glass_pool_mansion", "Vila Modèn ak Pisin", "Architectural Glass Pool Mansion", "luxury_lifestyle", 5500, 0xFF06B6D4, 0xFFF59E0B, True, True, ["mansion", "villa", "pool", "modern", "vila", "kay", "liks"])),
    ((4, 348, 298, 616), gdef("ediksyon_royal_crest_badge", "Anblèm Rwayal Ediksyon", "Scholar Mortarboard 'Ediksyon' 3D Crest", "achievements_rewards", 1400, 0xFF2563EB, 0xFFFFD700, True, True, ["ediksyon", "education", "crest", "badge", "anblèm", "lekòl"])),
    ((4, 658, 298, 938), gdef("konesans_royal_crest_badge", "Anblèm Rwayal Konesans", "Glowing Brain 'Konesans' 3D Crest Badge", "achievements_rewards", 1450, 0xFF9333EA, 0xFFFFD700, True, True, ["konesans", "knowledge", "brain", "crest", "anblèm", "sajès"])),
    ((306, 706, 494, 932), gdef("glowing_brain_pedestal", "Tròfe Sèvo Lumine", "Neon Violet Genius Brain on Gold Pedestal", "achievements_rewards", 920, 0xFFA855F7, 0xFFF59E0B, False, True, ["brain", "pedestal", "trophy", "konesans", "sèvo", "jeni"])),
    ((895, 710, 1099, 926), gdef("magnifying_glass_research_books", "Loup Rechèch & Liv", "Golden Magnifying Glass & Research Books", "achievements_rewards", 430, 0xFFF59E0B, 0xFFEC4899, False, False, ["magnifying", "research", "books", "loup", "rechèch", "konesans"])),
    ((1102, 682, 1289, 924), gdef("cyber_neural_mind_head", "Espri Neyon Konesans", "Glowing Neural Network Mind Sculpture", "vip_premium", 1600, 0xFF3B82F6, 0xFFEC4899, True, True, ["neural", "mind", "ai", "brain", "konesans", "jeni", "vip"])),
    ((1291, 690, 1522, 924), gdef("neon_violet_bar_chart", "Grafik Neyon Konesans", "Neon Violet & Gold Ascending Bar Chart", "achievements_rewards", 470, 0xFFA855F7, 0xFFFACC15, False, False, ["chart", "bars", "arrow", "growth", "grafik", "konesans", "siksè"])),
]


def carve_vertical_min_alpha(raw_buf, W, y0, y1, x0, x1):
    """Finds the exact vertical minimum-alpha column between two adjacent circular coins
    and zeroes a 1px vertical separator so neither coin rim gets notched."""
    best_x = min(
        range(x0, x1 + 1),
        key=lambda x: sum(raw_buf[(y * W + x) * 4 + 3] for y in range(y0, y1 + 1)),
    )
    for y in range(y0, y1 + 1):
        raw_buf[(y * W + best_x) * 4 + 3] = 0
    return best_x


def carve_seam(raw_buf, W, y0, y1, x0, x1, radius=1):
    width = x1 - x0 + 1
    height = y1 - y0 + 1
    dp = [[1e15] * width for _ in range(height)]
    parent = [[0] * width for _ in range(height)]
    for ix in range(width):
        a = raw_buf[(y0 * W + (x0 + ix)) * 4 + 3]
        dp[0][ix] = float(a * a)
    for iy in range(1, height):
        y = y0 + iy
        for ix in range(width):
            x = x0 + ix
            idx = (y * W + x) * 4
            a = raw_buf[idx + 3]
            grad = 0
            if 0 < x < W - 1:
                idx_l = (y * W + (x - 1)) * 4
                idx_r = (y * W + (x + 1)) * 4
                grad = (
                    abs(int(raw_buf[idx_l]) - int(raw_buf[idx_r]))
                    + abs(int(raw_buf[idx_l + 1]) - int(raw_buf[idx_r + 1]))
                    + abs(int(raw_buf[idx_l + 2]) - int(raw_buf[idx_r + 2]))
                )
            cost = max(0.0, float(a * a) - grad * 35.0)
            best_prev = 1e15
            best_px = ix
            for dx in (-2, -1, 0, 1, 2):
                px = ix + dx
                if 0 <= px < width:
                    val = dp[iy - 1][px] + abs(dx) * 4.0
                    if val < best_prev:
                        best_prev = val
                        best_px = px
            dp[iy][ix] = best_prev + cost
            parent[iy][ix] = best_px
    curr = min(range(width), key=lambda ix: dp[height - 1][ix])
    prev_x = x0 + curr
    for iy in range(height - 1, -1, -1):
        x = x0 + curr
        y = y0 + iy
        for sx in range(min(x, prev_x) - radius, max(x, prev_x) + radius + 1):
            if 0 <= sx < W:
                raw_buf[(y * W + sx) * 4 + 3] = 0
        prev_x = x
        curr = parent[iy][curr]


def expand_soft_shadows(raw_carved, W, H, items, max_dist=10):
    """Multi-source BFS expansion from each gift's core pixels to capture all soft shadows,
    glows, and anti-aliased edges without ever bleeding into a neighboring gift."""
    owner = [[-1] * W for _ in range(H)]
    bfs_q = deque()
    for gid, item in enumerate(items):
        for px, py in item["pixels"]:
            owner[py][px] = gid
            bfs_q.append((px, py, gid, 0))
    while bfs_q:
        cx, cy, gid, d = bfs_q.popleft()
        if d >= max_dist:
            continue
        for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
            if 0 <= nx < W and 0 <= ny < H and owner[ny][nx] == -1:
                a = raw_carved[(ny * W + nx) * 4 + 3]
                if a > 0:
                    owner[ny][nx] = gid
                    item = items[gid]
                    item["pixels"].append((nx, ny))
                    bx0, by0, bx1, by1 = item["box"]
                    item["box"] = [min(bx0, nx), min(by0, ny), max(bx1, nx), max(by1, ny)]
                    bfs_q.append((nx, ny, gid, d + 1))


def export_isolated_item(raw_orig, W, comp, meta, pixel_filter=None):
    bx0, by0, bx1, by1 = comp["box"]
    obj_w = bx1 - bx0 + 1
    obj_h = by1 - by0 + 1

    # Consistent centered square canvas with 12% padding around the tight bounding box
    side = int(max(obj_w, obj_h) * 1.16)
    if side % 2 == 1:
        side += 1
    out_rgba = bytearray(side * side * 4)
    off_x = (side - obj_w) // 2
    off_y = (side - obj_h) // 2

    for px, py in comp["pixels"]:
        src_i = (py * W + px) * 4
        r_val, g_val, b_val, a_val = raw_orig[src_i], raw_orig[src_i + 1], raw_orig[src_i + 2], raw_orig[src_i + 3]
        if pixel_filter is not None and not pixel_filter(px, py, r_val, g_val, b_val, a_val):
            continue
        tx = off_x + (px - bx0)
        ty = off_y + (py - by0)
        if 0 <= tx < side and 0 <= ty < side:
            dst_i = (ty * side + tx) * 4
            out_rgba[dst_i:dst_i + 4] = raw_orig[src_i:src_i + 4]

    cat = meta["category"]
    filename = f"{meta['slug']}.png"
    rel_path = f"gifts/{cat}/{filename}"
    pub_path = os.path.join(PUBLIC_GIFTS_DIR, cat, filename)
    android_path = os.path.join(ANDROID_GIFTS_DIR, cat, filename)

    proc_pub = subprocess.Popen(
        [
            "convert",
            "-size", f"{side}x{side}",
            "-depth", "8",
            "rgba:-",
            "-filter", "Lanczos",
            "-resize", "512x512",
            "-strip",
            "-define", "png:compression-level=9",
            "PNG32:" + pub_path,
        ],
        stdin=subprocess.PIPE,
    )
    proc_pub.communicate(input=out_rgba)
    assert proc_pub.returncode == 0, f"Failed exporting {pub_path}"

    subprocess.run(
        [
            "convert",
            pub_path,
            "-filter", "Lanczos",
            "-resize", "256x256",
            "-strip",
            "-define", "png:compression-level=9",
            "PNG32:" + android_path,
        ],
        check=True,
    )

    return {
        "id": meta["id"],
        "slug": meta["slug"],
        "name": meta["name"],
        "subtitle": meta["subtitle"],
        "category": cat,
        "categoryTitle": meta["categoryTitle"],
        "filePath": rel_path,
        "coinValue": meta["coinValue"],
        "primaryColorHex": f"0x{meta['primaryColorHex']:08X}",
        "secondaryColorHex": f"0x{meta['secondaryColorHex']:08X}",
        "isVip": meta["isVip"],
        "isFullScreenShowcase": meta["isFullScreenShowcase"],
        "keywords": meta["keywords"],
        "originalBounds": {"x": bx0, "y": by0, "width": obj_w, "height": obj_h},
    }


def extract_components(raw_buf, W, H, alpha_thresh, min_area):
    mask = [[raw_buf[(y * W + x) * 4 + 3] >= alpha_thresh for x in range(W)] for y in range(H)]
    vis = [[False] * W for _ in range(H)]
    comps = []
    for y in range(H):
        for x in range(W):
            if mask[y][x] and not vis[y][x]:
                q = deque([(x, y)])
                vis[y][x] = True
                min_x = max_x = x
                min_y = max_y = y
                pixels = []
                while q:
                    cx, cy = q.popleft()
                    pixels.append((cx, cy))
                    if cx < min_x: min_x = cx
                    if cx > max_x: max_x = cx
                    if cy < min_y: min_y = cy
                    if cy > max_y: max_y = cy
                    for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
                        if 0 <= nx < W and 0 <= ny < H and mask[ny][nx] and not vis[ny][nx]:
                            vis[ny][nx] = True
                            q.append((nx, ny))
                if len(pixels) >= min_area:
                    comps.append({"box": [min_x, min_y, max_x, max_y], "pixels": pixels})
    return comps


def merge_two_comps(c1, c2):
    b1, b2 = c1["box"], c2["box"]
    return {
        "box": [min(b1[0], b2[0]), min(b1[1], b2[1]), max(b1[2], b2[2]), max(b1[3], b2[3])],
        "pixels": c1["pixels"] + c2["pixels"],
    }


def process_sheet_0(manifest_gifts):
    W, H = 1536, 1024
    raw_orig = bytearray(subprocess.check_output(["convert", SHEET_0, "-depth", "8", "rgba:-"]))
    raw_carved = bytearray(raw_orig)
    carve_seam(raw_carved, W, 5, 270, 1095, 1130, radius=0)
    carve_seam(raw_carved, W, 5, 270, 1300, 1335, radius=0)
    carve_seam(raw_carved, W, 740, 995, 225, 275, radius=0)
    carve_seam(raw_carved, W, 740, 847, 465, 505, radius=0)
    for y in range(848, 886):
        for x in range(482, 492):
            idx = (y * W + x) * 4
            r, g, b, a = raw_carved[idx], raw_carved[idx + 1], raw_carved[idx + 2], raw_carved[idx + 3]
            if a > 0 and abs((int(r) - int(b)) - 45) <= 28:
                raw_carved[idx + 3] = 0
        raw_carved[(y * W + 485) * 4 + 3] = 0
    carve_seam(raw_carved, W, 886, 995, 465, 505, radius=0)
    carve_seam(raw_carved, W, 740, 995, 890, 930, radius=0)

    comps = extract_components(raw_carved, W, H, alpha_thresh=21, min_area=1500)
    assert len(comps) == 28, f"Sheet 0 expected 28, got {len(comps)}"

    ordered = []
    for r in range(4):
        r_comps = [c for c in comps if r * 250 <= (c["box"][1] + c["box"][3]) / 2 < (r + 1) * 256]
        r_comps.sort(key=lambda c: c["box"][0])
        assert len(r_comps) == 7
        for c_idx, comp in enumerate(r_comps):
            comp["rc"] = (r, c_idx)
            ordered.append(comp)

    expand_soft_shadows(raw_carved, W, H, ordered, max_dist=10)

    for comp in ordered:
        r, c = comp["rc"]
        meta = SHEET_0_DEFS[(r, c)]

        def pfilter(px, py, rv, gv, bv, av, rc=(r, c)):
            if rc == (3, 1) and px >= 484 and (int(rv) - int(bv)) < 35:
                return False
            if rc == (3, 2) and px <= 486 and (int(rv) - int(bv)) > 25:
                return False
            if rc == (0, 4) and px >= 1111 and (int(gv) - int(bv)) > 15:
                return False
            if rc == (0, 5) and px <= 1115 and (int(bv) - int(gv)) > 25 and py < 125:
                return False
            return True

        manifest_gifts.append(export_isolated_item(raw_orig, W, comp, meta, pfilter))


def process_sheet_1(manifest_gifts):
    W, H = 1536, 1024
    raw_orig = bytearray(subprocess.check_output(["convert", SHEET_1, "-depth", "8", "rgba:-"]))
    raw_carved = bytearray(raw_orig)
    comps = extract_components(raw_carved, W, H, alpha_thresh=90, min_area=1200)
    assert len(comps) == 25, f"Sheet 1 expected 25 raw comps, got {len(comps)}"

    # Sort into 4 rows by center-y
    row_ranges = [(0, 320), (320, 600), (600, 815), (815, 1024)]
    ordered = []
    for r_idx, (ry0, ry1) in enumerate(row_ranges):
        r_comps = [c for c in comps if ry0 <= (c["box"][1] + c["box"][3]) // 2 < ry1]
        r_comps.sort(key=lambda c: c["box"][0])
        if r_idx == 2 and len(r_comps) == 7:
            # Merge #4 and #5 in row 2 (compass+protractor and set-square triangle of geometry_compass_set)
            r_comps = r_comps[:4] + [merge_two_comps(r_comps[4], r_comps[5])] + r_comps[6:]
        ordered.extend(r_comps)

    assert len(ordered) == 24, f"Sheet 1 expected 24 merged items, got {len(ordered)}"
    expand_soft_shadows(raw_carved, W, H, ordered, max_dist=12)

    for comp, meta in zip(ordered, SHEET_1_DEFS):
        manifest_gifts.append(export_isolated_item(raw_orig, W, comp, meta))


def process_sheet_2(manifest_gifts):
    W, H = 1536, 1024
    raw_orig = bytearray(subprocess.check_output(["convert", SHEET_2, "-depth", "8", "rgba:-"]))
    raw_carved = bytearray(raw_orig)
    carve_vertical_min_alpha(raw_carved, W, 5, 220, 1155, 1180)

    comps = extract_components(raw_carved, W, H, alpha_thresh=165, min_area=1200)
    assert len(comps) == 42, f"Sheet 2 expected 42 raw comps, got {len(comps)}"

    row_ranges = [(0, 220), (220, 415), (415, 620), (620, 815), (815, 1024)]
    ordered = []
    for r_idx, (ry0, ry1) in enumerate(row_ranges):
        r_comps = [c for c in comps if ry0 <= (c["box"][1] + c["box"][3]) // 2 < ry1]
        r_comps.sort(key=lambda c: c["box"][0])
        if r_idx == 3 and len(r_comps) == 10:
            # Group col 5 (growth chart bars + arrow) and col 6 (cycle top arrow + bottom arrow)
            c5 = merge_two_comps(r_comps[5], r_comps[6])
            c6 = merge_two_comps(r_comps[7], r_comps[8])
            r_comps = r_comps[:5] + [c5, c6, r_comps[9]]
        assert len(r_comps) == 8, f"Sheet 2 Row {r_idx} expected 8 items, got {len(r_comps)}"
        ordered.extend(r_comps)

    assert len(ordered) == 40, f"Sheet 2 expected 40 items, got {len(ordered)}"
    expand_soft_shadows(raw_carved, W, H, ordered, max_dist=10)

    for comp, meta in zip(ordered, SHEET_2_DEFS):
        manifest_gifts.append(export_isolated_item(raw_orig, W, comp, meta))


def process_sheet_3(manifest_gifts):
    W, H = 1536, 1024
    raw_orig = bytearray(subprocess.check_output(["convert", SHEET_3, "-depth", "8", "rgba:-"]))
    raw_carved = bytearray(raw_orig)
    carve_vertical_min_alpha(raw_carved, W, 5, 295, 1055, 1082)

    comps = extract_components(raw_carved, W, H, alpha_thresh=165, min_area=150)
    row_ranges = [(0, 295), (295, 530), (530, 760), (760, 1024)]
    ordered = []
    for r_idx, (ry0, ry1) in enumerate(row_ranges):
        r_comps = [c for c in comps if ry0 <= (c["box"][1] + c["box"][3]) // 2 < ry1]
        primaries = [c for c in r_comps if len(c["pixels"]) >= 15000]
        primaries.sort(key=lambda c: c["box"][0])
        assert len(primaries) == 6, f"Sheet 3 Row {r_idx} expected 6 primaries, got {len(primaries)}"
        extras = [c for c in r_comps if len(c["pixels"]) < 15000]
        for ex in extras:
            ex_cx = (ex["box"][0] + ex["box"][2]) / 2
            nearest_idx = min(range(len(primaries)), key=lambda i: abs(((primaries[i]["box"][0] + primaries[i]["box"][2]) / 2) - ex_cx))
            primaries[nearest_idx] = merge_two_comps(primaries[nearest_idx], ex)
        ordered.extend(primaries)

    assert len(ordered) == 24, f"Sheet 3 expected 24 items, got {len(ordered)}"
    expand_soft_shadows(raw_carved, W, H, ordered, max_dist=10)

    for comp, meta in zip(ordered, SHEET_3_DEFS):
        manifest_gifts.append(export_isolated_item(raw_orig, W, comp, meta))


def process_sheet_4(manifest_gifts):
    """Isolates the 8 unique 3D Category Crest Badges & Knowledge Gifts from Sheet 4,
    converting the white/pale-lavender shelf background to genuine RGBA transparency."""
    W, H = 1536, 1024
    raw_orig = bytearray(subprocess.check_output(["convert", SHEET_4, "-depth", "8", "rgba:-"]))

    for (x0, y0, x1, y1), meta in SHEET_4_BOX_DEFS:
        cw = x1 - x0 + 1
        ch = y1 - y0 + 1
        crop_rgba = bytearray(cw * ch * 4)
        for cy in range(ch):
            sy = y0 + cy
            for cx in range(cw):
                sx = x0 + cx
                si = (sy * W + sx) * 4
                di = (cy * cw + cx) * 4
                crop_rgba[di:di + 4] = raw_orig[si:si + 4]

        # Flood-fill background from all 4 border edges of the crop box
        slug = meta["slug"]
        def is_shelf_bg(rv, gv, bv, cx=0, cy=0):
            mx = max(rv, gv, bv)
            mn = min(rv, gv, bv)
            sat = mx - mn
            # Pure/near white or soft lavender shelf card background & ambient glow
            if mn >= 214 and sat < 46:
                return True
            if bv >= 208 and rv >= 165 and gv >= 130 and (bv - gv) < 110 and (rv - gv) < 75 and sat < 110:
                return True
            if slug == "glowing_brain_pedestal" and cx >= 164 and cy <= 105 and (rv - bv) >= 35:
                return True
            if slug == "glowing_brain_pedestal" and cx <= 32 and 118 <= cy <= 156 and gv >= 100:
                return True
            return False

        bg_mask = [[False] * cw for _ in range(ch)]
        q = deque()
        for cx in range(cw):
            for cy in (0, 1, ch - 2, ch - 1):
                i = (cy * cw + cx) * 4
                if is_shelf_bg(crop_rgba[i], crop_rgba[i + 1], crop_rgba[i + 2], cx, cy) and not bg_mask[cy][cx]:
                    bg_mask[cy][cx] = True
                    q.append((cx, cy))
        for cy in range(ch):
            for cx in (0, 1, cw - 2, cw - 1):
                i = (cy * cw + cx) * 4
                if is_shelf_bg(crop_rgba[i], crop_rgba[i + 1], crop_rgba[i + 2], cx, cy) and not bg_mask[cy][cx]:
                    bg_mask[cy][cx] = True
                    q.append((cx, cy))

        while q:
            cx, cy = q.popleft()
            for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
                if 0 <= nx < cw and 0 <= ny < ch and not bg_mask[ny][nx]:
                    i = (ny * cw + nx) * 4
                    if is_shelf_bg(crop_rgba[i], crop_rgba[i + 1], crop_rgba[i + 2], nx, ny):
                        bg_mask[ny][nx] = True
                        q.append((nx, ny))

        # Keep only significant foreground connected components (area >= 800) to discard stray specks
        vis_fg = [[False] * cw for _ in range(ch)]
        fg_pixels = []
        min_fx, min_fy, max_fx, max_fy = cw, ch, 0, 0
        for sy_c in range(ch):
            for sx_c in range(cw):
                if not bg_mask[sy_c][sx_c] and not vis_fg[sy_c][sx_c]:
                    comp_pts = []
                    fq = deque([(sx_c, sy_c)])
                    vis_fg[sy_c][sx_c] = True
                    while fq:
                        cx, cy = fq.popleft()
                        comp_pts.append((cx, cy))
                        for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1)):
                            if 0 <= nx < cw and 0 <= ny < ch and not bg_mask[ny][nx] and not vis_fg[ny][nx]:
                                vis_fg[ny][nx] = True
                                fq.append((nx, ny))
                    if len(comp_pts) >= 800:
                        for cx, cy in comp_pts:
                            fg_pixels.append((cx, cy))
                            if cx < min_fx: min_fx = cx
                            if cx > max_fx: max_fx = cx
                            if cy < min_fy: min_fy = cy
                            if cy > max_fy: max_fy = cy
                    else:
                        for cx, cy in comp_pts:
                            bg_mask[cy][cx] = True

        for cy in range(ch):
            for cx in range(cw):
                i = (cy * cw + cx) * 4
                if bg_mask[cy][cx]:
                    crop_rgba[i + 3] = 0
                else:
                    adj_bg = sum(
                        1 for nx, ny in ((cx - 1, cy), (cx + 1, cy), (cx, cy - 1), (cx, cy + 1))
                        if not (0 <= nx < cw and 0 <= ny < ch) or bg_mask[ny][nx]
                    )
                    if adj_bg >= 2:
                        crop_rgba[i + 3] = 140
                    elif adj_bg == 1:
                        crop_rgba[i + 3] = 215
                    else:
                        crop_rgba[i + 3] = 255

        comp = {
            "box": [min_fx, min_fy, max_fx, max_fy],
            "pixels": fg_pixels,
        }
        manifest_gifts.append(export_isolated_item(crop_rgba, cw, comp, meta))


def main():
    for base_dir in (PUBLIC_GIFTS_DIR, ANDROID_GIFTS_DIR):
        if os.path.exists(base_dir):
            shutil.rmtree(base_dir)
        os.makedirs(base_dir, exist_ok=True)
        for cat in CATEGORY_TITLES:
            os.makedirs(os.path.join(base_dir, cat), exist_ok=True)

    manifest_gifts = []
    process_sheet_0(manifest_gifts)
    process_sheet_1(manifest_gifts)
    process_sheet_2(manifest_gifts)
    process_sheet_3(manifest_gifts)
    process_sheet_4(manifest_gifts)

    manifest = {
        "version": "2.0.0",
        "totalCount": len(manifest_gifts),
        "format": "PNG32_RGBA",
        "categories": [
            {"id": k, "title": v} for k, v in CATEGORY_TITLES.items()
        ],
        "gifts": manifest_gifts,
    }

    for base_dir in (PUBLIC_GIFTS_DIR, ANDROID_GIFTS_DIR):
        with open(os.path.join(base_dir, "gifts_manifest.json"), "w", encoding="utf-8") as f:
            json.dump(manifest, f, ensure_ascii=False, indent=2)

    print(f"Successfully exported {len(manifest_gifts)} isolated 3D gifts across {len(CATEGORY_TITLES)} categories!")
    for cat_id, cat_title in CATEGORY_TITLES.items():
        cnt = sum(1 for g in manifest_gifts if g["category"] == cat_id)
        print(f"  - {cat_title} ({cat_id}): {cnt} gifts")


if __name__ == "__main__":
    main()
