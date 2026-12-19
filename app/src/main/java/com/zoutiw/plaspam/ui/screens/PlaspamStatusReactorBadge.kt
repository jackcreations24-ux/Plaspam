package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiImage
import com.zoutiw.plaspam.ui.components.PostReactionOption
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun PlaspamStatusReactorBadge(
    statusId: String,
    currentReactorOption: PostReactionOption,
    currentReactorAvatar: String,
    currentReactorName: String,
    reactionLottieTrigger: Int
) {
    val reactionEmojiPopScale = remember(statusId) { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(reactionLottieTrigger) {
        if (reactionLottieTrigger > 0) {
            reactionEmojiPopScale.snapTo(0.45f)
            reactionEmojiPopScale.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.spring(
                    dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy,
                    stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                )
            )
        }
    }

    val reactionLottieComposition by rememberLottieComposition(
        LottieCompositionSpec.JsonString(STATUS_REACTION_LOTTIE_JSON)
    )
    val reactionLottieProgress by animateLottieCompositionAsState(
        composition = reactionLottieComposition,
        iterations = 1,
        speed = 1.25f,
        isPlaying = reactionLottieTrigger > 0,
        restartOnPlay = true
    )

    Box(
        modifier = Modifier
            .size(50.dp)
            .testTag("status_last_reactor_box"),
        contentAlignment = Alignment.Center
    ) {
        if (currentReactorAvatar.isNotBlank()) {
            AsyncImage(
                model = currentReactorAvatar,
                contentDescription = if (currentReactorName.isNotBlank()) "Dènye reyaksyon pa $currentReactorName" else "Dènye reyaksyon",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    .testTag("status_last_reactor_avatar")
            )
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent)),
                        CircleShape
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                    .testTag("status_last_reactor_avatar"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentReactorName.trim().take(1).uppercase().ifBlank { "★" },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )
            }
        }

        if (reactionLottieTrigger > 0) {
            LottieAnimation(
                composition = reactionLottieComposition,
                progress = { reactionLottieProgress },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("status_reaction_lottie_animation")
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(28.dp)
                .graphicsLayer {
                    scaleX = reactionEmojiPopScale.value
                    scaleY = reactionEmojiPopScale.value
                }
                .clip(CircleShape)
                .background(Color(0xFF25D366), CircleShape)
                .border(1.5.dp, Color.White, CircleShape)
                .testTag("status_last_reactor_emoji_badge"),
            contentAlignment = Alignment.Center
        ) {
            Plaspam3DEmojiImage(
                filePath = currentReactorOption.filePath,
                contentDescription = currentReactorOption.label,
                size = 18.dp,
                eagerInlineLoad = true,
                modifier = Modifier.testTag("status_last_reactor_3d_emoji_${currentReactorOption.id}")
            )
        }
    }
}
