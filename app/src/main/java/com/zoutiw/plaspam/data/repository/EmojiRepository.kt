package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.InputStreamReader
import java.util.concurrent.atomic.AtomicBoolean

class EmojiRepository(
    context: Context? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private var appContext: Context? = context?.applicationContext ?: context
    private val ioScope = CoroutineScope(ioDispatcher + SupervisorJob())
    private val isManifestLoaded = AtomicBoolean(false)
    private val isLoadingManifest = AtomicBoolean(false)

    private val _emojis = MutableStateFlow<List<EmojiItem>>(createFallbackSeedEmojis())
    val emojis: StateFlow<List<EmojiItem>> = _emojis.asStateFlow()

    private val _recentEmojiIds = MutableStateFlow<List<String>>(emptyList())
    val recentEmojiIds: StateFlow<List<String>> = _recentEmojiIds.asStateFlow()

    private val prefs: SharedPreferences?
        get() {
            val ctx = appContext ?: return null
            val target = ctx.getSharedPreferences("plaspam_emoji_prefs", Context.MODE_PRIVATE)
            com.zoutiw.plaspam.data.local.PlaspamLegacyPrefsMigrator.migrateIfNeeded(
                context = ctx,
                legacyPrefsName = "gwow_emoji_prefs",
                targetPrefs = target
            )
            return target
        }

    init {
        if (appContext != null) {
            ioScope.launch {
                loadRecentsFromPrefs()
                loadManifestFromAssets()
            }
        }
    }

    fun attachContextIfNeeded(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext ?: context
            ioScope.launch {
                loadRecentsFromPrefs()
                loadManifestFromAssets()
            }
        } else if (!isManifestLoaded.get()) {
            ioScope.launch {
                loadManifestFromAssets()
            }
        }
    }

    private fun loadRecentsFromPrefs() {
        val saved = prefs?.getString("recent_emojis_csv", "") ?: ""
        if (saved.isNotBlank()) {
            _recentEmojiIds.value = saved.split(",").filter { it.isNotBlank() }
        }
    }

    fun recordRecentEmoji(emojiId: String) {
        val current = _recentEmojiIds.value.toMutableList()
        current.remove(emojiId)
        current.add(0, emojiId)
        val trimmed = current.take(25)
        _recentEmojiIds.value = trimmed
        prefs?.edit()?.putString("recent_emojis_csv", trimmed.joinToString(","))?.apply()
    }

    fun getRecentEmojis(): List<EmojiItem> {
        val all = _emojis.value
        val map = all.associateBy { it.id }
        return _recentEmojiIds.value.mapNotNull { map[it] }.distinctBy { it.filePath }
    }

    fun loadManifestFromAssets() {
        val ctx = appContext
        if (ctx == null) {
            if (_emojis.value.isEmpty()) {
                _emojis.value = createFallbackSeedEmojis()
            }
            return
        }
        if (isManifestLoaded.get() || !isLoadingManifest.compareAndSet(false, true)) {
            return
        }

        try {
            val assetStream = ctx.assets.open("emojis/emojis_manifest.json")
            val jsonText = InputStreamReader(assetStream).use { it.readText() }
            val root = JSONObject(jsonText)
            val jsonArray = root.optJSONArray("emojis")
            if (jsonArray != null && jsonArray.length() > 0) {
                val list = ArrayList<EmojiItem>(jsonArray.length())
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val id = obj.getString("id")
                    val name = obj.getString("name")
                    val catStr = obj.getString("category")
                    val filePath = obj.getString("filePath")
                    val assetType = obj.optString("assetType", "3d_emoji")
                    val isAnim = obj.optBoolean("isAnimated", false)
                    val isPrimaryUnique = obj.optBoolean("isPrimaryUnique", i < 70)

                    val kwArray = obj.optJSONArray("keywords")
                    val keywords = mutableListOf<String>()
                    if (kwArray != null) {
                        for (k in 0 until kwArray.length()) {
                            keywords.add(kwArray.getString(k))
                        }
                    }

                    list.add(
                        EmojiItem(
                            id = id,
                            name = name,
                            category = EmojiCategory.fromId(catStr),
                            filePath = filePath,
                            keywords = keywords,
                            assetType = assetType,
                            isAnimated = isAnim,
                            isPrimaryUnique = isPrimaryUnique
                        )
                    )
                }
                val virtualGiftEmojis = VirtualGiftRepository.createMaster28GiftCatalog().map { it.toEmojiItem() }
                val existingIds = list.map { it.id }.toSet()
                list.addAll(virtualGiftEmojis.filter { it.id !in existingIds })
                _emojis.value = list
                isManifestLoaded.set(true)
            } else if (_emojis.value.isEmpty()) {
                _emojis.value = createFallbackSeedEmojis()
            }
        } catch (e: Exception) {
            if (_emojis.value.isEmpty()) {
                _emojis.value = createFallbackSeedEmojis()
            }
        } finally {
            isLoadingManifest.set(false)
        }
    }

    fun getAllEmojis(): List<EmojiItem> = _emojis.value

    /**
     * Returns only the visually unique primary 3D emojis for the picker grid so no duplicate
     * images ever appear side-by-side.
     */
    fun getUniqueEmojis(): List<EmojiItem> {
        val unique = _emojis.value.filter { it.isPrimaryUnique }
        return if (unique.isNotEmpty()) unique else _emojis.value
    }

    fun getByCategory(category: EmojiCategory): List<EmojiItem> {
        val uniquePool = getUniqueEmojis()
        return when (category) {
            EmojiCategory.ALL -> uniquePool
            EmojiCategory.RECENT -> getRecentEmojis()
            else -> uniquePool.filter { it.category == category }
        }
    }

    fun searchEmojis(query: String, category: EmojiCategory = EmojiCategory.ALL): List<EmojiItem> {
        val q = query.trim().lowercase()
        val baseList = getByCategory(category)
        if (q.isBlank()) return baseList

        return baseList.filter { item ->
            item.name.lowercase().contains(q) ||
                item.keywords.any { it.lowercase().contains(q) } ||
                item.category.id.contains(q) ||
                item.category.displayNameKreyol.lowercase().contains(q)
        }
    }

    fun getEmojiById(id: String): EmojiItem? {
        val cleanId = id.removePrefix("[3d:").removeSuffix("]").trim()
        val normalizedNoStandard = cleanId.replace("_standard_", "_")
        val direct = _emojis.value.find {
            it.id.equals(cleanId, ignoreCase = true) ||
                it.id.equals(normalizedNoStandard, ignoreCase = true) ||
                it.filePath.equals(cleanId, ignoreCase = true) ||
                it.androidAssetUri.equals(cleanId, ignoreCase = true) ||
                it.filePath.endsWith("/$cleanId.png", ignoreCase = true)
        }
        if (direct != null) return direct

        // Check VirtualGiftRepository for 3D virtual gift IDs or legacy aliases
        VirtualGiftRepository.getInstance(appContext).getGiftById(cleanId)?.let {
            return it.toEmojiItem()
        }

        // Fallback prefix match by base slug (e.g., love_pink_crystal_heart_011 -> luxury_pink_crystal_heart_002)
        val slug = normalizedNoStandard
            .replace(Regex("^(emotions|love|gestures|luxury|gifts|animals|food|fashion|entertainment|miscellaneous)_"), "")
            .replace(Regex("_\\d+$"), "")
        if (slug.isNotBlank()) {
            return _emojis.value.find { it.id.contains(slug, ignoreCase = true) || it.filePath.contains(slug, ignoreCase = true) }
        }
        return null
    }

    companion object {
        @Volatile
        private var instance: EmojiRepository? = null

        fun getInstance(context: Context? = null): EmojiRepository {
            val repo = instance ?: synchronized(this) {
                instance ?: EmojiRepository(context).also { instance = it }
            }
            if (context != null) {
                repo.attachContextIfNeeded(context)
            }
            return repo
        }

        fun createFallbackSeedEmojis(): List<EmojiItem> {
            return listOf(
                EmojiItem("emotions_laughing_tears_001", "Laughing Tears", EmojiCategory.EMOTIONS, "emojis/emotions/laughing_tears_standard_001.png", listOf("laugh", "tears", "joy", "ri"), isAnimated = true),
                EmojiItem("emotions_heart_eyes_002", "Heart Eyes Smile", EmojiCategory.EMOTIONS, "emojis/emotions/heart_eyes_standard_002.png", listOf("love", "heart", "eyes", "renmen"), isAnimated = true),
                EmojiItem("emotions_kiss_face_003", "Blowing Heart Kiss", EmojiCategory.EMOTIONS, "emojis/emotions/kiss_face_standard_003.png", listOf("kiss", "love", "bo"), isAnimated = true),
                EmojiItem("emotions_cool_sunglasses_006", "Cool Shades Boss", EmojiCategory.EMOTIONS, "emojis/emotions/cool_sunglasses_standard_006.png", listOf("cool", "sunglasses", "boss")),
                EmojiItem("emotions_star_struck_016", "Star Struck Excited", EmojiCategory.EMOTIONS, "emojis/emotions/star_struck_standard_016.png", listOf("star", "wow", "etwal"), isAnimated = true),
                EmojiItem("love_ruby_red_heart_001", "Glossy Ruby Heart", EmojiCategory.LOVE, "emojis/love/ruby_red_heart_standard_001.png", listOf("heart", "red", "love", "kè"), isAnimated = true),
                EmojiItem("love_sparkling_love_004", "Sparkling Pink Heart", EmojiCategory.LOVE, "emojis/love/sparkling_love_standard_004.png", listOf("sparkle", "love", "heart"), isAnimated = true),
                EmojiItem("love_flaming_passion_heart_007", "Heart on Fire", EmojiCategory.LOVE, "emojis/love/flaming_passion_heart_standard_007.png", listOf("fire", "heart", "passion"), isAnimated = true),
                EmojiItem("love_velvet_red_rose_012", "Single Velvet Red Rose", EmojiCategory.LOVE, "emojis/love/velvet_red_rose_standard_012.png", listOf("rose", "flower", "love", "flè")),
                EmojiItem("love_glossy_kiss_lips_013", "Glossy Pink Kiss Lips", EmojiCategory.LOVE, "emojis/love/glossy_kiss_lips_standard_013.png", listOf("lips", "kiss", "bo")),
                EmojiItem("gestures_thumbs_up_gloss_001", "Golden Thumbs Up", EmojiCategory.GESTURES, "emojis/gestures/thumbs_up_gloss_standard_001.png", listOf("thumbs up", "like", "approve", "bon"), isAnimated = true),
                EmojiItem("gestures_peace_victory_004", "Victory Peace Fingers", EmojiCategory.GESTURES, "emojis/gestures/peace_victory_standard_004.png", listOf("peace", "victory", "lapè")),
                EmojiItem("gestures_clapping_applause_005", "Clapping Applause Hands", EmojiCategory.GESTURES, "emojis/gestures/clapping_applause_standard_005.png", listOf("clap", "applause", "bravo"), isAnimated = true),
                EmojiItem("luxury_blue_diamond_cut_001", "Faceted Blue Diamond", EmojiCategory.LUXURY, "emojis/luxury/blue_diamond_cut_standard_001.png", listOf("diamond", "gem", "luxury", "dyaman"), isAnimated = true),
                EmojiItem("luxury_pink_crystal_heart_002", "Faceted Pink Gem Heart", EmojiCategory.LUXURY, "emojis/luxury/pink_crystal_heart_standard_002.png", listOf("heart", "crystal", "pink", "diamond"), isAnimated = true),
                EmojiItem("luxury_royal_golden_crown_003", "Jeweled Royal Crown", EmojiCategory.LUXURY, "emojis/luxury/royal_golden_crown_standard_003.png", listOf("crown", "gold", "king", "kouwòn"), isAnimated = true),
                EmojiItem("gifts_birthday_candle_cake_001", "Celebration Birthday Cake", EmojiCategory.GIFTS, "emojis/gifts/birthday_candle_cake_standard_001.png", listOf("cake", "party", "birthday", "gato"), isAnimated = true),
                EmojiItem("gifts_pink_silk_gift_box_002", "Pink Gold Ribbon Gift", EmojiCategory.GIFTS, "emojis/gifts/pink_silk_gift_box_standard_002.png", listOf("gift", "present", "birthday", "kado"), isAnimated = true),
                EmojiItem("animals_teddy_bear_heart_001", "Cuddly Teddy Bear with Heart", EmojiCategory.ANIMALS, "emojis/animals/teddy_bear_heart_standard_001.png", listOf("bear", "teddy", "cute", "ours")),
                EmojiItem("animals_glossy_white_bunny_002", "Sweet White Bunny with Heart", EmojiCategory.ANIMALS, "emojis/animals/glossy_white_bunny_standard_002.png", listOf("bunny", "rabbit", "cute", "lapen")),
                EmojiItem("food_glossy_red_strawberry_001", "Fresh Glossy Strawberry", EmojiCategory.FOOD, "emojis/food/glossy_red_strawberry_standard_001.png", listOf("strawberry", "berry", "food", "frèz")),
                EmojiItem("food_warm_heart_latte_006", "Hot Coffee Cup with Heart", EmojiCategory.FOOD, "emojis/food/warm_heart_latte_standard_006.png", listOf("coffee", "latte", "kafe")),
                EmojiItem("fashion_pink_satin_bow_001", "Pink Glossy Satin Bow", EmojiCategory.FASHION, "emojis/fashion/pink_satin_bow_standard_001.png", listOf("bow", "ribbon", "pink")),
                EmojiItem("fashion_designer_quilted_handbag_003", "Pink Designer Chain Handbag", EmojiCategory.FASHION, "emojis/fashion/designer_quilted_handbag_standard_003.png", listOf("bag", "handbag", "luxury", "sak")),
                EmojiItem("entertainment_golden_super_star_001", "Shining Golden Star", EmojiCategory.ENTERTAINMENT, "emojis/entertainment/golden_super_star_standard_001.png", listOf("star", "gold", "etwal")),
                EmojiItem("entertainment_blazing_hype_fire_002", "Blazing Hype Flame", EmojiCategory.ENTERTAINMENT, "emojis/entertainment/blazing_hype_fire_standard_002.png", listOf("fire", "lit", "hype", "dife"), isAnimated = true),
                EmojiItem("miscellaneous_pink_crystal_butterfly_002", "Prismatic Pink Crystal Butterfly", EmojiCategory.MISCELLANEOUS, "emojis/miscellaneous/pink_crystal_butterfly_standard_002.png", listOf("butterfly", "crystal", "glass", "papilyon"), isAnimated = true)
            ) + VirtualGiftRepository.createMaster28GiftCatalog().map { it.toEmojiItem() }
        }
    }
}
