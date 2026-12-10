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
        get() = appContext?.getSharedPreferences("gwow_virtual_gifts_prefs", Context.MODE_PRIVATE)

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

    /**
     * Dynamically configures the coin value for any gift in the library.
     */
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

        // Resolve legacy alias IDs to authentic 3D isolated gift assets
        val mappedId = LEGACY_GIFT_ALIAS_MAP[clean.lowercase()]
        if (mappedId != null) {
            return all.find { it.id == mappedId }
        }
        return null
    }

    /**
     * Resolves the isolated RGBA PNG asset path (`gifts/<category>/<slug>.png`) for any gift ID.
     */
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

        /**
         * Complete seed catalog of all 28 isolated 3D Virtual Gifts across the 6 required categories.
         */
        fun createMaster28GiftCatalog(): List<VirtualGiftItem> = listOf(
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
                id = "gift_gwow_scholar_backpack",
                slug = "gwow_scholar_backpack",
                name = "Valiz Gwow Akademi",
                subtitle = "Violet & Gold Gwow Scholar Backpack",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/gwow_scholar_backpack.png",
                coinValue = 280,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("backpack", "bag", "school", "valiz", "gwow", "ediksyon")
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
                id = "gift_gwow_gold_g_coin",
                slug = "gwow_gold_g_coin",
                name = "Pyès Lò Gwow 'G'",
                subtitle = "Official Plaspam 24K Gold Coin",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_gold_g_coin.png",
                coinValue = 100,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("coin", "gwow", "gold", "pyès", "lò", "riches")
            ),
            VirtualGiftItem(
                id = "gift_gwow_crown_gold_medallion",
                slug = "gwow_crown_gold_medallion",
                name = "Medayon Kouwòn Plaspam",
                subtitle = "Crowned Plaspam Gold Medallion",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwow_crown_gold_medallion.png",
                coinValue = 350,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF9333EA,
                isVip = true,
                isFullScreenShowcase = false,
                keywords = listOf("medallion", "crown", "plaspam", "gold", "vip", "pyès")
            ),
            VirtualGiftItem(
                id = "gift_gwow_diamond_gold_coin",
                slug = "gwow_diamond_gold_coin",
                name = "Pyès Lò Dyaman",
                subtitle = "Diamond-Embossed Gold Coin",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_diamond_gold_coin.png",
                coinValue = 280,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFFFDE047,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("coin", "diamond", "gold", "dyaman", "pyès", "bijou")
            ),
            VirtualGiftItem(
                id = "gift_gwow_star_gold_coin",
                slug = "gwow_star_gold_coin",
                name = "Pyès Lò Etwal",
                subtitle = "Golden Star Crest Token",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_star_gold_coin.png",
                coinValue = 160,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFFD97706,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("coin", "star", "gold", "etwal", "pyès", "prim")
            ),
            VirtualGiftItem(
                id = "gift_gwow_silver_g_coin",
                slug = "gwow_silver_g_coin",
                name = "Pyès Ajan Gwow 'G'",
                subtitle = "Platinum Silver Gwow Token",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_silver_g_coin.png",
                coinValue = 75,
                primaryColorHex = 0xFF94A3B8,
                secondaryColorHex = 0xFF6366F1,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("silver", "coin", "gwow", "ajan", "pyès", "lajan")
            ),
            VirtualGiftItem(
                id = "gift_gwow_silver_laurel_medallion",
                slug = "gwow_silver_laurel_medallion",
                name = "Medayon Ajan Plaspam",
                subtitle = "Silver Laurel Plaspam Medallion",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_silver_laurel_medallion.png",
                coinValue = 220,
                primaryColorHex = 0xFFCBD5E1,
                secondaryColorHex = 0xFF4F46E5,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("silver", "medallion", "laurel", "plaspam", "meday")
            ),
            VirtualGiftItem(
                id = "gift_gwow_violet_crown_coin",
                slug = "gwow_violet_crown_coin",
                name = "Pyès Kouwòn Mòv VIP",
                subtitle = "Amethyst Crown Royal Token",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwow_violet_crown_coin.png",
                coinValue = 420,
                primaryColorHex = 0xFFA855F7,
                secondaryColorHex = 0xFFF59E0B,
                isVip = true,
                isFullScreenShowcase = false,
                keywords = listOf("violet", "crown", "coin", "vip", "kouwòn", "mòv")
            ),
            VirtualGiftItem(
                id = "gift_gwow_blue_lightning_coin",
                slug = "gwow_blue_lightning_coin",
                name = "Pyès Zèklè Ble",
                subtitle = "Electric Cyan Turbo Boost Coin",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/gwow_blue_lightning_coin.png",
                coinValue = 190,
                primaryColorHex = 0xFF0EA5E9,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("lightning", "boost", "blue", "coin", "zèklè", "vitès")
            ),
            VirtualGiftItem(
                id = "gift_gwow_gold_coin_stack",
                slug = "gwow_gold_coin_stack",
                name = "Pil Pyès Gwow Lò",
                subtitle = "Stacked Gold Gwow 'G' Coins",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_gold_coin_stack.png",
                coinValue = 240,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("stack", "coins", "gwow", "gold", "pil", "lò")
            ),
            VirtualGiftItem(
                id = "gift_gwow_triple_gold_stack",
                slug = "gwow_triple_gold_stack",
                name = " Trezò 3 Pil Gwow Lò",
                subtitle = "Triple Tower of Gold Gwow Coins",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_triple_gold_stack.png",
                coinValue = 320,
                primaryColorHex = 0xFFD97706,
                secondaryColorHex = 0xFF9333EA,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("triple", "stack", "coins", "gwow", "trezò", "lò")
            ),
            VirtualGiftItem(
                id = "gift_gwow_silver_coin_stack",
                slug = "gwow_silver_coin_stack",
                name = "Pil Pyès Gwow Ajan",
                subtitle = "Triple Tower of Silver Gwow Coins",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_silver_coin_stack.png",
                coinValue = 210,
                primaryColorHex = 0xFF94A3B8,
                secondaryColorHex = 0xFF3B82F6,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("silver", "stack", "coins", "gwow", "ajan")
            ),
            VirtualGiftItem(
                id = "gift_gwow_mixed_coin_stacks",
                slug = "gwow_mixed_coin_stacks",
                name = "Pil Lò & Ajan Gwow",
                subtitle = "Gold & Silver Gwow Reserve Stacks",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_mixed_coin_stacks.png",
                coinValue = 380,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF94A3B8,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("mixed", "gold", "silver", "coins", "gwow", "riches")
            ),
            VirtualGiftItem(
                id = "gift_gwow_violet_money_sack",
                slug = "gwow_violet_money_sack",
                name = "Sak Fòtin Gwow Mòv",
                subtitle = "Royal Violet Gwow 'G' Money Bag",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_violet_money_sack.png",
                coinValue = 520,
                primaryColorHex = 0xFF9333EA,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("sack", "bag", "violet", "gwow", "sak", "lajan")
            ),
            VirtualGiftItem(
                id = "gift_gwow_blue_money_sack",
                slug = "gwow_blue_money_sack",
                name = "Sak Fòtin Plaspam Ble",
                subtitle = "Sapphire Blue Plaspam Fortune Bag",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_blue_money_sack.png",
                coinValue = 540,
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("sack", "bag", "blue", "plaspam", "sak", "fòtin")
            ),
            VirtualGiftItem(
                id = "gift_gwow_golden_diamond_sack",
                slug = "gwow_golden_diamond_sack",
                name = "Sak Lò & Dyaman Gwow",
                subtitle = "Golden Gwow Sack Overflowing with Gems",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_golden_diamond_sack.png",
                coinValue = 1250,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF38BDF8,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("sack", "diamonds", "gold", "gwow", "dyaman", "bijou")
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
                id = "gift_gwow_coin_treasure_chest",
                slug = "gwow_coin_treasure_chest",
                name = "Kòf Pyès Lò Gwow",
                subtitle = "Violet & Gold Gwow Coin Chest",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_coin_treasure_chest.png",
                coinValue = 1350,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("chest", "treasure", "coins", "gwow", "kòf", "lò")
            ),
            VirtualGiftItem(
                id = "gift_gwow_diamond_treasure_chest",
                slug = "gwow_diamond_treasure_chest",
                name = "Kòf Dyaman Ble Gwow",
                subtitle = "Overflowing Sapphire Diamond Chest",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_diamond_treasure_chest.png",
                coinValue = 1650,
                primaryColorHex = 0xFF00E5FF,
                secondaryColorHex = 0xFF7C3AED,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("chest", "diamonds", "sapphire", "gwow", "kòf", "dyaman")
            ),
            VirtualGiftItem(
                id = "gift_plaspam_royal_treasure_chest",
                slug = "plaspam_royal_treasure_chest",
                name = "Kòf Enperyal Plaspam",
                subtitle = "Official Plaspam Grand Treasure Chest",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwowapp_royal_treasure_chest.png",
                coinValue = 2100,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF9333EA,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("chest", "plaspam", "royal", "vip", "kòf", "trezò")
            ),
            VirtualGiftItem(
                id = "gift_gwow_gold_coin_jar",
                slug = "gwow_gold_coin_jar",
                name = "Bokal Pyès Lò Gwow",
                subtitle = "Crystal Reserve Jar of Gold Coins",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_gold_coin_jar.png",
                coinValue = 460,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFFFDE047,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("jar", "coins", "gold", "savings", "bokal", "lò")
            ),
            VirtualGiftItem(
                id = "gift_gwow_blue_diamond_jar",
                slug = "gwow_blue_diamond_jar",
                name = "Bokal Dyaman Safi",
                subtitle = "Crystal Jar of Blue Diamonds",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_blue_diamond_jar.png",
                coinValue = 680,
                primaryColorHex = 0xFF00E5FF,
                secondaryColorHex = 0xFF3B82F6,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("jar", "diamonds", "blue", "bokal", "dyaman", "bijou")
            ),
            VirtualGiftItem(
                id = "gift_gwow_pink_gem_jar",
                slug = "gwow_pink_gem_jar",
                name = "Bokal Rubi Kouwòn",
                subtitle = "Crystal Jar of Pink Crown Gems",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_pink_gem_jar.png",
                coinValue = 720,
                primaryColorHex = 0xFFEC4899,
                secondaryColorHex = 0xFFA855F7,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("jar", "pink", "gems", "crown", "bokal", "bijou")
            ),
            VirtualGiftItem(
                id = "gift_gwow_violet_leather_wallet",
                slug = "gwow_violet_leather_wallet",
                name = "Bous Mòv Gwow VIP",
                subtitle = "Stitched Violet Leather Gwow Wallet",
                category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                filePath = "gifts/luxury_lifestyle/gwow_violet_leather_wallet.png",
                coinValue = 340,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("wallet", "leather", "violet", "gwow", "bous", "liks")
            ),
            VirtualGiftItem(
                id = "gift_gwow_pink_heart_wallet",
                slug = "gwow_pink_heart_wallet",
                name = "Bous Wòz Kè Liks",
                subtitle = "Rose Couture Heart Leather Wallet",
                category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                filePath = "gifts/luxury_lifestyle/gwow_pink_heart_wallet.png",
                coinValue = 360,
                primaryColorHex = 0xFFEC4899,
                secondaryColorHex = 0xFFF43F5E,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("wallet", "pink", "heart", "fashion", "bous", "kè", "liks")
            ),
            VirtualGiftItem(
                id = "gift_plaspam_violet_vip_card",
                slug = "plaspam_violet_vip_card",
                name = "Kat VIP Plaspam Mòv",
                subtitle = "Contactless Plaspam Royal Gold Card",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwowapp_violet_vip_card.png",
                coinValue = 1450,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFF59E0B,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("card", "vip", "plaspam", "credit", "kat", "premium")
            ),
            VirtualGiftItem(
                id = "gift_gwow_violet_gold_gift_box",
                slug = "gwow_violet_gold_gift_box",
                name = "Bwat Kado Gwow Mòv",
                subtitle = "Violet Box with Golden Bow & Coin",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/gwow_violet_gold_gift_box.png",
                coinValue = 290,
                primaryColorHex = 0xFF9333EA,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("gift", "box", "violet", "gwow", "kado", "bwat", "sipriz")
            ),
            VirtualGiftItem(
                id = "gift_gwow_blue_silver_gift_box",
                slug = "gwow_blue_silver_gift_box",
                name = "Bwat Kado Gwow Safi",
                subtitle = "Sapphire Blue Box with Silver Ribbon",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/gwow_blue_silver_gift_box.png",
                coinValue = 310,
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFE2E8F0,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("gift", "box", "blue", "gwow", "kado", "sipriz")
            ),
            VirtualGiftItem(
                id = "gift_gwow_pink_heart_gift_box",
                slug = "gwow_pink_heart_gift_box",
                name = "Bwat Kado Wòz Kè",
                subtitle = "Pink Romance Gift Box with Heart Bow",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/gwow_pink_heart_gift_box.png",
                coinValue = 330,
                primaryColorHex = 0xFFEC4899,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("gift", "box", "pink", "heart", "kado", "wòz", "kè")
            ),
            VirtualGiftItem(
                id = "gift_gwow_reward_calendar",
                slug = "gwow_reward_calendar",
                name = "Kalandriye Rekonpans",
                subtitle = "Daily Gwow Coin Bonus Calendar",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/gwow_reward_calendar.png",
                coinValue = 175,
                primaryColorHex = 0xFF9333EA,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("calendar", "daily", "bonus", "reward", "kalandriye", "kado")
            ),
            VirtualGiftItem(
                id = "gift_gwow_violet_growth_chart",
                slug = "gwow_violet_growth_chart",
                name = "Grafik Kwasans Gwow",
                subtitle = "Violet & Gold Ascending Coin Chart",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_violet_growth_chart.png",
                coinValue = 410,
                primaryColorHex = 0xFFA855F7,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("chart", "growth", "coins", "gwow", "grafik", "siksè")
            ),
            VirtualGiftItem(
                id = "gift_gwow_coin_cycle_boost",
                slug = "gwow_coin_cycle_boost",
                name = "Sikilasyon Fòtin Gwow",
                subtitle = "Infinite Gwow Coin Multiplier Loop",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_coin_cycle_boost.png",
                coinValue = 370,
                primaryColorHex = 0xFF8B5CF6,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("cycle", "exchange", "boost", "coin", "lajan", "gwow")
            ),
            VirtualGiftItem(
                id = "gift_gwow_gold_rosette_medal",
                slug = "gwow_gold_rosette_medal",
                name = "Meday Rozèt Lò Gwow",
                subtitle = "Golden Ribbon Seal of Excellence",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_gold_rosette_medal.png",
                coinValue = 490,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("medal", "rosette", "ribbon", "gold", "meday", "prim")
            ),
            VirtualGiftItem(
                id = "gift_gwow_crowned_laurel_emblem",
                slug = "gwow_crowned_laurel_emblem",
                name = "Anblèm Loreya Kouwòn",
                subtitle = "Crowned Golden Laurel Gwow Crest",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwow_crowned_laurel_emblem.png",
                coinValue = 1550,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF7C3AED,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("laurel", "crown", "crest", "vip", "kouwòn", "loreya")
            ),
            VirtualGiftItem(
                id = "gift_gwow_violet_gold_shield",
                slug = "gwow_violet_gold_shield",
                name = "Boukliye Rwayal Gwow",
                subtitle = "Golden-Framed Violet Gwow Shield",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwow_violet_gold_shield.png",
                coinValue = 820,
                primaryColorHex = 0xFF9333EA,
                secondaryColorHex = 0xFFF59E0B,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("shield", "crest", "protection", "vip", "boukliye", "gwow")
            ),
            VirtualGiftItem(
                id = "gift_gwow_diamond_royal_shield",
                slug = "gwow_diamond_royal_shield",
                name = "Boukliye Dyaman Safi",
                subtitle = "Imperial Gold & Blue Diamond Shield",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_diamond_royal_shield.png",
                coinValue = 1150,
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFFFD700,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("shield", "diamond", "blue", "boukliye", "dyaman", "bijou")
            ),
            VirtualGiftItem(
                id = "gift_gwow_pink_crystal_heart",
                slug = "gwow_pink_crystal_heart",
                name = "Kè Kristal Wòz Gwow",
                subtitle = "Faceted Ruby Pink Crystal Heart",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_pink_crystal_heart.png",
                coinValue = 640,
                primaryColorHex = 0xFFEC4899,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("heart", "crystal", "pink", "gem", "kè", "kristal", "bijou")
            ),
            VirtualGiftItem(
                id = "gift_gwow_golden_star_emblem",
                slug = "gwow_golden_star_emblem",
                name = "Etwal Lò Chanpyon",
                subtitle = "Five-Point 24K Gold Gwow Star",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_golden_star_emblem.png",
                coinValue = 530,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF9333EA,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("star", "gold", "champion", "etwal", "lò", "chanpyon")
            ),
            VirtualGiftItem(
                id = "gift_gwow_vip_laurel_medallion",
                slug = "gwow_vip_laurel_medallion",
                name = "Medayon Souvren VIP",
                subtitle = "Crowned VIP Golden Laurel Badge",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwow_vip_laurel_medallion.png",
                coinValue = 2400,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF7C3AED,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("vip", "crown", "laurel", "badge", "medayon", "premium")
            ),
            VirtualGiftItem(
                id = "gift_gwow_verified_royal_badge",
                slug = "gwow_verified_royal_badge",
                name = "Badj Sètifye Gwow Lò",
                subtitle = "Official Verified Violet & Gold Seal",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_verified_royal_badge.png",
                coinValue = 600,
                primaryColorHex = 0xFF8B5CF6,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("verified", "check", "badge", "seal", "sètifye", "badj")
            ),
            VirtualGiftItem(
                id = "gift_gwow_levelup_arrow_badge",
                slug = "gwow_levelup_arrow_badge",
                name = "Flèch Nivo Siperyè",
                subtitle = "Golden Level-Up Ascendant Emblem",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_levelup_arrow_badge.png",
                coinValue = 440,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("levelup", "arrow", "upgrade", "boost", "nivo", "siksè")
            ),
            VirtualGiftItem(
                id = "gift_grand_laurel_gold_g_coin",
                slug = "grand_laurel_gold_g_coin",
                name = "Gran Pyès Loreya Lò",
                subtitle = "Imperial Laurel Wreath Gold Gwow Coin",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/grand_laurel_gold_g_coin.png",
                coinValue = 400,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("gold", "coin", "laurel", "gwow", "pyès", "lò")
            ),
            VirtualGiftItem(
                id = "gift_plaspam_crowned_reserve_coin",
                slug = "plaspam_crowned_reserve_coin",
                name = "Pyès Rezèv Kouwòn Lò",
                subtitle = "Plaspam Sovereign Reserve Gold Coin",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwowapp_crowned_reserve_coin.png",
                coinValue = 650,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFFD97706,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("reserve", "crown", "coin", "plaspam", "vip", "lò")
            ),
            VirtualGiftItem(
                id = "gift_plaspam_neon_violet_coin",
                slug = "plaspam_neon_violet_coin",
                name = "Pyès Neyon Mòv Plaspam",
                subtitle = "Glowing Amethyst Plaspam Master Coin",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwowapp_neon_violet_coin.png",
                coinValue = 580,
                primaryColorHex = 0xFF9333EA,
                secondaryColorHex = 0xFFD946EF,
                isVip = true,
                isFullScreenShowcase = false,
                keywords = listOf("neon", "violet", "coin", "plaspam", "vip", "mòv")
            ),
            VirtualGiftItem(
                id = "gift_gwow_crystal_blue_coin",
                slug = "gwow_crystal_blue_coin",
                name = "Pyès Kristal Safi Gwow",
                subtitle = "Faceted Sapphire Crystal Gwow Coin",
                category = VirtualGiftCategory.DIAMONDS_BIJOU,
                filePath = "gifts/diamonds_bijou/gwow_crystal_blue_coin.png",
                coinValue = 620,
                primaryColorHex = 0xFF00E5FF,
                secondaryColorHex = 0xFF2563EB,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("crystal", "sapphire", "coin", "blue", "dyaman", "bijou")
            ),
            VirtualGiftItem(
                id = "gift_gwow_platinum_silver_coin",
                slug = "gwow_platinum_silver_coin",
                name = "Pyès Platin Ajan Gwow",
                subtitle = "Pure Brushed Platinum Gwow Coin",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_platinum_silver_coin.png",
                coinValue = 290,
                primaryColorHex = 0xFFCBD5E1,
                secondaryColorHex = 0xFF64748B,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("platinum", "silver", "coin", "gwow", "platin", "ajan")
            ),
            VirtualGiftItem(
                id = "gift_gleaming_gold_g_stack",
                slug = "gleaming_gold_g_stack",
                name = " Kòlòn Pyès Lò Gwow",
                subtitle = "Gleaming 5-Coin Gold Gwow Pillar",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gleaming_gold_g_stack.png",
                coinValue = 360,
                primaryColorHex = 0xFFFACC15,
                secondaryColorHex = 0xFFD97706,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("stack", "gold", "coins", "pillar", "pil", "lò")
            ),
            VirtualGiftItem(
                id = "gift_triple_gold_g_reserve",
                slug = "triple_gold_g_reserve",
                name = "Rezèv Rwayal Pyès Lò",
                subtitle = "Triple Bullion Gold Coin Stacks",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/triple_gold_g_reserve.png",
                coinValue = 480,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFFB45309,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("reserve", "gold", "stacks", "coins", "trezò", "lò")
            ),
            VirtualGiftItem(
                id = "gift_triple_silver_g_reserve",
                slug = "triple_silver_g_reserve",
                name = "Rezèv Platin Ajan",
                subtitle = "Triple Brushed Silver Coin Stacks",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/triple_silver_g_reserve.png",
                coinValue = 340,
                primaryColorHex = 0xFF94A3B8,
                secondaryColorHex = 0xFF475569,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("reserve", "silver", "platinum", "stacks", "ajan")
            ),
            VirtualGiftItem(
                id = "gift_bimetallic_gwow_coin_stack",
                slug = "bimetallic_gwow_coin_stack",
                name = " Trezò Bi-Metalik Gwow",
                subtitle = "Gold & Platinum Bi-Metallic Reserve",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/bimetallic_gwow_coin_stack.png",
                coinValue = 550,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF94A3B8,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("bimetallic", "gold", "silver", "coins", "riches")
            ),
            VirtualGiftItem(
                id = "gift_plaspam_violet_fortune_sack",
                slug = "plaspam_violet_fortune_sack",
                name = "Gwo Sak Fòtin Plaspam",
                subtitle = "Deluxe Violet Plaspam Money Bag",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwowapp_violet_fortune_sack.png",
                coinValue = 890,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFF59E0B,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("sack", "fortune", "plaspam", "violet", "vip", "sak")
            ),
            VirtualGiftItem(
                id = "gift_gwow_sapphire_fortune_sack",
                slug = "gwow_sapphire_fortune_sack",
                name = "Sak Safi Ble Gwow",
                subtitle = "Luminous Sapphire Blue Fortune Sack",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/gwow_sapphire_fortune_sack.png",
                coinValue = 670,
                primaryColorHex = 0xFF0284C7,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("sack", "sapphire", "blue", "fortune", "sak", "lajan")
            ),
            VirtualGiftItem(
                id = "gift_gwow_executive_card_wallet",
                slug = "gwow_executive_card_wallet",
                name = "Bous Egzekitif & Pyès Lò",
                subtitle = "Executive Gwow Wallet with Cards & Coins",
                category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                filePath = "gifts/luxury_lifestyle/gwow_executive_card_wallet.png",
                coinValue = 740,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("wallet", "cards", "coins", "executive", "bous", "liks")
            ),
            VirtualGiftItem(
                id = "gift_glowing_gold_gwow_chest",
                slug = "glowing_gold_gwow_chest",
                name = "Kòf Lò Lumine Gwow",
                subtitle = "Radiant Wooden & Gold Gwow Treasure Chest",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/glowing_gold_gwow_chest.png",
                coinValue = 1750,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFFB45309,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("chest", "gold", "glowing", "treasure", "kòf", "kado")
            ),
            VirtualGiftItem(
                id = "gift_cyber_silver_violet_chest",
                slug = "cyber_silver_violet_chest",
                name = "Kòf Platin & Mòv VIP",
                subtitle = "Cyber Platinum & Amethyst Coin Chest",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/cyber_silver_violet_chest.png",
                coinValue = 1950,
                primaryColorHex = 0xFF8B5CF6,
                secondaryColorHex = 0xFFCBD5E1,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("chest", "platinum", "violet", "vip", "kòf", "trezò")
            ),
            VirtualGiftItem(
                id = "gift_iridescent_chrome_vault_safe",
                slug = "iridescent_chrome_vault_safe",
                name = "Kòfrefò Kwòm & Lò",
                subtitle = "Iridescent Chrome Vault with Gold Wheel",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/iridescent_chrome_vault_safe.png",
                coinValue = 1100,
                primaryColorHex = 0xFF818CF8,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("safe", "vault", "chrome", "gold", "kòfrefò", "bank")
            ),
            VirtualGiftItem(
                id = "gift_plaspam_contactless_vip_card",
                slug = "plaspam_contactless_vip_card",
                name = "Kat Bankè Plaspam VIP",
                subtitle = "Holographic Violet Plaspam Smart Card",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/gwowapp_contactless_vip_card.png",
                coinValue = 1650,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFEC4899,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("card", "smartcard", "vip", "plaspam", "kat", "liks")
            ),
            VirtualGiftItem(
                id = "gift_gwow_floating_coins_phone",
                slug = "gwow_floating_coins_phone",
                name = " telefòn Gwow Lajan",
                subtitle = "Smartphone Orbiting Golden Gwow Coins",
                category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                filePath = "gifts/luxury_lifestyle/gwow_floating_coins_phone.png",
                coinValue = 1300,
                primaryColorHex = 0xFF9333EA,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("phone", "smartphone", "mobile", "coins", "telefòn", "liks")
            ),
            VirtualGiftItem(
                id = "gift_gwow_gold_shopping_cart",
                slug = "gwow_gold_shopping_cart",
                name = "Charyo Liks Pyès Lò",
                subtitle = "VIP Shopping Cart Overflowing with Gold",
                category = VirtualGiftCategory.LUXURY_LIFESTYLE,
                filePath = "gifts/luxury_lifestyle/gwow_gold_shopping_cart.png",
                coinValue = 980,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("cart", "shopping", "gold", "luxury", "charyo", "liks")
            ),
            VirtualGiftItem(
                id = "gift_radiant_magenta_gwow_box",
                slug = "radiant_magenta_gwow_box",
                name = "Bwat Sipriz Magenta Lò",
                subtitle = "Glowing Magenta & Gold Ribbon Gift Box",
                category = VirtualGiftCategory.GIFTS_SURPRISES,
                filePath = "gifts/gifts_surprises/radiant_magenta_gwow_box.png",
                coinValue = 560,
                primaryColorHex = 0xFFD946EF,
                secondaryColorHex = 0xFFF59E0B,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("gift", "box", "magenta", "surprise", "kado", "sipriz")
            ),
            VirtualGiftItem(
                id = "gift_grand_gwow_champion_cup",
                slug = "grand_gwow_champion_cup",
                name = "Koup Chanpyon Gwow Lò",
                subtitle = "Grand Golden Gwow 'G' Trophy Cup",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/grand_gwow_champion_cup.png",
                coinValue = 2000,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF7C3AED,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("cup", "trophy", "champion", "gwow", "koup", "tròfe")
            ),
            VirtualGiftItem(
                id = "gift_gwow_ribbon_medal_of_honor",
                slug = "gwow_ribbon_medal_of_honor",
                name = "Meday Onè Ruban Mòv",
                subtitle = "Golden Laurel Medal with Violet Neck Ribbon",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/gwow_ribbon_medal_of_honor.png",
                coinValue = 760,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF7C3AED,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("medal", "ribbon", "honor", "award", "meday", "onè")
            ),
            VirtualGiftItem(
                id = "gift_supreme_golden_gwow_star",
                slug = "supreme_golden_gwow_star",
                name = "Gwo Etwal Souvren Lò",
                subtitle = "Supreme Beveled 24K Gold Gwow Star",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/supreme_golden_gwow_star.png",
                coinValue = 690,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF9333EA,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("star", "supreme", "gold", "gwow", "etwal", "prim")
            ),
            VirtualGiftItem(
                id = "gift_imperial_gwow_crest_shield",
                slug = "imperial_gwow_crest_shield",
                name = "Boukliye Enperyal Gwow",
                subtitle = "Royal Gold & Violet Armor Crest Shield",
                category = VirtualGiftCategory.VIP_PREMIUM,
                filePath = "gifts/vip_premium/imperial_gwow_crest_shield.png",
                coinValue = 1250,
                primaryColorHex = 0xFF7C3AED,
                secondaryColorHex = 0xFFFFD700,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("shield", "imperial", "armor", "vip", "boukliye", "rwayal")
            ),
            VirtualGiftItem(
                id = "gift_violet_laurel_grand_rosette",
                slug = "violet_laurel_grand_rosette",
                name = "Gran Sòt Loreya Gwow",
                subtitle = "Golden Rosette Seal with Violet Laurel Ribbons",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/violet_laurel_grand_rosette.png",
                coinValue = 840,
                primaryColorHex = 0xFFF59E0B,
                secondaryColorHex = 0xFF8B5CF6,
                isVip = false,
                isFullScreenShowcase = true,
                keywords = listOf("rosette", "seal", "laurel", "medal", "meday", "siksè")
            ),
            VirtualGiftItem(
                id = "gift_riches_royal_crest_badge",
                slug = "riches_royal_crest_badge",
                name = "Anblèm Rwayal Richès",
                subtitle = "Crowned Diamond 'Richès' 3D Crest Badge",
                category = VirtualGiftCategory.RICHES_LAJAN,
                filePath = "gifts/riches_lajan/riches_royal_crest_badge.png",
                coinValue = 1500,
                primaryColorHex = 0xFFFFD700,
                secondaryColorHex = 0xFF7C3AED,
                isVip = true,
                isFullScreenShowcase = true,
                keywords = listOf("riches", "crest", "crown", "diamond", "anblèm", "lajan")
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
            ),
            VirtualGiftItem(
                id = "gift_neon_violet_bar_chart",
                slug = "neon_violet_bar_chart",
                name = "Grafik Neyon Konesans",
                subtitle = "Neon Violet & Gold Ascending Bar Chart",
                category = VirtualGiftCategory.ACHIEVEMENTS_REWARDS,
                filePath = "gifts/achievements_rewards/neon_violet_bar_chart.png",
                coinValue = 470,
                primaryColorHex = 0xFFA855F7,
                secondaryColorHex = 0xFFFACC15,
                isVip = false,
                isFullScreenShowcase = false,
                keywords = listOf("chart", "bars", "arrow", "growth", "grafik", "konesans", "siksè")
            )
        )
    }
}
