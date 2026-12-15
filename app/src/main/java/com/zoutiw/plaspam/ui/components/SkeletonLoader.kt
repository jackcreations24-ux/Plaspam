package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

/**
 * Glossy 3D Glassmorphic Shimmer Brush for skeleton loaders with smooth, infinite specular sweep animation.
 * Preserves Plaspam's clean white (#FFFFFF / #F8FAFC) aesthetic with subtle pearl-lavender highlights.
 */
@Composable
fun shimmerBrush(showShimmer: Boolean = true): Brush {
    val isDark = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
    if (!showShimmer) {
        val flatColor = if (isDark) Color(0xFF131D31) else Color(0xFFE8EEF6)
        return Brush.linearGradient(
            colors = listOf(flatColor, flatColor)
        )
    }

    val shimmerColors = if (isDark) {
        listOf(
            Color(0xFF0F172A).copy(alpha = 0.85f),
            Color(0xFF1E293B).copy(alpha = 0.92f),
            Color(0xFF334155),
            Color(0xFF1E293B).copy(alpha = 0.90f),
            Color(0xFF0F172A).copy(alpha = 0.85f)
        )
    } else {
        listOf(
            Color(0xFFE2E8F0).copy(alpha = 0.72f),
            Color(0xFFEEF2FF).copy(alpha = 0.90f),
            Color(0xFFFFFFFF),
            Color(0xFFE0E7FF).copy(alpha = 0.85f),
            Color(0xFFE2E8F0).copy(alpha = 0.72f)
        )
    }

    val transition = rememberInfiniteTransition(label = "plaspam_shimmer_transition")
    val translateAnim by transition.animateFloat(
        initialValue = -400f,
        targetValue = 1400f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plaspam_shimmer_translate"
    )

    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(x = translateAnim - 550f, y = (translateAnim - 550f) * 0.45f),
        end = Offset(x = translateAnim, y = translateAnim * 0.45f)
    )
}

/**
 * Shimmering skeleton loader for the top "Konesans & Masterclass" horizontal carousel in the Feed.
 */
@Composable
fun SkeletonKnowledgeCarousel(
    modifier: Modifier = Modifier
) {
    val brush = shimmerBrush()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 8.dp)
            .testTag("skeleton_knowledge_carousel")
    ) {
        // Section Header Skeleton ("Konesans & Masterclass" + "Voir tout")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(brush)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(172.dp)
                        .height(17.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(brush)
                )
            }

            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(brush)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Row of Shimmering Masterclass Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(2) { idx ->
                SkeletonFeaturedKnowledgeCard(
                    brush = brush,
                    modifier = Modifier.testTag("skeleton_knowledge_card_$idx")
                )
            }
        }
    }
}

@Composable
private fun SkeletonFeaturedKnowledgeCard(
    brush: Brush,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(236.dp)
            .height(182.dp)
            .plaspamWhiteGlassCard(
                cornerRadius = 22.dp,
                elevation = 4.dp
            )
    ) {
        // 40.dp 3D Category Hero Illustration Shimmer Placeholder in bottom-right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 10.dp)
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(brush)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Category Badge + Price Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .width(58.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(brush)
                )
            }

            // Middle: 2 Title lines + "more..." pill
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(11.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
            }

            // Bottom Row: Author Avatar + Author Name
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(brush)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
            }
        }
    }
}

/**
 * High-quality shimmering skeleton loader matching the exact anatomy of Plaspam's 3D Glass PostCard.
 */
@Composable
fun SkeletonPostCard(
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    val brush = shimmerBrush()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag(if (index == 0) "skeleton_post_card" else "skeleton_post_card_$index"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            // 1. Author Header Skeleton (Avatar + Name/Verified + Timestamp/Views/Public + 3-Dot Glass Orb)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar circle with subtle border
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(brush)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )

                Spacer(modifier = Modifier.width(10.dp))

                // Name & Metadata (Timestamp • Eye Views • Public)
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(128.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(brush)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(brush)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(brush)
                        )
                    }
                }

                // 3-dot 3D Glass Orb skeleton
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(brush)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Title, Description & Hashtag Pills Skeleton
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Bold Title line
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(brush)
                )
                // Description lines
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Hashtag chips row (#Android, #Compose, #Plaspam)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(68.dp, 76.dp, 64.dp).forEach { pillWidth ->
                        Box(
                            modifier = Modifier
                                .width(pillWidth)
                                .height(24.dp)
                                .clip(RoundedCornerShape(50))
                                .background(brush)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Media Placeholder Skeleton (full width matching PostCard)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .background(brush)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Engagement Summary Skeleton
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f),
                thickness = 0.75.dp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 5. Action Bar Skeleton: 4 evenly spaced glossy pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .width(64.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(50))
                            .background(brush)
                    )
                }
            }
        }
    }
}

/**
 * Shimmer skeleton for profile header
 */
@Composable
fun SkeletonProfileHeader(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(brush)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(brush)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(brush)
        )
    }
}
