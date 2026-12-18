package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.InlineRich3DEmojiText
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiImage
import com.zoutiw.plaspam.ui.components.PostReactionOption
import com.zoutiw.plaspam.ui.components.PostReactionPickerOverlay
import com.zoutiw.plaspam.ui.components.PostReactionStore
import com.zoutiw.plaspam.ui.components.StatusGradientPreset
import com.zoutiw.plaspam.ui.components.buildStatusSmartStyledText
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun BoxScope.PlaspamStatusBottomAndActions(
    stat: StatusItem,
    hasVisualMedia: Boolean,
    gradientPreset: StatusGradientPreset,
    resolvedFontFamily: FontFamily,
    resolvedFontStyle: FontStyle,
    bgAudioUri: String?,
    isBgAudioMuted: Boolean,
    onToggleBgAudioMuted: () -> Unit,
    isDescriptionExpanded: Boolean,
    onExpandDescription: () -> Unit,
    onOpenReadingMode: () -> Unit,
    isLiked: Boolean,
    likesCount: Int,
    resolvedCommentsCount: Int,
    allReactionEmojis: List<EmojiItem>,
    selectedReactionOverride: PostReactionOption?,
    latestReactionOverride: PostReactionOption?,
    latestReactorAvatarOverride: String?,
    latestReactorNameOverride: String?,
    reactionLottieTrigger: Int,
    isReactionPickerVisible: Boolean,
    onLikeClick: () -> Unit,
    onToggleReactionPicker: () -> Unit,
    onOpenComments: () -> Unit,
    onShareClick: () -> Unit,
    onSelectReaction: (PostReactionOption) -> Unit,
    onDismissReactionPicker: () -> Unit
) {
    val isVisualMediaForBottom = hasVisualMedia ||
        stat.mediaType == "PHOTO" ||
        stat.mediaType == "IMAGE" ||
        stat.mediaType == "VIDEO"
    val bottomDescriptionText = if (stat.mediaType == "VIDEO" && stat.content == "📱 Videyo Pòtrè") "" else stat.content.trim()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomStart)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val durLabel = if (stat.durationHours == 168) "7 Jou" else "${stat.durationHours}h"
            val badgeText = "💎 ${stat.categoryBadge} • $durLabel"

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = PlaspamIndigoPrimary.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenReadingMode() }
                        .testTag("status_we_tout_btn")
                ) {
                    Text(
                        text = "Wè tout",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        maxLines = 1
                    )
                }
            }

            if (isVisualMediaForBottom && bottomDescriptionText.isNotBlank()) {
                val isLongDescription = bottomDescriptionText.length > 100
                val visibleDescriptionText = if (isLongDescription && !isDescriptionExpanded) {
                    bottomDescriptionText.take(100).trimEnd()
                } else {
                    bottomDescriptionText
                }

                val styledDescriptionText = remember(visibleDescriptionText) {
                    buildStatusSmartStyledText(
                        rawText = visibleDescriptionText,
                        hashtagColor = Color(0xFF7DD3FC),
                        mentionColor = Color(0xFFFEF08A)
                    )
                }
                val bottomDescriptionStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = resolvedFontFamily,
                    fontStyle = resolvedFontStyle,
                    fontWeight = if (stat.fontStyleIndex == 0 || stat.fontStyleIndex == 3) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = Color.White,
                    textAlign = TextAlign.Start,
                    shadow = if (stat.fontStyleIndex == 3) {
                        Shadow(color = gradientPreset.accentColor, offset = Offset(0f, 0f), blurRadius = 14f)
                    } else {
                        Shadow(color = Color.Black.copy(alpha = 0.6f), offset = Offset(0f, 1f), blurRadius = 4f)
                    }
                )

                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (visibleDescriptionText.contains("[emoji3d:")) {
                        InlineRich3DEmojiText(
                            text = visibleDescriptionText,
                            style = bottomDescriptionStyle,
                            color = Color.White,
                            inlineEmojiSize = 16.sp,
                            maxLines = if (isDescriptionExpanded) 10 else 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_bottom_description_text")
                        )
                    } else {
                        Text(
                            text = styledDescriptionText,
                            style = bottomDescriptionStyle,
                            textAlign = TextAlign.Start,
                            maxLines = if (isDescriptionExpanded) 10 else 5,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_bottom_description_text")
                        )
                    }

                    if (isLongDescription && !isDescriptionExpanded) {
                        Text(
                            text = "...",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PlaspamCyanAccent
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onExpandDescription() }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("status_description_more_btn")
                        )
                    }
                }
            }

            if (stat.audioTrackTitle.isNotBlank()) {
                val hasPlayableBgAudio = !bgAudioUri.isNullOrBlank()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (hasPlayableBgAudio) Modifier.clickable { onToggleBgAudioMuted() } else Modifier
                        )
                        .padding(top = 2.dp, end = 6.dp)
                        .testTag("status_audio_ticker")
                ) {
                    Icon(
                        imageVector = when {
                            hasPlayableBgAudio && isBgAudioMuted -> Icons.Default.PlayArrow
                            hasPlayableBgAudio -> Icons.Default.Pause
                            else -> Icons.Default.MusicNote
                        },
                        contentDescription = if (hasPlayableBgAudio) {
                            if (isBgAudioMuted) "Jwe mizik la" else "Poze mizik la"
                        } else null,
                        tint = gradientPreset.accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stat.audioTrackTitle,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.92f)),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        fun resolveReactionById(reactionId: String?): PostReactionOption? {
            if (reactionId.isNullOrBlank()) return null
            PostReactionStore.defaultQuickReactions.find { it.id == reactionId }?.let { return it }
            return allReactionEmojis.find { it.id == reactionId }?.let { PostReactionStore.fromEmojiItem(it) }
        }

        val persistedLatestReaction = remember(stat.latestReactionId, allReactionEmojis) {
            resolveReactionById(stat.latestReactionId)
        }
        val currentReactorOption = latestReactionOverride ?: persistedLatestReaction
        val currentReactorAvatar = latestReactorAvatarOverride ?: stat.latestReactorAvatarUrl.orEmpty()
        val currentReactorName = latestReactorNameOverride ?: stat.latestReactorName.orEmpty()

        val reactionEmojiPopScale = remember(stat.id) { Animatable(1f) }
        LaunchedEffect(reactionLottieTrigger) {
            if (reactionLottieTrigger > 0) {
                reactionEmojiPopScale.snapTo(0.45f)
                reactionEmojiPopScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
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

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .width(56.dp)
                .padding(bottom = 4.dp)
        ) {
            if (currentReactorOption != null) {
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

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF25D366), CircleShape)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Plaspam3DEmojiImage(
                            filePath = currentReactorOption.filePath,
                            contentDescription = currentReactorOption.label,
                            size = 18.dp,
                            eagerInlineLoad = true
                        )
                    }
                }
            }
        }
    }
}
