package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.User

@Composable
fun LiveMultiGuestStageColumn(
    guests: List<LiveGuestParticipant>,
    isHostOrModerator: Boolean,
    currentUserId: String,
    onToggleGuestMic: (String) -> Unit,
    onToggleGuestCamera: (String) -> Unit,
    onRemoveGuest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (guests.isEmpty()) return

    Column(
        modifier = modifier
            .width(96.dp)
            .testTag("live_multi_guest_tiles_column"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        guests.forEach { guest ->
            val canControl = isHostOrModerator || guest.user.id == currentUserId
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LiveObsidianBlack.copy(alpha = 0.82f),
                border = BorderStroke(
                    width = if (guest.isSpeaking && !guest.isMicMuted) 1.5.dp else 1.dp,
                    color = if (guest.isSpeaking && !guest.isMicMuted) LiveElectricBlue else Color.White.copy(alpha = 0.22f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .testTag("live_guest_tile_${guest.user.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!guest.isCameraOff) {
                        AsyncImage(
                            model = guest.user.avatarUrl,
                            contentDescription = guest.user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                    )
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(LiveDeepViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = guest.user.avatarUrl,
                                contentDescription = guest.user.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    if (isHostOrModerator) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .clickable { onRemoveGuest(guest.user.id) }
                                .testTag("remove_guest_${guest.user.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove Guest",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(6.dp)
                    ) {
                        Text(
                            text = guest.user.username,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (canControl) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .clickable { onToggleGuestMic(guest.user.id) }
                                        .testTag("toggle_guest_mic_${guest.user.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (guest.isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                        contentDescription = "Toggle Guest Mic",
                                        tint = if (guest.isMicMuted) LiveNeonPink else LiveElectricBlue,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.55f))
                                        .clickable { onToggleGuestCamera(guest.user.id) }
                                        .testTag("toggle_guest_cam_${guest.user.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (guest.isCameraOff) Icons.Default.VideocamOff else Icons.Default.Videocam,
                                        contentDescription = "Toggle Guest Camera",
                                        tint = if (guest.isCameraOff) LiveNeonPink else Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CoHostContenderStageCard(
    contender: User,
    roleBadge: String,
    totalScore: Int,
    giftScore: Int,
    judgeScoreSum: Int,
    maxJudgeScore: Int,
    accentColor: Color,
    isLeading: Boolean,
    onSendGiftClick: () -> Unit,
    giftButtonTestTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LiveObsidianBlack,
        border = BorderStroke(
            width = if (isLeading) 2.dp else 1.dp,
            color = accentColor
        ),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = contender.avatarUrl,
                contentDescription = contender.username,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.88f)
                ) {
                    Text(
                        text = roleBadge,
                        color = Color.Black,
                        fontWeight = FontWeight.Black,
                        fontSize = 8.5.sp,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                    )
                }

                if (isLeading) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = LiveImperialGold.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "👑 #1",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "@${contender.username}",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$totalScore PTS",
                        color = accentColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎁$giftScore • ⚖️$judgeScoreSum/$maxJudgeScore",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor,
                        modifier = Modifier
                            .clickable { onSendGiftClick() }
                            .testTag(giftButtonTestTag)
                    ) {
                        Text(
                            text = "+ Kado",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 8.5.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
