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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.VirtualGiftItem
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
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
                if (this.size.minDimension <= 1f) return@Canvas
                val r = (this.size.minDimension * 0.48f).coerceAtLeast(1f)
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

@Composable
internal fun VirtualGiftCoinConfigDialog(
    targetGift: VirtualGiftItem,
    customCoinInput: String,
    isDark: Boolean,
    onInputChange: (String) -> Unit,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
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
                    onValueChange = { raw -> onInputChange(raw.filter { it.isDigit() }.take(6)) },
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
                        onSave(parsed)
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("virtual_gift_coin_config_save_btn")
            ) {
                Text("Sove", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anile")
            }
        }
    )
}

@Composable
internal fun VirtualGiftGridItemCard(
    gift: VirtualGiftItem,
    isSelected: Boolean,
    isDark: Boolean,
    onSelect: () -> Unit,
    onEditCoin: () -> Unit
) {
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
                    if (isDark) listOf(Color(0xFF1E293B), Color(0xFF334155))
                    else listOf(Color(0xFFE2E8F0), Color(0xFFF1F5F9))
                )
            }
        ),
        modifier = Modifier
            .clickable { onSelect() }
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
                        .clickable { onEditCoin() }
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
