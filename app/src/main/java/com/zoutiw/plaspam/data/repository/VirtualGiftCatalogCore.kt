package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem

internal val VIRTUAL_GIFT_LEGACY_ALIAS_MAP = mapOf(
    "gift_diamond" to "gift_sapphire_blue_diamond",
    "gift_crystal_lotus" to "gift_pink_rose_diamond",
    "gift_love_ring" to "gift_blue_diamond_ring",
    "gift_crown" to "gift_imperial_royal_crown",
    "gift_crystal_crown" to "gift_imperial_royal_crown",
    "gift_vip_scepter" to "gift_imperial_royal_crown",
    "gift_treasure" to "gift_golden_treasure_chest",
    "gift_royal" to "gift_royal_surprise_box",
    "gift_trophy" to "gift_golden_champion_trophy",
    "gift_sports_car" to "gift_golden_supercar",
    "gift_neon_roadster" to "gift_golden_supercar",
    "gift_sportscar" to "gift_golden_supercar",
    "gift_luxury_yacht" to "gift_mega_luxury_yacht",
    "gift_castle" to "gift_luxury_pool_villa",
    "gift_rocket" to "gift_vip_private_jet",
    "gift_medal" to "gift_gold_coin_stacks"
)

internal fun buildMasterVirtualGiftCatalogCore(): List<VirtualGiftItem> = listOf(
    VirtualGiftItem(
        id = "gift_ruby_money_bag", slug = "ruby_money_bag",
        name = "Sak Lajan Rwayal", subtitle = "Ruby Fortune Money Bag",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/ruby_money_bag.png",
        coinValue = 100, primaryColorHex = 0xFFE11D48, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("money", "bag", "lajan", "sak", "riches", "dollar")
    ),
    VirtualGiftItem(
        id = "gift_gold_coin_stacks", slug = "gold_coin_stacks",
        name = "Pil Pyès Lò", subtitle = "Golden Dollar Coin Stacks",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/gold_coin_stacks.png",
        coinValue = 50, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFFBBF24,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("coins", "gold", "pyès", "lò", "lajan", "riches")
    ),
    VirtualGiftItem(
        id = "gift_gold_bullion_bars", slug = "gold_bullion_bars",
        name = "Lengò Lò 24K", subtitle = "24K Pure Gold Bullion",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/gold_bullion_bars.png",
        coinValue = 500, primaryColorHex = 0xFFD97706, secondaryColorHex = 0xFFFDE047,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("gold", "bars", "bullion", "lengò", "lò", "riches")
    ),
    VirtualGiftItem(
        id = "gift_sapphire_blue_diamond", slug = "sapphire_blue_diamond",
        name = "Dyaman Ble Rwayal", subtitle = "Imperial Cut Blue Diamond",
        category = VirtualGiftCategory.DIAMONDS_BIJOU, filePath = "gifts/diamonds_bijou/sapphire_blue_diamond.png",
        coinValue = 450, primaryColorHex = 0xFF00E5FF, secondaryColorHex = 0xFF2563EB,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("diamond", "blue", "dyaman", "ble", "bijou", "gem")
    ),
    VirtualGiftItem(
        id = "gift_pink_rose_diamond", slug = "pink_rose_diamond",
        name = "Dyaman Wòz Enperyal", subtitle = "Radiant Pink Rose Diamond",
        category = VirtualGiftCategory.DIAMONDS_BIJOU, filePath = "gifts/diamonds_bijou/pink_rose_diamond.png",
        coinValue = 550, primaryColorHex = 0xFFEC4899, secondaryColorHex = 0xFFF43F5E,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("diamond", "pink", "dyaman", "wòz", "bijou", "crystal")
    ),
    VirtualGiftItem(
        id = "gift_imperial_royal_crown", slug = "imperial_royal_crown",
        name = "Kouwòn Enperyal VIP", subtitle = "Sovereign Jeweled Crown",
        category = VirtualGiftCategory.VIP_PREMIUM, filePath = "gifts/vip_premium/imperial_royal_crown.png",
        coinValue = 2500, primaryColorHex = 0xFFFFD700, secondaryColorHex = 0xFF9333EA,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("crown", "vip", "king", "queen", "kouwòn", "rwayal")
    ),
    VirtualGiftItem(
        id = "gift_golden_treasure_chest", slug = "golden_treasure_chest",
        name = "Kòf Trezò Lò", subtitle = "Overflowing Royal Treasure Chest",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/golden_treasure_chest.png",
        coinValue = 1000, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFB45309,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("treasure", "chest", "kòf", "trezò", "kado", "surprise")
    ),
    VirtualGiftItem(
        id = "gift_cash_bundle_stack", slug = "cash_bundle_stack",
        name = "Lyas Dola Vèt", subtitle = "Crisp Dollar Bill Stack",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/cash_bundle_stack.png",
        coinValue = 150, primaryColorHex = 0xFF16A34A, secondaryColorHex = 0xFFFACC15,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("cash", "bills", "dollar", "lyas", "dola", "lajan")
    ),
    VirtualGiftItem(
        id = "gift_double_gold_coins", slug = "double_gold_coins",
        name = "Trezò Pyès Lò", subtitle = "Twin Golden Coin Towers",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/double_gold_coins.png",
        coinValue = 80, primaryColorHex = 0xFFEAB308, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("coins", "gold", "tower", "pyès", "lò", "trezò")
    ),
    VirtualGiftItem(
        id = "gift_amethyst_money_bag", slug = "amethyst_money_bag",
        name = "Sak Fòtin Mòv VIP", subtitle = "Amethyst VIP Fortune Sack",
        category = VirtualGiftCategory.VIP_PREMIUM, filePath = "gifts/vip_premium/amethyst_money_bag.png",
        coinValue = 750, primaryColorHex = 0xFF9333EA, secondaryColorHex = 0xFFF59E0B,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("vip", "purple", "bag", "sak", "fòtin", "mòv")
    ),
    VirtualGiftItem(
        id = "gift_luxury_cash_wallet", slug = "luxury_cash_wallet",
        name = "Bous Liks Dola", subtitle = "Executive Leather Cash Wallet",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/luxury_cash_wallet.png",
        coinValue = 120, primaryColorHex = 0xFFDC2626, secondaryColorHex = 0xFF16A34A,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("wallet", "cash", "bous", "dola", "lajan")
    ),
    VirtualGiftItem(
        id = "gift_vip_platinum_card", slug = "vip_platinum_card",
        name = "Kat Kredi Platinum VIP", subtitle = "Unlimited VIP Sapphire Card",
        category = VirtualGiftCategory.VIP_PREMIUM, filePath = "gifts/vip_premium/vip_platinum_card.png",
        coinValue = 1800, primaryColorHex = 0xFF2563EB, secondaryColorHex = 0xFFFACC15,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("card", "credit", "vip", "kat", "platinum", "bank")
    ),
    VirtualGiftItem(
        id = "gift_golden_piggy_bank", slug = "golden_piggy_bank",
        name = "Tireli Fòtin Lò", subtitle = "Lucky Golden Coin Piggy Bank",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/golden_piggy_bank.png",
        coinValue = 60, primaryColorHex = 0xFFF43F5E, secondaryColorHex = 0xFFFBBF24,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("piggy", "bank", "savings", "tireli", "ekonomi", "lò")
    ),
    VirtualGiftItem(
        id = "gift_titanium_vault_safe", slug = "titanium_vault_safe",
        name = "Kòfrefò Sekirite", subtitle = "Titanium Gold-Wheel Vault",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/titanium_vault_safe.png",
        coinValue = 600, primaryColorHex = 0xFF6366F1, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("safe", "vault", "kòfrefò", "sekirite", "bank", "lò")
    ),
    VirtualGiftItem(
        id = "gift_central_wealth_bank", slug = "central_wealth_bank",
        name = "Bank Santral Richès", subtitle = "Grand Imperial Wealth Bank",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/central_wealth_bank.png",
        coinValue = 1200, primaryColorHex = 0xFF6366F1, secondaryColorHex = 0xFFFACC15,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("bank", "empire", "wealth", "riches", "santral", "finans")
    ),
    VirtualGiftItem(
        id = "gift_golden_growth_chart", slug = "golden_growth_chart",
        name = "Grafik Siksè Lò", subtitle = "Golden Breakout Growth Chart",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/golden_growth_chart.png",
        coinValue = 300, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFFDE047,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("chart", "growth", "success", "grafik", "siksè", "monte")
    ),
    VirtualGiftItem(
        id = "gift_prosperity_money_tree", slug = "prosperity_money_tree",
        name = "Pyebwa Pwosperite", subtitle = "Blooming Golden Coin Tree",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/prosperity_money_tree.png",
        coinValue = 400, primaryColorHex = 0xFF16A34A, secondaryColorHex = 0xFFFACC15,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("tree", "prosperity", "growth", "pyebwa", "pwosperite", "lò")
    ),
    VirtualGiftItem(
        id = "gift_creator_tip_hand", slug = "creator_tip_hand",
        name = "Men Sipò Kreyatè", subtitle = "Direct Creator Gold Coin Tip",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/creator_tip_hand.png",
        coinValue = 99, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFFB923C,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("support", "creator", "tip", "hand", "sipò", "kreyatè", "men")
    ),
    VirtualGiftItem(
        id = "gift_winged_flying_cash", slug = "winged_flying_cash",
        name = "Lajan ak Zèl", subtitle = "Winged Turbo Cash Boost",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/winged_flying_cash.png",
        coinValue = 250, primaryColorHex = 0xFF22C55E, secondaryColorHex = 0xFFFACC15,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("flying", "cash", "wings", "boost", "lajan", "zèl", "kado")
    ),
    VirtualGiftItem(
        id = "gift_blue_diamond_ring", slug = "blue_diamond_ring",
        name = "Bag Dyaman Solitè", subtitle = "24K Gold Sapphire Diamond Ring",
        category = VirtualGiftCategory.DIAMONDS_BIJOU, filePath = "gifts/diamonds_bijou/blue_diamond_ring.png",
        coinValue = 880, primaryColorHex = 0xFF00E5FF, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("ring", "diamond", "jewelry", "bag", "dyaman", "bijou")
    ),
    VirtualGiftItem(
        id = "gift_golden_champion_trophy", slug = "golden_champion_trophy",
        name = "Tròfe Chanpyon Lò", subtitle = "Supreme Champion Gold Cup",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/golden_champion_trophy.png",
        coinValue = 1600, primaryColorHex = 0xFFFFD700, secondaryColorHex = 0xFFD97706,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("trophy", "champion", "winner", "tròfe", "chanpyon", "prim")
    ),
    VirtualGiftItem(
        id = "gift_luxury_pool_villa", slug = "luxury_pool_villa",
        name = "Vila Liks ak Pisin", subtitle = "Tropical Oceanfront Pool Estate",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/luxury_pool_villa.png",
        coinValue = 5000, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFF06B6D4,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("villa", "mansion", "house", "pool", "vila", "kay", "liks")
    ),
    VirtualGiftItem(
        id = "gift_golden_supercar", slug = "golden_supercar",
        name = "Supermachin Lò", subtitle = "Golden V12 Exotic Hypercar",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/golden_supercar.png",
        coinValue = 2200, primaryColorHex = 0xFFFACC15, secondaryColorHex = 0xFFEA580C,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("car", "supercar", "sports car", "machin", "liks", "lò")
    ),
    VirtualGiftItem(
        id = "gift_mega_luxury_yacht", slug = "mega_luxury_yacht",
        name = "Yatch Liks Rwayal", subtitle = "Sovereign Ocean Mega Yacht",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/mega_luxury_yacht.png",
        coinValue = 2800, primaryColorHex = 0xFF0EA5E9, secondaryColorHex = 0xFF38BDF8,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("yacht", "boat", "cruise", "yatch", "bato", "liks")
    ),
    VirtualGiftItem(
        id = "gift_vip_private_jet", slug = "vip_private_jet",
        name = "Jet Prive VIP", subtitle = "Supersonic VIP Executive Jet",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/vip_private_jet.png",
        coinValue = 3500, primaryColorHex = 0xFF8B5CF6, secondaryColorHex = 0xFF38BDF8,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("jet", "plane", "airplane", "avyon", "prive", "liks", "vip")
    ),
    VirtualGiftItem(
        id = "gift_luxury_shopping_bags", slug = "luxury_shopping_bags",
        name = "Sak Shopping Liks", subtitle = "Designer VIP Couture Bags",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/luxury_shopping_bags.png",
        coinValue = 350, primaryColorHex = 0xFF9333EA, secondaryColorHex = 0xFFEC4899,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("shopping", "bags", "fashion", "sak", "mòd", "liks")
    ),
    VirtualGiftItem(
        id = "gift_royal_surprise_box", slug = "royal_surprise_box",
        name = "Bwat Kado Sipriz", subtitle = "Golden Ribbon Surprise Box",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/royal_surprise_box.png",
        coinValue = 200, primaryColorHex = 0xFFEF4444, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("gift", "box", "surprise", "present", "kado", "bwat", "sipriz")
    ),
    VirtualGiftItem(
        id = "gift_diamond_treasure_sack", slug = "diamond_treasure_sack",
        name = "Sak Dyaman Rwayal", subtitle = "Golden Sack Overflowing with Diamonds",
        category = VirtualGiftCategory.DIAMONDS_BIJOU, filePath = "gifts/diamonds_bijou/diamond_treasure_sack.png",
        coinValue = 1500, primaryColorHex = 0xFF00E5FF, secondaryColorHex = 0xFFF59E0B,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("diamonds", "sack", "treasure", "dyaman", "sak", "bijou")
    )
)
