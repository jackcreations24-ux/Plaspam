package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem

internal fun buildMasterVirtualGiftCatalogEducationAndVip(): List<VirtualGiftItem> = listOf(
    VirtualGiftItem(
        id = "gift_graduation_cap_royal", slug = "graduation_cap_royal",
        name = "Tokè Gradyasyon Rwayal", subtitle = "Royal Violet & Gold Mortarboard",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/graduation_cap_royal.png",
        coinValue = 450, primaryColorHex = 0xFF7C3AED, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("graduation", "cap", "ediksyon", "lekòl", "diplòm", "siksè")
    ),
    VirtualGiftItem(
        id = "gift_diploma_scroll_seal", slug = "diploma_scroll_seal",
        name = "Diplòm Sètifye Lò", subtitle = "Sealed Honor Diploma Scroll",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/diploma_scroll_seal.png",
        coinValue = 380, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFEF4444,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("diploma", "scroll", "certificate", "ediksyon", "diplòm", "siksè")
    ),
    VirtualGiftItem(
        id = "gift_royal_book_stack", slug = "royal_book_stack",
        name = "Pil Liv Konesans", subtitle = "Trilogy of Knowledge Books",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/royal_book_stack.png",
        coinValue = 220, primaryColorHex = 0xFF2563EB, secondaryColorHex = 0xFFEF4444,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("books", "library", "study", "liv", "ediksyon", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_glowing_book_of_knowledge", slug = "glowing_book_of_knowledge",
        name = "Liv Limyè Sajès", subtitle = "Radiant Open Book of Wisdom",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/glowing_book_of_knowledge.png",
        coinValue = 650, primaryColorHex = 0xFFFACC15, secondaryColorHex = 0xFF7C3AED,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("book", "wisdom", "light", "liv", "konesans", "sajès", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_elearning_graduation_laptop", slug = "elearning_graduation_laptop",
        name = "Laptop Akademi VIP", subtitle = "Masterclass E-Learning Laptop",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/elearning_graduation_laptop.png",
        coinValue = 950, primaryColorHex = 0xFF6366F1, secondaryColorHex = 0xFF8B5CF6,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("laptop", "computer", "course", "ediksyon", "teknoloji", "liks")
    ),
    VirtualGiftItem(
        id = "gift_golden_world_globe", slug = "golden_world_globe",
        name = "Glòb Mondyal Lò", subtitle = "Golden Sovereign World Globe",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/golden_world_globe.png",
        coinValue = 520, primaryColorHex = 0xFF0EA5E9, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("globe", "world", "earth", "monn", "ediksyon", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_creative_art_pencil_cup", slug = "creative_art_pencil_cup",
        name = "Bwat Kreyon Kreyatif", subtitle = "Creator Art Pencils & Brush Cup",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/creative_art_pencil_cup.png",
        coinValue = 120, primaryColorHex = 0xFF9333EA, secondaryColorHex = 0xFFFACC15,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("pencils", "art", "ruler", "brush", "kreyon", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_science_lab_microscope", slug = "science_lab_microscope",
        name = "Mikwoskòp Laboratwa", subtitle = "Precision 3D Research Microscope",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/science_lab_microscope.png",
        coinValue = 420, primaryColorHex = 0xFF8B5CF6, secondaryColorHex = 0xFF6366F1,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("microscope", "science", "lab", "syans", "konesans", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_chemistry_lab_flasks", slug = "chemistry_lab_flasks",
        name = "Flakon Chimi Lumine", subtitle = "Neon Blue & Pink Alchemy Flasks",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/chemistry_lab_flasks.png",
        coinValue = 260, primaryColorHex = 0xFF06B6D4, secondaryColorHex = 0xFFEC4899,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("chemistry", "flasks", "science", "lab", "chimi", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_quantum_atom_model", slug = "quantum_atom_model",
        name = "Atòm Enèji Kwantik", subtitle = "Golden & Cyan Quantum Atom",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/quantum_atom_model.png",
        coinValue = 480, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFF0EA5E9,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("atom", "physics", "quantum", "science", "syans", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_dna_double_helix", slug = "dna_double_helix",
        name = "ADN Jeni Kreyatè", subtitle = "Glowing Violet & Cyan DNA Helix",
        category = VirtualGiftCategory.VIP_PREMIUM, filePath = "gifts/vip_premium/dna_double_helix.png",
        coinValue = 580, primaryColorHex = 0xFF9333EA, secondaryColorHex = 0xFF00E5FF,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("dna", "genetics", "science", "geni", "syans", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_bright_idea_lightbulb", slug = "bright_idea_lightbulb",
        name = "Anpoul Gwo Ide Lò", subtitle = "Brilliant Golden Idea Bulb",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/bright_idea_lightbulb.png",
        coinValue = 320, primaryColorHex = 0xFFFACC15, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("idea", "lightbulb", "innovation", "ide", "limyè", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_aplus_honor_chalkboard", slug = "aplus_honor_chalkboard",
        name = "Tablo A+ Ekselans", subtitle = "Golden Frame A+ Honor Board",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/aplus_honor_chalkboard.png",
        coinValue = 360, primaryColorHex = 0xFF16A34A, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("aplus", "board", "grade", "school", "tablo", "ekselans", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_academy_schoolhouse", slug = "academy_schoolhouse",
        name = "Akademi Ekselans", subtitle = "Grand Golden Bell Academy",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/academy_schoolhouse.png",
        coinValue = 850, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFEF4444,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("school", "academy", "campus", "lekòl", "akademi", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_audiobook_headphones_stack", slug = "audiobook_headphones_stack",
        name = "Kask Odyo & Liv", subtitle = "Golden Studio Headphones & Books",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/audiobook_headphones_stack.png",
        coinValue = 390, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFF9333EA,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("headphones", "audiobook", "music", "kask", "liv", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_astronomy_star_telescope", slug = "astronomy_star_telescope",
        name = "Teleskòp Etwal Lò", subtitle = "Golden Observatory Star Telescope",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/astronomy_star_telescope.png",
        coinValue = 620, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFF6366F1,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("telescope", "stars", "astronomy", "teleskòp", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_golden_smart_calculator", slug = "golden_smart_calculator",
        name = "Kalkilatris Finans Lò", subtitle = "24K Gold & Violet Smart Calculator",
        category = VirtualGiftCategory.RICHES_LAJAN, filePath = "gifts/riches_lajan/golden_smart_calculator.png",
        coinValue = 180, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFF9333EA,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("calculator", "math", "finance", "kalkilatris", "lajan", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_geometry_compass_set", slug = "geometry_compass_set",
        name = "Konpa Achitèk Lò", subtitle = "Golden Architect Compass & Set Square",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/geometry_compass_set.png",
        coinValue = 240, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFD97706,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("compass", "geometry", "ruler", "konpa", "matematik", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_master_checklist_notepad", slug = "master_checklist_notepad",
        name = "Kayè Plan Siksè", subtitle = "Verified Master Plan Notepad",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/master_checklist_notepad.png",
        coinValue = 190, primaryColorHex = 0xFF8B5CF6, secondaryColorHex = 0xFF22C55E,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("notepad", "checklist", "plan", "kayè", "siksè", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_graduation_milestone_calendar", slug = "graduation_milestone_calendar",
        name = "Kalandriye Gradyasyon", subtitle = "Academic Milestone Calendar",
        category = VirtualGiftCategory.GIFTS_SURPRISES, filePath = "gifts/gifts_surprises/graduation_milestone_calendar.png",
        coinValue = 210, primaryColorHex = 0xFF8B5CF6, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("calendar", "graduation", "date", "kalandriye", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_laurel_graduation_trophy", slug = "laurel_graduation_trophy",
        name = "Tròfe Loreya Akademik", subtitle = "Golden Laurel Scholar Trophy Cup",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/laurel_graduation_trophy.png",
        coinValue = 1400, primaryColorHex = 0xFFFFD700, secondaryColorHex = 0xFF7C3AED,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("trophy", "graduation", "laurel", "tròfe", "loreya", "siksè")
    ),
    VirtualGiftItem(
        id = "gift_violet_genius_brain", slug = "violet_genius_brain",
        name = "Sèvo Jeni Mòv 3D", subtitle = "Hyper-Intelligent Violet Brain",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/violet_genius_brain.png",
        coinValue = 780, primaryColorHex = 0xFF9333EA, secondaryColorHex = 0xFFD946EF,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("brain", "genius", "mind", "sèvo", "jeni", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_graduating_scholars_duo", slug = "graduating_scholars_duo",
        name = "Elèv Loreya Plaspam", subtitle = "Graduating Honors Scholars Duo",
        category = VirtualGiftCategory.VIP_PREMIUM, filePath = "gifts/vip_premium/graduating_scholars_duo.png",
        coinValue = 1900, primaryColorHex = 0xFF7C3AED, secondaryColorHex = 0xFFF59E0B,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("graduates", "students", "scholars", "elèv", "loreya", "ediksyon")
    ),
    VirtualGiftItem(
        id = "gift_royal_diamond_cluster", slug = "royal_diamond_cluster",
        name = "Bouchon Dyaman Rwayal", subtitle = "Multi-Carat Blue & Amethyst Diamonds",
        category = VirtualGiftCategory.DIAMONDS_BIJOU, filePath = "gifts/diamonds_bijou/royal_diamond_cluster.png",
        coinValue = 1100, primaryColorHex = 0xFF00E5FF, secondaryColorHex = 0xFFA855F7,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("diamonds", "cluster", "gems", "dyaman", "bijou", "kristal")
    ),
    VirtualGiftItem(
        id = "gift_modern_glass_pool_mansion", slug = "modern_glass_pool_mansion",
        name = "Vila Modèn ak Pisin", subtitle = "Architectural Glass Pool Mansion",
        category = VirtualGiftCategory.LUXURY_LIFESTYLE, filePath = "gifts/luxury_lifestyle/modern_glass_pool_mansion.png",
        coinValue = 5500, primaryColorHex = 0xFF06B6D4, secondaryColorHex = 0xFFF59E0B,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("mansion", "villa", "pool", "modern", "vila", "kay", "liks")
    ),
    VirtualGiftItem(
        id = "gift_ediksyon_royal_crest_badge", slug = "ediksyon_royal_crest_badge",
        name = "Anblèm Rwayal Ediksyon", subtitle = "Scholar Mortarboard 'Ediksyon' 3D Crest",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/ediksyon_royal_crest_badge.png",
        coinValue = 1400, primaryColorHex = 0xFF2563EB, secondaryColorHex = 0xFFFFD700,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("ediksyon", "education", "crest", "badge", "anblèm", "lekòl")
    ),
    VirtualGiftItem(
        id = "gift_konesans_royal_crest_badge", slug = "konesans_royal_crest_badge",
        name = "Anblèm Rwayal Konesans", subtitle = "Glowing Brain 'Konesans' 3D Crest Badge",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/konesans_royal_crest_badge.png",
        coinValue = 1450, primaryColorHex = 0xFF9333EA, secondaryColorHex = 0xFFFFD700,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("konesans", "knowledge", "brain", "crest", "anblèm", "sajès")
    ),
    VirtualGiftItem(
        id = "gift_glowing_brain_pedestal", slug = "glowing_brain_pedestal",
        name = "Tròfe Sèvo Lumine", subtitle = "Neon Violet Genius Brain on Gold Pedestal",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/glowing_brain_pedestal.png",
        coinValue = 920, primaryColorHex = 0xFFA855F7, secondaryColorHex = 0xFFF59E0B,
        isVip = false, isFullScreenShowcase = true,
        keywords = listOf("brain", "pedestal", "trophy", "konesans", "sèvo", "jeni")
    ),
    VirtualGiftItem(
        id = "gift_magnifying_glass_research_books", slug = "magnifying_glass_research_books",
        name = "Loup Rechèch & Liv", subtitle = "Golden Magnifying Glass & Research Books",
        category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS, filePath = "gifts/achievements_rewards/magnifying_glass_research_books.png",
        coinValue = 430, primaryColorHex = 0xFFF59E0B, secondaryColorHex = 0xFFEC4899,
        isVip = false, isFullScreenShowcase = false,
        keywords = listOf("magnifying", "research", "books", "loup", "rechèch", "konesans")
    ),
    VirtualGiftItem(
        id = "gift_cyber_neural_mind_head", slug = "cyber_neural_mind_head",
        name = "Espri Neyon Konesans", subtitle = "Glowing Neural Network Mind Sculpture",
        category = VirtualGiftCategory.VIP_PREMIUM, filePath = "gifts/vip_premium/cyber_neural_mind_head.png",
        coinValue = 1600, primaryColorHex = 0xFF3B82F6, secondaryColorHex = 0xFFEC4899,
        isVip = true, isFullScreenShowcase = true,
        keywords = listOf("neural", "mind", "ai", "brain", "konesans", "jeni", "vip")
    )
)
