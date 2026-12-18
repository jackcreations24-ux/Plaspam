package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveGiftItem
import kotlinx.coroutines.delay

// ==================== 2. IMMERSIVE FULL-SCREEN 3D GIFT OVERLAY ====================
@Composable
fun LiveImmersive3DGiftOverlay(
    showcaseEvent: ActiveGiftShowcaseEvent?,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRobolectric = remember {
        android.os.Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            android.os.Build.HARDWARE.contains("robolectric", ignoreCase = true) ||
            (try { Class.forName("org.robolectric.RobolectricTestRunner") != null } catch (_: Throwable) { false }) ||
            (try { Class.forName("org.robolectric.RuntimeEnvironment") != null } catch (_: Throwable) { false })
    }
    LaunchedEffect(showcaseEvent?.id) {
        if (showcaseEvent != null && !isRobolectric) {
            delay(3800L)
            onAnimationFinished()
        }
    }

    AnimatedVisibility(
        visible = showcaseEvent != null,
        enter = fadeIn(tween(280)) + scaleIn(spring(dampingRatio = 0.65f, stiffness = 280f), initialScale = 0.7f),
        exit = fadeOut(tween(320)) + scaleOut(tween(320), targetScale = 1.15f),
        modifier = modifier.fillMaxSize()
    ) {
        val event = showcaseEvent ?: return@AnimatedVisibility
        val gift = event.gift
        val rayRotation: Float
        val floatOffset: Float
        if (isRobolectric) {
            rayRotation = 0f
            floatOffset = 0f
        } else {
            val infiniteTransition = rememberInfiniteTransition(label = "fullscreen_3d_gift")
            val animRay by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing)),
                label = "ray_rotation"
            )
            val animFloat by infiniteTransition.animateFloat(
                initialValue = -10f,
                targetValue = 10f,
                animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                label = "float_offset"
            )
            rayRotation = animRay
            floatOffset = animFloat
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(gift.primaryColorHex).copy(alpha = 0.38f),
                            Color(gift.secondaryColorHex).copy(alpha = 0.22f),
                            Color.Black.copy(alpha = 0.55f)
                        )
                    )
                )
                .clickable { onAnimationFinished() }
                .testTag("live_fullscreen_3d_gift_overlay"),
            contentAlignment = Alignment.Center
        ) {
            // Volumetric God-Rays & Stage Particles Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (size.minDimension <= 1f) return@Canvas
                val cx = size.width / 2f
                val cy = size.height * 0.43f
                val maxR = (minOf(size.width, size.height) * 0.55f).coerceAtLeast(1f)

                rotate(rayRotation, pivot = Offset(cx, cy)) {
                    for (i in 0 until 12) {
                        val startAngle = i * 30f
                        drawArc(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(gift.accentGoldHex).copy(alpha = 0.28f),
                                    Color(gift.primaryColorHex).copy(alpha = 0.10f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = maxR
                            ),
                            startAngle = startAngle,
                            sweepAngle = 12f,
                            useCenter = true,
                            topLeft = Offset(cx - maxR, cy - maxR),
                            size = Size(maxR * 2f, maxR * 2f)
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LiveObsidianBlack.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.horizontalGradient(
                            listOf(LiveImperialGold, Color(gift.primaryColorHex), LiveElectricBlue)
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = event.sender.avatarUrl,
                            contentDescription = event.sender.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, LiveImperialGold, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = event.sender.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = LiveImperialGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "sent 3D Masterpiece • ${gift.name}",
                                color = LiveImperialGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "x${event.comboCount}",
                            color = LiveElectricBlue,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier.padding(top = (floatOffset + 10f).dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiveGift3DArtwork(
                        gift = gift,
                        size = 210.dp,
                        animated = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = gift.name.uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "${gift.subtitle} • +${gift.coinPrice * event.comboCount} Coins",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
internal fun LiveGiftGridItemCard(
    gift: LiveGiftItem,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Color(0xFF231048) else Color.White.copy(alpha = 0.05f),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            brush = if (isSelected) {
                Brush.linearGradient(listOf(LiveNeonPink, LiveImperialGold, LiveElectricBlue))
            } else {
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.Transparent))
            }
        ),
        modifier = Modifier
            .clickable(onClick = onSelect)
            .testTag("live_gift_item_${gift.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (gift.isFullScreen3DShowcase) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = LiveImperialGold.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = if (gift.isVipExclusive) "3D VIP" else "3D FX",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(13.dp))
            }

            LiveGift3DArtwork(
                gift = gift,
                size = 56.dp,
                animated = isSelected
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = gift.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = null,
                    tint = LiveImperialGold,
                    modifier = Modifier.size(11.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "${gift.coinPrice}",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }
    }
}
