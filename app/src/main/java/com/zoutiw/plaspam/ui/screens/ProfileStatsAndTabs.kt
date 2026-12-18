package com.zoutiw.plaspam.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.PlaspamFormattingUtils

internal enum class ProfileContentTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    POSTS("Pòs", Icons.Filled.GridView, Icons.Filled.GridView, "profile_tab_posts"),
    MEDIA("Medya", Icons.Filled.Image, Icons.Outlined.Image, "profile_tab_media"),
    SAVED("Sove", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "profile_tab_saved")
}

@Composable
internal fun ProfileStatisticsPanel(
    friendsCount: String,
    followingCount: String = "0",
    groupsCount: String,
    postsCount: String,
    savedCount: String,
    isOwnProfile: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(
                cornerRadius = 20.dp,
                elevation = 5.dp,
                surfaceColor = PlaspamGlassTokens.PrimaryWhite,
                secondaryColor = PlaspamGlassTokens.SubtleIceSurface
            )
            .testTag("profile_statistics_panel")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isOwnProfile) {
                ProfileStatisticMetricItem(
                    icon = Icons.Default.People,
                    value = friendsCount,
                    label = "Zanmi",
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.weight(1f)
                )

                ProfileStatisticDivider()

                ProfileStatisticMetricItem(
                    icon = Icons.Default.Groups,
                    value = groupsCount,
                    label = "Gwoup",
                    tint = Color(0xFF6366F1),
                    modifier = Modifier.weight(1f)
                )

                ProfileStatisticDivider()

                ProfileStatisticMetricItem(
                    icon = Icons.Default.Image,
                    value = postsCount,
                    label = "Pòs",
                    tint = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f)
                )

                ProfileStatisticDivider()

                ProfileStatisticMetricItem(
                    icon = Icons.Default.Bookmark,
                    value = savedCount,
                    label = "Sove",
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.weight(1f)
                )
            } else {
                ProfileStatisticMetricItem(
                    icon = Icons.Default.People,
                    value = friendsCount,
                    label = "Aboné",
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.weight(1f)
                )

                ProfileStatisticDivider()

                ProfileStatisticMetricItem(
                    icon = Icons.Default.Groups,
                    value = followingCount,
                    label = "Ap Swiv",
                    tint = Color(0xFF6366F1),
                    modifier = Modifier.weight(1f)
                )

                ProfileStatisticDivider()

                ProfileStatisticMetricItem(
                    icon = Icons.Default.Image,
                    value = postsCount,
                    label = "Pòs",
                    tint = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileStatisticMetricItem(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color = PlaspamGlassTokens.PrimaryIndigo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp
                ),
                color = PlaspamGlassTokens.TextPrimary,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = PlaspamGlassTokens.TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileStatisticDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(PlaspamGlassTokens.CoolBorder)
    )
}

@Composable
internal fun ProfileContentTabsRow(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    isOwnProfile: Boolean = true,
    modifier: Modifier = Modifier
) {
    val tabs = if (isOwnProfile) {
        ProfileContentTab.entries
    } else {
        listOf(ProfileContentTab.POSTS, ProfileContentTab.MEDIA)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_tabs_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = selectedTabIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(42.dp)
                    .then(
                        if (isSelected) {
                            Modifier.plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 6.dp,
                                gradient = Brush.horizontalGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.PrimaryIndigo,
                                        PlaspamGlassTokens.SecondaryViolet
                                    )
                                ),
                                shadowColor = Color(0x555145E5)
                            )
                        } else {
                            Modifier.plaspam3DFrostedWhitePill(
                                cornerRadius = 50.dp,
                                elevation = 3.dp
                            )
                        }
                    )
                    .clickable { onSelectTab(index) }
                    .testTag(tab.testTag),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun ProfileMediaGridTile(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUrl = post.thumbnailUrl.ifBlank { post.mediaUrl }
    val isVideo = post.type == PostType.VIDEO

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        if (isVideo) {
            SmartVideoThumbnailImage(
                videoUrl = post.mediaUrl,
                customThumbnailUrl = post.thumbnailUrl,
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = if (isVideo) Icons.Default.PlayArrow else Icons.Default.Image,
                    contentDescription = if (isVideo) "Videyo" else "Foto",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = PlaspamFormattingUtils.formatCompactCount(post.viewsCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Renmen",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = PlaspamFormattingUtils.formatCompactCount(post.likesCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun ProfileEmptyTabState(selectedTabIndex: Int, isOwnProfile: Boolean = true) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = when (selectedTabIndex) {
                0 -> Icons.Default.GridView
                1 -> Icons.Default.Image
                else -> Icons.Default.BookmarkBorder
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = when (selectedTabIndex) {
                0 -> if (isOwnProfile) "Ou poko pibliye okenn pòs." else "Itilizatè sa a poko pibliye okenn pòs."
                1 -> if (isOwnProfile) "Ou poko gen okenn foto oswa videyo nan medya w." else "Itilizatè sa a poko gen okenn foto oswa videyo."
                else -> "Ou poko sove okenn kontni nan achiv ou."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
