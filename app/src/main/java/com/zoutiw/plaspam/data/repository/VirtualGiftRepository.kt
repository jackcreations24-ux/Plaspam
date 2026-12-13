package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.model.VirtualGiftTransaction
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

class VirtualGiftRepository(
    context: Context? = null,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    private var appContext: Context? = context?.applicationContext ?: context
    private val ioScope = CoroutineScope(ioDispatcher + SupervisorJob())
    private val isManifestLoaded = AtomicBoolean(false)
    private val isLoadingManifest = AtomicBoolean(false)

    private val _coinOverrides = MutableStateFlow<Map<String, Int>>(emptyMap())
    val coinOverrides: StateFlow<Map<String, Int>> = _coinOverrides.asStateFlow()

    private val _gifts = MutableStateFlow<List<VirtualGiftItem>>(createMaster28GiftCatalog())
    val gifts: StateFlow<List<VirtualGiftItem>> = _gifts.asStateFlow()

    private val _recentGiftIds = MutableStateFlow<List<String>>(emptyList())
    val recentGiftIds: StateFlow<List<String>> = _recentGiftIds.asStateFlow()

    private val _transactions = MutableStateFlow<List<VirtualGiftTransaction>>(emptyList())
    val transactions: StateFlow<List<VirtualGiftTransaction>> = _transactions.asStateFlow()

    private val prefs: SharedPreferences?
        get() {
            val ctx = appContext ?: return null
            val target = ctx.getSharedPreferences("plaspam_virtual_gifts_prefs", Context.MODE_PRIVATE)
            com.zoutiw.plaspam.data.local.PlaspamLegacyPrefsMigrator.migrateIfNeeded(
                context = ctx,
                legacyPrefsName = "gwow_virtual_gifts_prefs",
                targetPrefs = target
            )
            return target
        }

    init {
        if (appContext == null) {
            loadManifestFromAssets()
        } else {
            ioScope.launch {
                loadSavedStateFromPrefs()
                loadManifestFromAssets()
            }
        }
    }

    fun attachContextIfNeeded(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext ?: context
            ioScope.launch {
                loadSavedStateFromPrefs()
                loadManifestFromAssets()
            }
        } else if (!isManifestLoaded.get()) {
            ioScope.launch {
                loadManifestFromAssets()
            }
        }
    }

    private fun loadSavedStateFromPrefs() {
        val p = prefs ?: return
        val recentsCsv = p.getString("recent_gift_ids_csv", "").orEmpty()
        if (recentsCsv.isNotBlank()) {
            _recentGiftIds.value = recentsCsv.split(",").filter { it.isNotBlank() }
        }
        val overridesJson = p.getString("gift_coin_overrides_json", "").orEmpty()
        if (overridesJson.isNotBlank()) {
            try {
                val obj = JSONObject(overridesJson)
                val map = mutableMapOf<String, Int>()
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = obj.optInt(k, -1)
                    if (v > 0) map[k] = v
                }
                _coinOverrides.value = map
                applyCoinOverridesToCatalog(map)
            } catch (_: Exception) {
            }
        }
    }

    fun loadManifestFromAssets(forceReload: Boolean = false) {
        if (!forceReload && (isManifestLoaded.get() || !isLoadingManifest.compareAndSet(false, true))) {
            return
        }
        val ctx = appContext
        try {
            val jsonText = if (ctx != null) {
                InputStreamReader(ctx.assets.open("gifts/gifts_manifest.json")).use { it.readText() }
            } else {
                val localFile = sequenceOf(
                    java.io.File("app/src/main/assets/gifts/gifts_manifest.json"),
                    java.io.File("src/main/assets/gifts/gifts_manifest.json")
                ).firstOrNull { it.exists() }
                localFile?.readText() ?: return
            }
            val root = JSONObject(jsonText)
            val arr = root.optJSONArray("gifts") ?: return
            if (arr.length() > 0) {
                val overrides = _coinOverrides.value
                val parsed = ArrayList<VirtualGiftItem>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.getString("id")
                    val slug = obj.optString("slug", id.removePrefix("gift_"))
                    val name = obj.getString("name")
                    val subtitle = obj.optString("subtitle", name)
                    val category = VirtualGiftCategory.fromId(obj.getString("category"))
                    val filePath = obj.getString("filePath")
                    val defaultCoins = obj.getInt("coinValue")
                    val coinValue = overrides[id] ?: defaultCoins
                    val primaryHex = obj.optString("primaryColorHex", "0xFFF59E0B")
                        .removePrefix("0x").removePrefix("0X").toLongOrNull(16) ?: 0xFFF59E0BL
                    val secondaryHex = obj.optString("secondaryColorHex", "0xFF7C4DFF")
                        .removePrefix("0x").removePrefix("0X").toLongOrNull(16) ?: 0xFF7C4DFFL
                    val isVip = obj.optBoolean("isVip", false)
                    val isShowcase = obj.optBoolean("isFullScreenShowcase", false)
                    val kwArr = obj.optJSONArray("keywords")
                    val keywords = mutableListOf<String>()
                    if (kwArr != null) {
                        for (k in 0 until kwArr.length()) {
                            keywords.add(kwArr.getString(k))
                        }
                    }
                    parsed.add(
                        VirtualGiftItem(
                            id = id,
                            slug = slug,
                            name = name,
                            subtitle = subtitle,
                            category = category,
                            filePath = filePath,
                            coinValue = coinValue,
                            primaryColorHex = primaryHex,
                            secondaryColorHex = secondaryHex,
                            isVip = isVip,
                            isFullScreenShowcase = isShowcase,
                            keywords = keywords
                        )
                    )
                }
                _gifts.value = parsed
                isManifestLoaded.set(true)
            }
        } catch (_: Exception) {
            if (_gifts.value.isEmpty()) {
                _gifts.value = createMaster28GiftCatalog()
            }
        } finally {
            isLoadingManifest.set(false)
        }
    }

    private fun applyCoinOverridesToCatalog(overrides: Map<String, Int>) {
        if (overrides.isEmpty()) return
        _gifts.value = _gifts.value.map { item ->
            val customCoins = overrides[item.id]
            if (customCoins != null && customCoins > 0) item.copy(coinValue = customCoins) else item
        }
    }

    fun configureGiftCoinValue(giftId: String, newCoinValue: Int): Boolean {
        val validCoins = newCoinValue.coerceAtLeast(1)
        val existing = getGiftById(giftId) ?: return false
        val updatedOverrides = _coinOverrides.value.toMutableMap()
        updatedOverrides[existing.id] = validCoins
        _coinOverrides.value = updatedOverrides
        _gifts.value = _gifts.value.map {
            if (it.id == existing.id) it.copy(coinValue = validCoins) else it
        }
        try {
            val json = JSONObject()
            updatedOverrides.forEach { (k, v) -> json.put(k, v) }
            prefs?.edit()?.putString("gift_coin_overrides_json", json.toString())?.apply()
        } catch (_: Exception) {
        }
        return true
    }

    fun resetAllCoinValuesToDefault() {
        _coinOverrides.value = emptyMap()
        _gifts.value = createMaster28GiftCatalog()
        loadManifestFromAssets(forceReload = true)
        prefs?.edit()?.remove("gift_coin_overrides_json")?.apply()
    }

    fun getAllGifts(): List<VirtualGiftItem> = _gifts.value

    fun getByCategory(category: VirtualGiftCategory?): List<VirtualGiftItem> {
        val all = _gifts.value
        return if (category == null) all else all.filter { it.category == category }
    }

    fun getGiftsByCategory(category: VirtualGiftCategory?): List<VirtualGiftItem> = getByCategory(category)

    fun searchGifts(query: String, category: VirtualGiftCategory? = null): List<VirtualGiftItem> {
        val q = query.trim().lowercase()
        val base = getByCategory(category)
        if (q.isBlank()) return base
        return base.filter { gift ->
            gift.name.lowercase().contains(q) ||
                gift.subtitle.lowercase().contains(q) ||
                gift.category.displayTitle.lowercase().contains(q) ||
                gift.keywords.any { it.lowercase().contains(q) }
        }
    }

    fun getGiftById(giftIdOrAlias: String): VirtualGiftItem? {
        val clean = giftIdOrAlias.trim().removePrefix("[gift:").removeSuffix("]").removePrefix("[3d:")
        val all = _gifts.value
        all.find {
            it.id.equals(clean, ignoreCase = true) ||
                it.slug.equals(clean, ignoreCase = true) ||
                it.filePath.equals(clean, ignoreCase = true) ||
                it.filePath.endsWith("/$clean.png", ignoreCase = true) ||
                (it.slug.length >= 5 && clean.contains(it.slug, ignoreCase = true))
        }?.let { return it }

        val mappedId = LEGACY_GIFT_ALIAS_MAP[clean.lowercase()]
        if (mappedId != null) {
            return all.find { it.id == mappedId }
        }
        return null
    }

    fun resolveAssetPath(giftIdOrAlias: String?): String? {
        if (giftIdOrAlias.isNullOrBlank()) return null
        val clean = giftIdOrAlias.trim()
        if (clean.startsWith("gifts/") && clean.endsWith(".png")) return clean
        return getGiftById(clean)?.filePath
    }

    fun recordGiftSent(
        gift: VirtualGiftItem,
        quantity: Int = 1,
        recipientId: String = "",
        recipientName: String = "",
        surface: VirtualGiftSurface = VirtualGiftSurface.PRIVATE_CHAT,
        message: String = ""
    ): VirtualGiftTransaction {
        val safeQty = quantity.coerceAtLeast(1)
        val recent = _recentGiftIds.value.toMutableList()
        recent.remove(gift.id)
        recent.add(0, gift.id)
        val trimmed = recent.take(16)
        _recentGiftIds.value = trimmed
        prefs?.edit()?.putString("recent_gift_ids_csv", trimmed.joinToString(","))?.apply()

        val tx = VirtualGiftTransaction(
            id = "vg_tx_${System.currentTimeMillis()}_${gift.id}",
            gift = gift,
            quantity = safeQty,
            unitCoinValue = gift.coinValue,
            totalCoins = gift.coinValue * safeQty,
            recipientId = recipientId,
            recipientName = recipientName,
            surface = surface,
            message = message
        )
        _transactions.value = listOf(tx) + _transactions.value.take(99)
        return tx
    }

    fun getLiveGiftCatalogItems(): List<LiveGiftItem> {
        return _gifts.value.map { it.toLiveGiftItem() }
    }

    companion object {
        @Volatile
        private var instance: VirtualGiftRepository? = null

        fun getInstance(context: Context? = null): VirtualGiftRepository {
            val repo = instance ?: synchronized(this) {
                instance ?: VirtualGiftRepository(context).also { instance = it }
            }
            if (context != null) {
                repo.attachContextIfNeeded(context)
            }
            return repo
        }

        private val LEGACY_GIFT_ALIAS_MAP = mapOf(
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

        fun createMaster28GiftCatalog(): List<VirtualGiftItem> {
            return listOf(
                VirtualGiftItem(
                    id = "gift_ruby_money_bag",
                    slug = "ruby_money_bag",
                    name = "Sak Lajan Rwayal",
                    subtitle = "Ruby Fortune Money Bag",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/ruby_money_bag.png",
                    coinValue = 100,
                    primaryColorHex = 0xFFE11D48,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("money", "bag", "lajan", "sak", "riches", "dollar")
                ),
                VirtualGiftItem(
                    id = "gift_gold_coin_stacks",
                    slug = "gold_coin_stacks",
                    name = "Pil Pyès Lò",
                    subtitle = "Golden Dollar Coin Stacks",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/gold_coin_stacks.png",
                    coinValue = 50,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFFBBF24,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("coins", "gold", "pyès", "lò", "lajan", "riches")
                ),
                VirtualGiftItem(
                    id = "gift_gold_bullion_bars",
                    slug = "gold_bullion_bars",
                    name = "Lengò Lò 24K",
                    subtitle = "24K Pure Gold Bullion",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/gold_bullion_bars.png",
                    coinValue = 500,
                    primaryColorHex = 0xFFD97706,
                    secondaryColorHex = 0xFFFDE047,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("gold", "bars", "bullion", "lengò", "lò", "riches")
                ),
                VirtualGiftItem(
                    id = "gift_sapphire_blue_diamond",
                    slug = "sapphire_blue_diamond",
                    name = "Dyaman Ble Rwayal",
                    subtitle = "Imperial Cut Blue Diamond",
                    category = VirtualGiftCategory.DIAMONDS_BIJOU,
                    filePath = "gifts/diamonds_bijou/sapphire_blue_diamond.png",
                    coinValue = 450,
                    primaryColorHex = 0xFF00E5FF,
                    secondaryColorHex = 0xFF2563EB,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("diamond", "blue", "dyaman", "ble", "bijou", "gem")
                ),
                VirtualGiftItem(
                    id = "gift_pink_rose_diamond",
                    slug = "pink_rose_diamond",
                    name = "Dyaman Wòz Enperyal",
                    subtitle = "Radiant Pink Rose Diamond",
                    category = VirtualGiftCategory.DIAMONDS_BIJOU,
                    filePath = "gifts/diamonds_bijou/pink_rose_diamond.png",
                    coinValue = 550,
                    primaryColorHex = 0xFFEC4899,
                    secondaryColorHex = 0xFFF43F5E,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("diamond", "pink", "dyaman", "wòz", "bijou", "crystal")
                ),
                VirtualGiftItem(
                    id = "gift_imperial_royal_crown",
                    slug = "imperial_royal_crown",
                    name = "Kouwòn Enperyal VIP",
                    subtitle = "Sovereign Jeweled Crown",
                    category = VirtualGiftCategory.VIP_PREMIUM,
                    filePath = "gifts/vip_premium/imperial_royal_crown.png",
                    coinValue = 2500,
                    primaryColorHex = 0xFFFFD700,
                    secondaryColorHex = 0xFF9333EA,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("crown", "vip", "king", "queen", "kouwòn", "rwayal")
                ),
                VirtualGiftItem(
                    id = "gift_golden_treasure_chest",
                    slug = "golden_treasure_chest",
                    name = "Kòf Trezò Lò",
                    subtitle = "Overflowing Royal Treasure Chest",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/golden_treasure_chest.png",
                    coinValue = 1000,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFB45309,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("treasure", "chest", "kòf", "trezò", "kado", "surprise")
                ),
                VirtualGiftItem(
                    id = "gift_cash_bundle_stack",
                    slug = "cash_bundle_stack",
                    name = "Lyas Dola Vèt",
                    subtitle = "Crisp Dollar Bill Stack",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/cash_bundle_stack.png",
                    coinValue = 150,
                    primaryColorHex = 0xFF16A34A,
                    secondaryColorHex = 0xFFFACC15,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("cash", "bills", "dollar", "lyas", "dola", "lajan")
                ),
                VirtualGiftItem(
                    id = "gift_double_gold_coins",
                    slug = "double_gold_coins",
                    name = "Trezò Pyès Lò",
                    subtitle = "Twin Golden Coin Towers",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/double_gold_coins.png",
                    coinValue = 80,
                    primaryColorHex = 0xFFEAB308,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("coins", "gold", "tower", "pyès", "lò", "trezò")
                ),
                VirtualGiftItem(
                    id = "gift_amethyst_money_bag",
                    slug = "amethyst_money_bag",
                    name = "Sak Fòtin Mòv VIP",
                    subtitle = "Amethyst VIP Fortune Sack",
                    category = VirtualGiftCategory.VIP_PREMIUM,
                    filePath = "gifts/vip_premium/amethyst_money_bag.png",
                    coinValue = 750,
                    primaryColorHex = 0xFF9333EA,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("vip", "purple", "bag", "sak", "fòtin", "mòv")
                ),
                VirtualGiftItem(
                    id = "gift_luxury_cash_wallet",
                    slug = "luxury_cash_wallet",
                    name = "Bous Liks Dola",
                    subtitle = "Executive Leather Cash Wallet",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/luxury_cash_wallet.png",
                    coinValue = 120,
                    primaryColorHex = 0xFFDC2626,
                    secondaryColorHex = 0xFF16A34A,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("wallet", "cash", "bous", "dola", "lajan")
                ),
                VirtualGiftItem(
                    id = "gift_vip_platinum_card",
                    slug = "vip_platinum_card",
                    name = "Kat Kredi Platinum VIP",
                    subtitle = "Unlimited VIP Sapphire Card",
                    category = VirtualGiftCategory.VIP_PREMIUM,
                    filePath = "gifts/vip_premium/vip_platinum_card.png",
                    coinValue = 1800,
                    primaryColorHex = 0xFF2563EB,
                    secondaryColorHex = 0xFFFACC15,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("card", "credit", "vip", "kat", "platinum", "bank")
                ),
                VirtualGiftItem(
                    id = "gift_golden_piggy_bank",
                    slug = "golden_piggy_bank",
                    name = "Tireli Fòtin Lò",
                    subtitle = "Lucky Golden Coin Piggy Bank",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/golden_piggy_bank.png",
                    coinValue = 60,
                    primaryColorHex = 0xFFF43F5E,
                    secondaryColorHex = 0xFFFBBF24,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("piggy", "bank", "savings", "tireli", "ekonomi", "lò")
                ),
                VirtualGiftItem(
                    id = "gift_titanium_vault_safe",
                    slug = "titanium_vault_safe",
                    name = "Kòfrefò Sekirite",
                    subtitle = "Titanium Gold-Wheel Vault",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/titanium_vault_safe.png",
                    coinValue = 600,
                    primaryColorHex = 0xFF6366F1,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("safe", "vault", "kòfrefò", "sekirite", "bank", "lò")
                ),
                VirtualGiftItem(
                    id = "gift_central_wealth_bank",
                    slug = "central_wealth_bank",
                    name = "Bank Santral Richès",
                    subtitle = "Grand Imperial Wealth Bank",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/central_wealth_bank.png",
                    coinValue = 1200,
                    primaryColorHex = 0xFF6366F1,
                    secondaryColorHex = 0xFFFACC15,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("bank", "empire", "wealth", "riches", "santral", "finans")
                ),
                VirtualGiftItem(
                    id = "gift_golden_growth_chart",
                    slug = "golden_growth_chart",
                    name = "Grafik Siksè Lò",
                    subtitle = "Golden Breakout Growth Chart",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/golden_growth_chart.png",
                    coinValue = 300,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFFDE047,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("chart", "growth", "success", "grafik", "siksè", "monte")
                ),
                VirtualGiftItem(
                    id = "gift_prosperity_money_tree",
                    slug = "prosperity_money_tree",
                    name = "Pyebwa Pwosperite",
                    subtitle = "Blooming Golden Coin Tree",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/prosperity_money_tree.png",
                    coinValue = 400,
                    primaryColorHex = 0xFF16A34A,
                    secondaryColorHex = 0xFFFACC15,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("tree", "prosperity", "growth", "pyebwa", "pwosperite", "lò")
                ),
                VirtualGiftItem(
                    id = "gift_creator_tip_hand",
                    slug = "creator_tip_hand",
                    name = "Men Sipò Kreyatè",
                    subtitle = "Direct Creator Gold Coin Tip",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/creator_tip_hand.png",
                    coinValue = 99,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFFB923C,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("support", "creator", "tip", "hand", "sipò", "kreyatè", "men")
                ),
                VirtualGiftItem(
                    id = "gift_winged_flying_cash",
                    slug = "winged_flying_cash",
                    name = "Lajan ak Zèl",
                    subtitle = "Winged Turbo Cash Boost",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/winged_flying_cash.png",
                    coinValue = 250,
                    primaryColorHex = 0xFF22C55E,
                    secondaryColorHex = 0xFFFACC15,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("flying", "cash", "wings", "boost", "lajan", "zèl", "kado")
                ),
                VirtualGiftItem(
                    id = "gift_blue_diamond_ring",
                    slug = "blue_diamond_ring",
                    name = "Bag Dyaman Solitè",
                    subtitle = "24K Gold Sapphire Diamond Ring",
                    category = VirtualGiftCategory.DIAMONDS_BIJOU,
                    filePath = "gifts/diamonds_bijou/blue_diamond_ring.png",
                    coinValue = 880,
                    primaryColorHex = 0xFF00E5FF,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("ring", "diamond", "jewelry", "bag", "dyaman", "bijou")
                ),
                VirtualGiftItem(
                    id = "gift_golden_champion_trophy",
                    slug = "golden_champion_trophy",
                    name = "Tròfe Chanpyon Lò",
                    subtitle = "Supreme Champion Gold Cup",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/golden_champion_trophy.png",
                    coinValue = 1600,
                    primaryColorHex = 0xFFFFD700,
                    secondaryColorHex = 0xFFD97706,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("trophy", "champion", "winner", "tròfe", "chanpyon", "prim")
                ),
                VirtualGiftItem(
                    id = "gift_luxury_pool_villa",
                    slug = "luxury_pool_villa",
                    name = "Vila Liks ak Pisin",
                    subtitle = "Tropical Oceanfront Pool Estate",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/luxury_pool_villa.png",
                    coinValue = 5000,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFF06B6D4,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("villa", "mansion", "house", "pool", "vila", "kay", "liks")
                ),
                VirtualGiftItem(
                    id = "gift_golden_supercar",
                    slug = "golden_supercar",
                    name = "Supermachin Lò",
                    subtitle = "Golden V12 Exotic Hypercar",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/golden_supercar.png",
                    coinValue = 2200,
                    primaryColorHex = 0xFFFACC15,
                    secondaryColorHex = 0xFFEA580C,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("car", "supercar", "sports car", "machin", "liks", "lò")
                ),
                VirtualGiftItem(
                    id = "gift_mega_luxury_yacht",
                    slug = "mega_luxury_yacht",
                    name = "Yatch Liks Rwayal",
                    subtitle = "Sovereign Ocean Mega Yacht",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/mega_luxury_yacht.png",
                    coinValue = 2800,
                    primaryColorHex = 0xFF0EA5E9,
                    secondaryColorHex = 0xFF38BDF8,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("yacht", "boat", "cruise", "yatch", "bato", "liks")
                ),
                VirtualGiftItem(
                    id = "gift_vip_private_jet",
                    slug = "vip_private_jet",
                    name = "Jet Prive VIP",
                    subtitle = "Supersonic VIP Executive Jet",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/vip_private_jet.png",
                    coinValue = 3500,
                    primaryColorHex = 0xFF8B5CF6,
                    secondaryColorHex = 0xFF38BDF8,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("jet", "plane", "airplane", "avyon", "prive", "liks", "vip")
                ),
                VirtualGiftItem(
                    id = "gift_luxury_shopping_bags",
                    slug = "luxury_shopping_bags",
                    name = "Sak Shopping Liks",
                    subtitle = "Designer VIP Couture Bags",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/luxury_shopping_bags.png",
                    coinValue = 350,
                    primaryColorHex = 0xFF9333EA,
                    secondaryColorHex = 0xFFEC4899,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("shopping", "bags", "fashion", "sak", "mòd", "liks")
                ),
                VirtualGiftItem(
                    id = "gift_royal_surprise_box",
                    slug = "royal_surprise_box",
                    name = "Bwat Kado Sipriz",
                    subtitle = "Golden Ribbon Surprise Box",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/royal_surprise_box.png",
                    coinValue = 200,
                    primaryColorHex = 0xFFEF4444,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("gift", "box", "surprise", "present", "kado", "bwat", "sipriz")
                ),
                VirtualGiftItem(
                    id = "gift_diamond_treasure_sack",
                    slug = "diamond_treasure_sack",
                    name = "Sak Dyaman Rwayal",
                    subtitle = "Golden Sack Overflowing with Diamonds",
                    category = VirtualGiftCategory.DIAMONDS_BIJOU,
                    filePath = "gifts/diamonds_bijou/diamond_treasure_sack.png",
                    coinValue = 1500,
                    primaryColorHex = 0xFF00E5FF,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("diamonds", "sack", "treasure", "dyaman", "sak", "bijou")
                ),
                VirtualGiftItem(
                    id = "gift_graduation_cap_royal",
                    slug = "graduation_cap_royal",
                    name = "Tokè Gradyasyon Rwayal",
                    subtitle = "Royal Violet & Gold Mortarboard",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/graduation_cap_royal.png",
                    coinValue = 450,
                    primaryColorHex = 0xFF7C3AED,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("graduation", "cap", "ediksyon", "lekòl", "diplòm", "siksè")
                ),
                VirtualGiftItem(
                    id = "gift_diploma_scroll_seal",
                    slug = "diploma_scroll_seal",
                    name = "Diplòm Sètifye Lò",
                    subtitle = "Sealed Honor Diploma Scroll",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/diploma_scroll_seal.png",
                    coinValue = 380,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFEF4444,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("diploma", "scroll", "certificate", "ediksyon", "diplòm", "siksè")
                ),
                VirtualGiftItem(
                    id = "gift_royal_book_stack",
                    slug = "royal_book_stack",
                    name = "Pil Liv Konesans",
                    subtitle = "Trilogy of Knowledge Books",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/royal_book_stack.png",
                    coinValue = 220,
                    primaryColorHex = 0xFF2563EB,
                    secondaryColorHex = 0xFFEF4444,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("books", "library", "study", "liv", "ediksyon", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_glowing_book_of_knowledge",
                    slug = "glowing_book_of_knowledge",
                    name = "Liv Limyè Sajès",
                    subtitle = "Radiant Open Book of Wisdom",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/glowing_book_of_knowledge.png",
                    coinValue = 650,
                    primaryColorHex = 0xFFFACC15,
                    secondaryColorHex = 0xFF7C3AED,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("book", "wisdom", "light", "liv", "konesans", "sajès", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_elearning_graduation_laptop",
                    slug = "elearning_graduation_laptop",
                    name = "Laptop Akademi VIP",
                    subtitle = "Masterclass E-Learning Laptop",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/elearning_graduation_laptop.png",
                    coinValue = 950,
                    primaryColorHex = 0xFF6366F1,
                    secondaryColorHex = 0xFF8B5CF6,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("laptop", "computer", "course", "ediksyon", "teknoloji", "liks")
                ),
                VirtualGiftItem(
                    id = "gift_golden_world_globe",
                    slug = "golden_world_globe",
                    name = "Glòb Mondyal Lò",
                    subtitle = "Golden Sovereign World Globe",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/golden_world_globe.png",
                    coinValue = 520,
                    primaryColorHex = 0xFF0EA5E9,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("globe", "world", "earth", "monn", "ediksyon", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_creative_art_pencil_cup",
                    slug = "creative_art_pencil_cup",
                    name = "Bwat Kreyon Kreyatif",
                    subtitle = "Creator Art Pencils & Brush Cup",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/creative_art_pencil_cup.png",
                    coinValue = 120,
                    primaryColorHex = 0xFF9333EA,
                    secondaryColorHex = 0xFFFACC15,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("pencils", "art", "ruler", "brush", "kreyon", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_science_lab_microscope",
                    slug = "science_lab_microscope",
                    name = "Mikwoskòp Laboratwa",
                    subtitle = "Precision 3D Research Microscope",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/science_lab_microscope.png",
                    coinValue = 420,
                    primaryColorHex = 0xFF8B5CF6,
                    secondaryColorHex = 0xFF6366F1,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("microscope", "science", "lab", "syans", "konesans", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_chemistry_lab_flasks",
                    slug = "chemistry_lab_flasks",
                    name = "Flakon Chimi Lumine",
                    subtitle = "Neon Blue & Pink Alchemy Flasks",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/chemistry_lab_flasks.png",
                    coinValue = 260,
                    primaryColorHex = 0xFF06B6D4,
                    secondaryColorHex = 0xFFEC4899,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("chemistry", "flasks", "science", "lab", "chimi", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_quantum_atom_model",
                    slug = "quantum_atom_model",
                    name = "Atòm Enèji Kwantik",
                    subtitle = "Golden & Cyan Quantum Atom",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/quantum_atom_model.png",
                    coinValue = 480,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFF0EA5E9,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("atom", "physics", "quantum", "science", "syans", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_dna_double_helix",
                    slug = "dna_double_helix",
                    name = "ADN Jeni Kreyatè",
                    subtitle = "Glowing Violet & Cyan DNA Helix",
                    category = VirtualGiftCategory.VIP_PREMIUM,
                    filePath = "gifts/vip_premium/dna_double_helix.png",
                    coinValue = 580,
                    primaryColorHex = 0xFF9333EA,
                    secondaryColorHex = 0xFF00E5FF,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("dna", "genetics", "science", "geni", "syans", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_bright_idea_lightbulb",
                    slug = "bright_idea_lightbulb",
                    name = "Anpoul Gwo Ide Lò",
                    subtitle = "Brilliant Golden Idea Bulb",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/bright_idea_lightbulb.png",
                    coinValue = 320,
                    primaryColorHex = 0xFFFACC15,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("idea", "lightbulb", "innovation", "ide", "limyè", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_aplus_honor_chalkboard",
                    slug = "aplus_honor_chalkboard",
                    name = "Tablo A+ Ekselans",
                    subtitle = "Golden Frame A+ Honor Board",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/aplus_honor_chalkboard.png",
                    coinValue = 360,
                    primaryColorHex = 0xFF16A34A,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("aplus", "board", "grade", "school", "tablo", "ekselans", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_academy_schoolhouse",
                    slug = "academy_schoolhouse",
                    name = "Akademi Ekselans",
                    subtitle = "Grand Golden Bell Academy",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/academy_schoolhouse.png",
                    coinValue = 850,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFEF4444,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("school", "academy", "campus", "lekòl", "akademi", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_audiobook_headphones_stack",
                    slug = "audiobook_headphones_stack",
                    name = "Kask Odyo & Liv",
                    subtitle = "Golden Studio Headphones & Books",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/audiobook_headphones_stack.png",
                    coinValue = 390,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFF9333EA,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("headphones", "audiobook", "music", "kask", "liv", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_astronomy_star_telescope",
                    slug = "astronomy_star_telescope",
                    name = "Teleskòp Etwal Lò",
                    subtitle = "Golden Observatory Star Telescope",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/astronomy_star_telescope.png",
                    coinValue = 620,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFF6366F1,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("telescope", "stars", "astronomy", "teleskòp", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_golden_smart_calculator",
                    slug = "golden_smart_calculator",
                    name = "Kalkilatris Finans Lò",
                    subtitle = "24K Gold & Violet Smart Calculator",
                    category = VirtualGiftCategory.RICHES_LAJAN,
                    filePath = "gifts/riches_lajan/golden_smart_calculator.png",
                    coinValue = 180,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFF9333EA,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("calculator", "math", "finance", "kalkilatris", "lajan", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_geometry_compass_set",
                    slug = "geometry_compass_set",
                    name = "Konpa Achitèk Lò",
                    subtitle = "Golden Architect Compass & Set Square",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/geometry_compass_set.png",
                    coinValue = 240,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFD97706,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("compass", "geometry", "ruler", "konpa", "matematik", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_master_checklist_notepad",
                    slug = "master_checklist_notepad",
                    name = "Kayè Plan Siksè",
                    subtitle = "Verified Master Plan Notepad",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/master_checklist_notepad.png",
                    coinValue = 190,
                    primaryColorHex = 0xFF8B5CF6,
                    secondaryColorHex = 0xFF22C55E,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("notepad", "checklist", "plan", "kayè", "siksè", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_graduation_milestone_calendar",
                    slug = "graduation_milestone_calendar",
                    name = "Kalandriye Gradyasyon",
                    subtitle = "Academic Milestone Calendar",
                    category = VirtualGiftCategory.GIFTS_SURPRISES,
                    filePath = "gifts/gifts_surprises/graduation_milestone_calendar.png",
                    coinValue = 210,
                    primaryColorHex = 0xFF8B5CF6,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("calendar", "graduation", "date", "kalandriye", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_laurel_graduation_trophy",
                    slug = "laurel_graduation_trophy",
                    name = "Tròfe Loreya Akademik",
                    subtitle = "Golden Laurel Scholar Trophy Cup",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/laurel_graduation_trophy.png",
                    coinValue = 1400,
                    primaryColorHex = 0xFFFFD700,
                    secondaryColorHex = 0xFF7C3AED,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("trophy", "graduation", "laurel", "tròfe", "loreya", "siksè")
                ),
                VirtualGiftItem(
                    id = "gift_violet_genius_brain",
                    slug = "violet_genius_brain",
                    name = "Sèvo Jeni Mòv 3D",
                    subtitle = "Hyper-Intelligent Violet Brain",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/violet_genius_brain.png",
                    coinValue = 780,
                    primaryColorHex = 0xFF9333EA,
                    secondaryColorHex = 0xFFD946EF,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("brain", "genius", "mind", "sèvo", "jeni", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_graduating_scholars_duo",
                    slug = "graduating_scholars_duo",
                    name = "Elèv Loreya Plaspam",
                    subtitle = "Graduating Honors Scholars Duo",
                    category = VirtualGiftCategory.VIP_PREMIUM,
                    filePath = "gifts/vip_premium/graduating_scholars_duo.png",
                    coinValue = 1900,
                    primaryColorHex = 0xFF7C3AED,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("graduates", "students", "scholars", "elèv", "loreya", "ediksyon")
                ),
                VirtualGiftItem(
                    id = "gift_royal_diamond_cluster",
                    slug = "royal_diamond_cluster",
                    name = "Bouchon Dyaman Rwayal",
                    subtitle = "Multi-Carat Blue & Amethyst Diamonds",
                    category = VirtualGiftCategory.DIAMONDS_BIJOU,
                    filePath = "gifts/diamonds_bijou/royal_diamond_cluster.png",
                    coinValue = 1100,
                    primaryColorHex = 0xFF00E5FF,
                    secondaryColorHex = 0xFFA855F7,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("diamonds", "cluster", "gems", "dyaman", "bijou", "kristal")
                ),
                VirtualGiftItem(
                    id = "gift_modern_glass_pool_mansion",
                    slug = "modern_glass_pool_mansion",
                    name = "Vila Modèn ak Pisin",
                    subtitle = "Architectural Glass Pool Mansion",
                    category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                    filePath = "gifts/luxury_lifestyle/modern_glass_pool_mansion.png",
                    coinValue = 5500,
                    primaryColorHex = 0xFF06B6D4,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("mansion", "villa", "pool", "modern", "vila", "kay", "liks")
                ),
                VirtualGiftItem(
                    id = "gift_ediksyon_royal_crest_badge",
                    slug = "ediksyon_royal_crest_badge",
                    name = "Anblèm Rwayal Ediksyon",
                    subtitle = "Scholar Mortarboard 'Ediksyon' 3D Crest",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/ediksyon_royal_crest_badge.png",
                    coinValue = 1400,
                    primaryColorHex = 0xFF2563EB,
                    secondaryColorHex = 0xFFFFD700,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("ediksyon", "education", "crest", "badge", "anblèm", "lekòl")
                ),
                VirtualGiftItem(
                    id = "gift_konesans_royal_crest_badge",
                    slug = "konesans_royal_crest_badge",
                    name = "Anblèm Rwayal Konesans",
                    subtitle = "Glowing Brain 'Konesans' 3D Crest Badge",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/konesans_royal_crest_badge.png",
                    coinValue = 1450,
                    primaryColorHex = 0xFF9333EA,
                    secondaryColorHex = 0xFFFFD700,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("konesans", "knowledge", "brain", "crest", "anblèm", "sajès")
                ),
                VirtualGiftItem(
                    id = "gift_glowing_brain_pedestal",
                    slug = "glowing_brain_pedestal",
                    name = "Tròfe Sèvo Lumine",
                    subtitle = "Neon Violet Genius Brain on Gold Pedestal",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/glowing_brain_pedestal.png",
                    coinValue = 920,
                    primaryColorHex = 0xFFA855F7,
                    secondaryColorHex = 0xFFF59E0B,
                    isVip = false,
                    isFullScreenShowcase = true,
                    keywords = listOf("brain", "pedestal", "trophy", "konesans", "sèvo", "jeni")
                ),
                VirtualGiftItem(
                    id = "gift_magnifying_glass_research_books",
                    slug = "magnifying_glass_research_books",
                    name = "Loup Rechèch & Liv",
                    subtitle = "Golden Magnifying Glass & Research Books",
                    category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                    filePath = "gifts/achievements_rewards/magnifying_glass_research_books.png",
                    coinValue = 430,
                    primaryColorHex = 0xFFF59E0B,
                    secondaryColorHex = 0xFFEC4899,
                    isVip = false,
                    isFullScreenShowcase = false,
                    keywords = listOf("magnifying", "research", "books", "loup", "rechèch", "konesans")
                ),
                VirtualGiftItem(
                    id = "gift_cyber_neural_mind_head",
                    slug = "cyber_neural_mind_head",
                    name = "Espri Neyon Konesans",
                    subtitle = "Glowing Neural Network Mind Sculpture",
                    category = VirtualGiftCategory.VIP_PREMIUM,
                    filePath = "gifts/vip_premium/cyber_neural_mind_head.png",
                    coinValue = 1600,
                    primaryColorHex = 0xFF3B82F6,
                    secondaryColorHex = 0xFFEC4899,
                    isVip = true,
                    isFullScreenShowcase = true,
                    keywords = listOf("neural", "mind", "ai", "brain", "konesans", "jeni", "vip")
                )
            )
        }
    }
}