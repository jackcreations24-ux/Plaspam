package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

/**
 * Header of the Post Card
 */
@Composable
fun PostHeader(
    post: Post,
    currentUserId: String = "",
    onOpenAuthorProfile: (String) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onEditPost: ((Post) -> Unit)?,
    onDeletePost: ((Post) -> Unit)?,
    onReportPost: ((Post) -> Unit)?
) {
    var isMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User Profile Picture with subtle 3D glossy ring
        AsyncImage(
            model = post.author.avatarUrl,
            contentDescription = "Avatar ${post.author.name}",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFC7D2FE), Color(0xFFE9D5FF))
                    ),
                    shape = CircleShape
                )
                .clickable { onOpenAuthorProfile(post.author.id) }
        )

        Spacer(modifier = Modifier.width(10.dp))

        // Author Name, Verified Badge, Timestamp & Visibility Globe
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onOpenAuthorProfile(post.author.id) }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = post.author.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (post.author.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verifye",
                        tint = Color(0xFF1877F2),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(1.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Post Relative Timestamp (e.g. "2h", "15m", "1j")
                Text(
                    text = formatRelativeTimestamp(post.timestamp),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = " • ",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Subtle Eye Icon + View Counter next to Timestamp
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("post_header_views_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Kantite moun ki wè pòs la",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier.size(11.5.dp)
                    )
                    Spacer(modifier = Modifier.width(2.5.dp))
                    Text(
                        text = formatCount(post.viewsCount),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = " • ",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Post Visibility Indicator: Public (Globe)
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = "Piblik",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.size(11.dp)
                )

                Spacer(modifier = Modifier.width(2.dp))

                Text(
                    text = "Piblik",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (post.author.id.isNotBlank() && post.author.id != currentUserId) {
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (post.author.isFollowing) "Unfollow" else "Follow",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (post.author.isFollowing) {
                            Color(0xFF059669)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        maxLines = 1,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onFollowAuthor(post.author.id, post.author.isFollowing) }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("post_follow_inline_${post.id}")
                    )
                }
            }
        }

        // Three-dot Options Menu (3D Glassmorphism Orb + Translucent Glass Popup Menu)
        Box {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .plaspam3DGlassOrb(
                        elevation = 3.dp,
                        isActive = isMenuExpanded
                    )
                    .clickable { isMenuExpanded = true }
                    .testTag("post_menu_btn_${post.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreHoriz,
                    contentDescription = "Opsyon",
                    tint = if (isMenuExpanded) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            PostHeaderOverflowMenu(
                post = post,
                expanded = isMenuExpanded,
                onDismiss = { isMenuExpanded = false },
                onSave = onSave,
                onShare = onShare,
                onEditPost = onEditPost,
                onDeletePost = onDeletePost,
                onReportPost = onReportPost
            )
        }
    }
}
