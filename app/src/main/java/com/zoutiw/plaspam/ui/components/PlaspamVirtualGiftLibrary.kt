package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.VirtualGiftCategory
import com.zoutiw.plaspam.data.model.VirtualGiftItem
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.repository.VirtualGiftRepository
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Dedicated in-memory LRU Bitmap Cache for isolated 3D Virtual Gift PNG assets.
 * Decodes on demand via Dispatchers.IO so the entire library is never loaded into memory simultaneously.
 */
object VirtualGiftBitmapCache {
    private val lruCache = object : LruCache<String, ImageBitmap>(48) {}

    fun normalizePath(rawPath: String): String {
        return rawPath.trim()
            .removePrefix("file:///android_asset/")
            .removePrefix("public/")
            .removePrefix("/")
    }

    fun get(rawPath: String): ImageBitmap? {
        val key = normalizePath(rawPath)
        if (key.isBlank()) return null
        synchronized(lruCache) {
            lruCache.get(key)?.let { return it }
        }
        return EmojiBitmapCache.get(key)
    }

    fun loadOrDecode(context: Context, rawPath: String): ImageBitmap? {
        val cleanPath = normalizePath(rawPath)
        if (cleanPath.isBlank()) return null
        synchronized(lruCache) {
            lruCache.get(cleanPath)?.let { return it }
        }
        EmojiBitmapCache.get(cleanPath)?.let { bmp ->
            synchronized(lruCache) { lruCache.put(cleanPath, bmp) }
            return bmp
        }
        return try {
            context.assets.open(cleanPath).use { stream ->
                val decoded = BitmapFactory.decodeStream(stream)?.asImageBitmap()
                if (decoded != null) {
                    synchronized(lruCache) {
                        lruCache.put(cleanPath, decoded)
                    }
                }
                decoded
            }
        } catch (oom: OutOfMemoryError) {
            synchronized(lruCache) { lruCache.evictAll() }
            null
        } catch (_: Throwable) {
            null
        }
    }
}

/**
 * Renders an isolated 3D Virtual Gift RGBA PNG asset with lazy loading, LRU caching,
 * transparent background, and optional 3D floating + specular aura animation.
 */
@Composable
fun Plaspam3DVirtualGiftImage(
    filePath: String,
    contentDescription: String,
    size: Dp = 60.dp,
    animated: Boolean = false,
    accentColorHex: Long = 0xFFF59E0B,
    eagerLoad: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanPath = remember(filePath) { VirtualGiftBitmapCache.normalizePath(filePath) }
    var bitmap by remember(cleanPath) {
        val cached = VirtualGiftBitmapCache.get(cleanPath)
        val initial = if (cached == null && eagerLoad && cleanPath.isNotBlank()) {
            VirtualGiftBitmapCache.loadOrDecode(context, cleanPath)
        } else {
            cached
        }
        mutableStateOf(initial)
    }

    LaunchedEffect(cleanPath) {
        if (bitmap == null && cleanPath.isNotBlank()) {
            bitmap = withContext(Dispatchers.IO) {
                VirtualGiftBitmapCache.loadOrDecode(context, cleanPath)
            }
        }
    }

    val isRobo = remember {
        android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            android.os.Build.HARDWARE.contains("robolectric", ignoreCase = true)
    }

    val pulseScale: Float
    val floatOffsetY: Float
    if (!animated || isRobo) {
        pulseScale = 1f
        floatOffsetY = 0f
    } else {
        val transition = rememberInfiniteTransition(label = "vg_3d_anim_$cleanPath")
        val animScale by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "vg_scale"
        )
        val animBob by transition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(1050, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "vg_bob"
        )
        pulseScale = animScale
        floatOffsetY = animBob
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (animated) {
            val accentColor = Color(accentColorHex)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = this.size.minDimension * 0.48f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.28f),
                            accentColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(this.size.width / 2f, this.size.height / 2f),
                        radius = r
                    ),
                    radius = r
                )
            }
        }

        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        translationY = floatOffsetY.dp.toPx()
                    }
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size * 0.72f)
                    .background(Color(accentColorHex).copy(alpha = 0.10f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = contentDescription,
                    tint = Color(accentColorHex).copy(alpha = 0.55f),
                    modifier = Modifier.size(size * 0.42f)
                )
            }
        }
    }
}

