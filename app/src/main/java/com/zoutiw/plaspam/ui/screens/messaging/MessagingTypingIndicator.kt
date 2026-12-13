package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatBackgroundPresets
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

/**
 * Real-time Chat Partner Typing Indicator with breathing dots and Lottie-compatible animation,
 * matching the exact quality, configuration, and styling of the comments sheet indicator.
 */
@Composable
fun ChatTypingBubbleItem(
    partnerName: String,
    partnerAvatar: String? = null,
    bgPreset: ChatBackgroundPreset = ChatBackgroundPresets.first(),
    modifier: Modifier = Modifier
) {
    val auraTransition = rememberInfiniteTransition(label = "chat_typing_aura")
    val dot1Scale by auraTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_scale"
    )
    val dot1Alpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_alpha"
    )
    val dot1Float by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(0)
        ),
        label = "dot1_float"
    )

    val dot2Scale by auraTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_scale"
    )
    val dot2Alpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_alpha"
    )
    val dot2Float by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(180)
        ),
        label = "dot2_float"
    )

    val dot3Scale by auraTransition.animateFloat(
        initialValue = 0.70f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_scale"
    )
    val dot3Alpha by auraTransition.animateFloat(
        initialValue = 0.40f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_alpha"
    )
    val dot3Float by auraTransition.animateFloat(
        initialValue = 0f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
            initialStartOffset = StartOffset(360)
        ),
        label = "dot3_float"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("chat_typing_indicator"),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = CircleShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
        ) {
            AsyncImage(
                model = partnerAvatar,
                contentDescription = partnerName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.SecondaryPearl)
                    .border(
                        width = 1.5.dp,
                        brush = PlaspamGlassTokens.GlossyVioletPinkGradient,
                        shape = CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(PlaspamEmerald, CircleShape)
                    .border(1.5.dp, Color.White, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        val typingShape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 6.dp)
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = typingShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.22f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.25f)
                )
                .clip(typingShape)
                .background(
                    brush = bgPreset.incomingBubbleBrush,
                    shape = typingShape
                )
                .border(
                    width = 1.dp,
                    brush = bgPreset.incomingBorderBrush,
                    shape = typingShape
                )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$partnerName ap ekri",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = bgPreset.incomingSecondaryTextColor
                )

                Spacer(modifier = Modifier.width(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = dot1Float.dp)
                            .scale(dot1Scale)
                            .alpha(dot1Alpha)
                            .size(6.5.dp)
                            .background(PlaspamGlassTokens.BrandVioletGradient, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = dot2Float.dp)
                            .scale(dot2Scale)
                            .alpha(dot2Alpha)
                            .size(6.5.dp)
                            .background(PlaspamGlassTokens.BrandVioletGradient, CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = dot3Float.dp)
                            .scale(dot3Scale)
                            .alpha(dot3Alpha)
                            .size(6.5.dp)
                            .background(PlaspamGlassTokens.GlossyLivePinkGradient, CircleShape)
                    )
                }
            }
        }
    }
}
