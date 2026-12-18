package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.formatCount
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun StudioEditPostPreviewCard(
    post: Post,
    currentUser: User,
    title: String,
    content: String,
    thumbnailUrl: String,
    tagsList: List<String>,
    selectedAudience: PostAudience,
    isMonetized: Boolean,
    priceUsd: Double,
    isDark: Boolean,
    softIndigoChipBg: Color,
    softAmberBg: Color,
    amberInk: Color,
    onPickThumbnail: () -> Unit
) {
    Surface(
        color = PlaspamGlassTokens.PrimaryWhite,
        shadowElevation = if (isDark) 0.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_post_live_feed_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Post Header (matches Feed PostHeader)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = currentUser.avatarUrl,
                        contentDescription = "Avatar ${currentUser.name}",
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = currentUser.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = Color(0xFF3B82F6),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "@${currentUser.username} • Kounye a •",
                                fontSize = 11.5.sp,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Kantite moun ki wè pòs la",
                                tint = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.78f),
                                modifier = Modifier.size(11.5.dp)
                            )
                            Text(
                                text = "${formatCount(post.viewsCount)} •",
                                fontSize = 11.sp,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                            Icon(
                                imageVector = when (selectedAudience) {
                                    PostAudience.PUBLIC -> Icons.Default.Public
                                    PostAudience.FRIENDS -> Icons.Default.Group
                                    PostAudience.PRIVATE -> Icons.Default.Lock
                                },
                                contentDescription = null,
                                tint = PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = selectedAudience.title,
                                fontSize = 11.sp,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isMonetized && priceUsd > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = softAmberBg
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = amberInk,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "$${String.format("%.2f", priceUsd)}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = amberInk
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 2. Post Caption / Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp,
                        color = PlaspamGlassTokens.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (content.isNotBlank()) {
                    val formattedCaption = remember(content) {
                        buildAnnotatedString {
                            val lines = content.split("\n")
                            lines.forEachIndexed { lineIndex, line ->
                                val words = line.split(" ")
                                words.forEachIndexed { wordIndex, word ->
                                    when {
                                        word.startsWith("#") && word.length > 1 -> {
                                            withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.SemiBold)) {
                                                append(word)
                                            }
                                        }
                                        word.startsWith("@") && word.length > 1 -> {
                                            withStyle(SpanStyle(color = PlaspamCyanAccent, fontWeight = FontWeight.SemiBold)) {
                                                append(word)
                                            }
                                        }
                                        else -> append(word)
                                    }
                                    if (wordIndex < words.size - 1) append(" ")
                                }
                                if (lineIndex < lines.size - 1) append("\n")
                            }
                        }
                    }

                    Text(
                        text = formattedCaption,
                        fontSize = 13.5.sp,
                        color = PlaspamGlassTokens.TextPrimary,
                        lineHeight = 19.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (tagsList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 2.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tagsList.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = softIndigoChipBg
                            ) {
                                Text(
                                    text = "#$tag",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Edge-to-Edge Post Media with Top-Left Small "Edit" Icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(PlaspamGlassTokens.SubtleIceSurface)
            ) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = "Minyati Piblikasyon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(PlaspamGlassTokens.PrimaryWhite.copy(alpha = 0.92f))
                        .clickable(onClick = onPickThumbnail)
                        .testTag("edit_post_import_thumbnail_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Enpòte minyati",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (isMonetized && priceUsd > 0.0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .background(Color.Black.copy(alpha = 0.72f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Peye Pou Gade • $${String.format("%.2f", priceUsd)}",
                                color = Color(0xFFFDE047),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // 4. Engagement Summary Row
            val sharesCount = (post.viewsCount / 12).coerceAtLeast(1)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (post.likesCount > 0) "${post.likesCount} jèm" else "",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PlaspamGlassTokens.TextSecondary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${post.commentsCount} kòmantè • $sharesCount pataj",
                        fontSize = 11.5.sp,
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            }

            HorizontalDivider(
                color = PlaspamGlassTokens.CoolBorder,
                thickness = 0.75.dp,
                modifier = Modifier.padding(horizontal = 14.dp)
            )

            // 5. Feed Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FeedActionItem(icon = Icons.Default.ThumbUpOffAlt, label = "Renmen")
                FeedActionItem(icon = Icons.Default.ChatBubbleOutline, label = "Kòmantè")
                FeedActionItem(icon = Icons.Default.Share, label = "Pataje")
                FeedActionItem(icon = Icons.Default.BookmarkBorder, label = "Sove")
            }
        }
    }
}

@Composable
private fun FeedActionItem(
    icon: ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = PlaspamGlassTokens.TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = PlaspamGlassTokens.TextSecondary
        )
    }
}
