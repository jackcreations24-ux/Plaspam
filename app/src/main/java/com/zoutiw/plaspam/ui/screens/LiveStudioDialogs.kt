package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.ui.components.LiveDeepViolet
import com.zoutiw.plaspam.ui.components.LiveElectricBlue
import com.zoutiw.plaspam.ui.components.LiveImperialGold
import com.zoutiw.plaspam.ui.components.LiveNeonPink
import com.zoutiw.plaspam.ui.components.formatCompactNumber

@Composable
internal fun LiveChatModerationDialog(
    message: LiveChatMessage,
    isHost: Boolean,
    isSelf: Boolean,
    isTargetMuted: Boolean,
    onDismiss: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onInviteCoHost: () -> Unit,
    onToggleMute: () -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF140B29),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = message.sender.avatarUrl,
                    contentDescription = message.sender.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, LiveImperialGold, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(message.sender.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("@${message.sender.username} • VIP ${message.vipLevel}", color = LiveImperialGold, fontSize = 12.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "\"${message.text}\"",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { onOpenProfile(message.sender.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveDeepViolet),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Full Profile", color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (isHost && !isSelf) {
                    Button(
                        onClick = onInviteCoHost,
                        colors = ButtonDefaults.buttonColors(containerColor = LiveElectricBlue.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, tint = LiveElectricBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Invite to Co-Host Stage", color = LiveElectricBlue, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onToggleMute,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = LiveImperialGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isTargetMuted) "Unmute User in Room" else "Mute User in Room",
                            color = LiveImperialGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (!isSelf) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReport,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = null, tint = LiveNeonPink, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Report", color = LiveNeonPink, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onBlock,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Block, contentDescription = null, tint = LiveNeonPink, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Block", color = LiveNeonPink, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        }
    )
}

@Composable
internal fun LiveHostProfileQuickDialog(
    session: LiveRoomSession,
    onDismiss: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF140B29),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = session.host.avatarUrl,
                    contentDescription = session.host.username,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("@${session.host.username}", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    if (session.host.isVerified) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = LiveElectricBlue, modifier = Modifier.size(16.dp))
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = session.host.bio.ifBlank { "Plaspam Verified Live Creator & Knowledge Host" },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(formatCompactNumber(session.host.followersCount), color = Color.White, fontWeight = FontWeight.Black)
                        Text("Followers", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(formatCompactNumber(session.totalDiamondsEarned), color = LiveImperialGold, fontWeight = FontWeight.Black)
                        Text("Diamonds", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(formatCompactNumber(session.viewerCount), color = LiveElectricBlue, fontWeight = FontWeight.Black)
                        Text("Watching", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onOpenProfile(session.host.id) },
                colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink)
            ) {
                Text("Open Creator Profile", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White)
            }
        }
    )
}

@Composable
internal fun LiveEndBroadcastConfirmDialog(
    session: LiveRoomSession,
    onDismiss: () -> Unit,
    onConfirmEnd: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF140B29),
        title = {
            Text(
                text = "End Live Broadcast?",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Text(
                text = "You currently have ${session.viewerCount} viewers and ${session.totalDiamondsEarned} diamonds earned in this live session.",
                color = Color.White.copy(alpha = 0.85f)
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmEnd,
                colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                modifier = Modifier.testTag("confirm_end_live_broadcast_button")
            ) {
                Text("End Live Now", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Broadcasting", color = LiveElectricBlue, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
internal fun LiveBroadcastSummaryDialog(
    summary: LiveRoomSession,
    onReturnToPlaspam: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onReturnToPlaspam,
        containerColor = Color(0xFF120826),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LiveImperialGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Live Broadcast Summary", color = Color.White, fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(summary.title, color = LiveElectricBlue, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Peak Viewers:", color = Color.White.copy(alpha = 0.7f))
                    Text("${summary.peakViewerCount}", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Likes:", color = Color.White.copy(alpha = 0.7f))
                    Text("%,d ❤️".format(summary.likesCount), color = LiveNeonPink, fontWeight = FontWeight.ExtraBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Diamonds Earned:", color = Color.White.copy(alpha = 0.7f))
                    Text("%,d 💎".format(summary.totalDiamondsEarned), color = LiveImperialGold, fontWeight = FontWeight.ExtraBold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onReturnToPlaspam,
                colors = ButtonDefaults.buttonColors(containerColor = LiveElectricBlue),
                modifier = Modifier.testTag("close_live_summary_button")
            ) {
                Text("Return to Plaspam", color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}
