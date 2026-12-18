package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.ui.components.LiveDeepViolet
import com.zoutiw.plaspam.ui.components.LiveElectricBlue
import com.zoutiw.plaspam.ui.components.LiveGlassBorder
import com.zoutiw.plaspam.ui.components.LiveGlassSurface
import com.zoutiw.plaspam.ui.components.LiveImperialGold
import com.zoutiw.plaspam.ui.components.LiveNeonPink
import com.zoutiw.plaspam.ui.components.LiveObsidianBlack
import com.zoutiw.plaspam.ui.components.formatCompactNumber

@Composable
internal fun LiveRoomCompactHeader(
    session: LiveRoomSession,
    elapsedFormatted: String,
    topSupporters: List<LiveSupporter>,
    onOpenHostProfile: () -> Unit,
    onToggleFollowHost: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onCloseRoom: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = LiveGlassSurface,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clickable { onOpenHostProfile() }
                        .testTag("live_header_host_avatar")
                ) {
                    AsyncImage(
                        model = session.host.avatarUrl,
                        contentDescription = session.host.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                    )
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier
                            .size(9.dp)
                            .align(Alignment.TopEnd)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onOpenHostProfile() }
                        .widthIn(max = 75.dp)
                        .testTag("live_header_host_username")
                ) {
                    Text(
                        text = session.host.username,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (session.host.isVerified) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Host",
                            tint = LiveElectricBlue,
                            modifier = Modifier.size(9.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(LiveNeonPink.copy(alpha = dotAlpha))
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = elapsedFormatted,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("live_header_elapsed_timer")
                    )
                }

                var isFollowingLocally by remember(session.host.id) { mutableStateOf<Boolean?>(null) }
                val isFollowing = isFollowingLocally ?: session.host.isFollowing
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFollowing) {
                                Brush.linearGradient(
                                    listOf(LiveElectricBlue.copy(alpha = 0.28f), LiveDeepViolet)
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(LiveNeonPink, Color(0xFF9C27B0))
                                )
                            }
                        )
                        .clickable {
                            isFollowingLocally = !isFollowing
                            onToggleFollowHost()
                        }
                        .semantics {
                            contentDescription = if (isFollowing) "Following Host" else "Follow Host"
                        }
                        .testTag("live_header_follow_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isFollowing) "f" else "+",
                        color = if (isFollowing) LiveElectricBlue else Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = if (isFollowing) 10.5.sp else 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-8).dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onOpenLeaderboard() }
                    .testTag("live_header_supporters_strip")
            ) {
                topSupporters.take(3).forEachIndexed { idx, sup ->
                    val ringColor = when (idx) {
                        0 -> LiveImperialGold
                        1 -> LiveElectricBlue
                        else -> LiveNeonPink
                    }
                    AsyncImage(
                        model = sup.user.avatarUrl,
                        contentDescription = sup.user.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, ringColor, CircleShape)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = LiveGlassSurface,
                border = BorderStroke(1.dp, LiveGlassBorder),
                modifier = Modifier
                    .clickable { onOpenLeaderboard() }
                    .testTag("live_header_viewer_count_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveRedEye,
                        contentDescription = null,
                        tint = LiveElectricBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = formatCompactNumber(session.viewerCount),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(LiveGlassSurface)
                    .border(1.dp, LiveGlassBorder, CircleShape)
                    .clickable { onCloseRoom() }
                    .semantics { contentDescription = "Close Live Room" }
                    .testTag("live_header_close_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun LiveCompactSubHeaderStrip(
    session: LiveRoomSession,
    isHost: Boolean,
    isHostMicEnabled: Boolean,
    isHostCameraEnabled: Boolean,
    onOpenLeaderboard: () -> Unit,
    onOpenGifts: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, LiveImperialGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .clickable { onOpenLeaderboard() }
                    .testTag("live_subheader_vip_rank_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = LiveImperialGold,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "%,d 💎".format(session.totalDiamondsEarned),
                        color = LiveImperialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                }
            }

            val progressPct = ((session.totalDiamondsEarned.toFloat() / session.roomGoalTargetCoins.coerceAtLeast(1)) * 100)
                .toInt()
                .coerceAtMost(100)
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, LiveNeonPink.copy(alpha = 0.45f)),
                modifier = Modifier.clickable { onOpenGifts() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = LiveNeonPink,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${session.roomGoalTitle} • $progressPct%",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        if (!isHost) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LiveObsidianBlack.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, LiveElectricBlue.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = session.topicTag,
                        color = LiveElectricBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