/**
 * Reusable Virtual Gifts Library Bottom Sheet accessible from:
 * - Private Chat
 * - Live Rooms
 * - User Profiles
 * - Comments and Reactions
 * - Creator Support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaspamVirtualGiftBottomSheet(
    surface: VirtualGiftSurface,
    recipientName: String = "",
    recipientId: String = "",
    onDismiss: () -> Unit,
    onGiftSent: (gift: VirtualGiftItem, quantity: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { VirtualGiftRepository.getInstance(context) }
    val allGifts by repository.gifts.collectAsState()

    var selectedCategory by remember { mutableStateOf<VirtualGiftCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCombo by remember { mutableIntStateOf(1) }

    val displayedGifts = remember(allGifts, selectedCategory, searchQuery) {
        repository.searchGifts(searchQuery, selectedCategory)
    }

    var selectedGift by remember(displayedGifts, allGifts) {
        mutableStateOf(displayedGifts.firstOrNull() ?: allGifts.firstOrNull())
    }

    // Configurable coin value modal state
    var editingCoinGift by remember { mutableStateOf<VirtualGiftItem?>(null) }
    var customCoinInput by remember { mutableStateOf("") }

    val isDark = LocalIsDarkTheme.current
    editingCoinGift?.let { targetGift ->
        AlertDialog(
            onDismissRequest = { editingCoinGift = null },
            containerColor = if (isDark) Color(0xFF0B1120) else Color.White,
            title = {
                Text(
                    text = "Konfigire Valè Pyès • ${targetGift.name}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = PlaspamGlassTokens.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Plaspam3DVirtualGiftImage(
                            filePath = targetGift.filePath,
                            contentDescription = targetGift.name,
                            size = 48.dp,
                            eagerLoad = true
                        )
                        Column {
                            Text(
                                text = targetGift.name,
                                fontWeight = FontWeight.Bold,
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = targetGift.category.displayTitle,
                                fontSize = 12.sp,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customCoinInput,
                        onValueChange = { raw ->
                            customCoinInput = raw.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("Valè Pyès (Coins)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("virtual_gift_coin_config_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customCoinInput.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            repository.configureGiftCoinValue(targetGift.id, parsed)
                            if (selectedGift?.id == targetGift.id) {
                                selectedGift = targetGift.copy(coinValue = parsed)
                            }
                        }
                        editingCoinGift = null
                    },
                    modifier = Modifier.testTag("virtual_gift_coin_config_save_btn")
                ) {
                    Text("Sove", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCoinGift = null }) {
                    Text("Anile")
                }
            }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = PlaspamGlassTokens.PrimaryBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.CoolBorder)
            )
        },
        modifier = modifier.testTag("plaspam_virtual_gift_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PlaspamGlassTokens.PrimaryBackground)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            // 1. Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = surface.kreyolTitle,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = if (recipientName.isNotBlank()) {
                                "Bibliyotèk 28 Kado 3D • Pou $recipientName"
                            } else {
                                "Bibliyotèk Kado Vityèl 3D • 6 Kategori Ofisyèl"
                            },
                            fontSize = 11.5.sp,
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .plaspam3DGlassOrb(elevation = 3.dp)
                        .clickable { onDismiss() }
                        .testTag("virtual_gift_sheet_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // 2. Search Capsule
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .height(36.dp)
                    .plaspam3DFrostedWhitePill(cornerRadius = 18.dp, elevation = 1.5.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("virtual_gift_search_input"),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Chèche kado 3D (dyaman, kouwòn, yatch, lajan, tròfe...)",
                                        fontSize = 12.sp,
                                        color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                inner()
                            }
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Efase",
                            tint = PlaspamGlassTokens.TextSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { searchQuery = "" }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3. The 6 Official Gift Categories Filter Row (Edge-to-Edge)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("virtual_gift_categories_row"),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "cat_all") {
                    val isAllSelected = selectedCategory == null
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .then(
                                if (isAllSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 16.dp,
                                        elevation = 4.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                } else {
                                    Modifier.plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 1.5.dp)
                                }
                            )
                            .clickable { selectedCategory = null }
                            .padding(horizontal = 12.dp)
                            .testTag("virtual_gift_cat_all"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tout (${allGifts.size})",
                            fontSize = 12.sp,
                            fontWeight = if (isAllSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isAllSelected) Color.White else PlaspamGlassTokens.TextPrimary
                        )
                    }
                }

                items(VirtualGiftCategory.entries, key = { it.id }) { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 16.dp,
                                        elevation = 4.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                } else {
                                    Modifier.plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 1.5.dp)
                                }
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 11.dp)
                            .testTag("virtual_gift_cat_${cat.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else Color(cat.accentColorHex),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = cat.displayTitle,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Lazy Loaded 3D Gifts Grid (4 columns, preserving transparent backgrounds)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .testTag("virtual_gift_lazy_grid")
            ) {
                items(displayedGifts.distinctBy { it.id }, key = { it.id }) { gift ->
                    val isSelected = selectedGift?.id == gift.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) {
                            if (isDark) Color(0xFF1E1B4B) else Color(0xFFF5F3FF)
                        } else {
                            if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            brush = if (isSelected) {
                                PlaspamGlassTokens.BrandVioletGradient
                            } else {
                                Brush.linearGradient(
                                    if (isDark) {
                                        listOf(Color(0xFF1E293B), Color(0xFF334155))
                                    } else {
                                        listOf(Color(0xFFE2E8F0), Color(0xFFF1F5F9))
                                    }
                                )
                            }
                        ),
                        modifier = Modifier
                            .clickable { selectedGift = gift }
                            .testTag("virtual_gift_card_${gift.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (gift.isVip) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7)
                                    ) {
                                        Text(
                                            text = "VIP",
                                            color = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 8.5.sp,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }

                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Konfigire pyès",
                                    tint = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.65f),
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clickable {
                                            customCoinInput = gift.coinValue.toString()
                                            editingCoinGift = gift
                                        }
                                        .testTag("virtual_gift_edit_coin_${gift.id}")
                                )
                            }

                            Plaspam3DVirtualGiftImage(
                                filePath = gift.filePath,
                                contentDescription = gift.name,
                                size = 54.dp,
                                animated = isSelected,
                                accentColorHex = gift.primaryColorHex
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = gift.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = PlaspamGlassTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Diamond,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(10.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${gift.coinValue}",
                                    color = Color(0xFFB45309),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 5. Combo Selector + Send Action Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1, 5, 10, 99).forEach { combo ->
                        val isComboActive = selectedCombo == combo
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .then(
                                    if (isComboActive) {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 16.dp,
                                            elevation = 3.dp,
                                            gradient = PlaspamGlassTokens.BrandVioletGradient
                                        )
                                    } else {
                                        Modifier.plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 1.5.dp)
                                    }
                                )
                                .clickable { selectedCombo = combo }
                                .padding(horizontal = 10.dp)
                                .testTag("virtual_gift_combo_$combo"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "x$combo",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isComboActive) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }

                val activeGift = selectedGift
                val totalCoins = (activeGift?.coinValue ?: 0) * selectedCombo
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 19.dp,
                            elevation = 5.dp,
                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                        )
                        .clickable(enabled = activeGift != null) {
                            activeGift?.let { giftToSend ->
                                repository.recordGiftSent(
                                    gift = giftToSend,
                                    quantity = selectedCombo,
                                    recipientId = recipientId,
                                    recipientName = recipientName,
                                    surface = surface
                                )
                                onGiftSent(giftToSend, selectedCombo)
                            }
                        }
                        .padding(horizontal = 16.dp)
                        .testTag("virtual_gift_send_confirm_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (activeGift != null) {
                            "${surface.actionLabel} • ${activeGift.name} ($totalCoins 💎)"
                        } else {
                            surface.actionLabel
                        },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
