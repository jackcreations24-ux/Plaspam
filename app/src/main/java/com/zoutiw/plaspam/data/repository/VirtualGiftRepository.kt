package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.model.VirtualGiftTransaction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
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
    private val scopeExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.w("VirtualGiftRepository", "Background coroutine failed safely", throwable)
    }
    private val ioScope = CoroutineScope(ioDispatcher + SupervisorJob() + scopeExceptionHandler)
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
        get() = appContext?.getSharedPreferences("plaspam_virtual_gifts_prefs", Context.MODE_PRIVATE)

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

        val mappedId = VIRTUAL_GIFT_LEGACY_ALIAS_MAP[clean.lowercase()]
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

        fun createMaster28GiftCatalog(): List<VirtualGiftItem> =
            buildMasterVirtualGiftCatalogCore() + buildMasterVirtualGiftCatalogEducationAndVip()
    }
}