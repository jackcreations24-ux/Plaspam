package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.User

// ==================== 7. MULTI-GUEST CO-HOST MANAGEMENT SHEET ====================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveGuestManagementBottomSheet(
    guests: List<LiveGuestParticipant>,
    invitations: List<LiveGuestInvitation>,
    supporters: List<LiveSupporter>,
    isHost: Boolean,
    allowGuestRequests: Boolean,
    onAcceptInvitation: (String) -> Unit,
    onRejectInvitation: (String) -> Unit,
    onInviteUser: (User) -> Unit,
    onRequestToJoinStage: () -> Unit,
    onToggleGuestMic: (String) -> Unit,
    onRemoveGuest: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF40B061A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .testTag("live_guests_bottom_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GroupAdd,
                        contentDescription = null,
                        tint = LiveElectricBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Multi-Guest Stage (${guests.size}/4)",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = if (isHost) "Manage co-hosts, mics & stage requests" else "Join live video stage with the host",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 12.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isHost && allowGuestRequests) {
                Button(
                    onClick = {
                        onRequestToJoinStage()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("live_request_cohost_button")
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Request to Join Live Stage", fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = "Active Co-Hosts (${guests.size})",
                color = LiveElectricBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (guests.isEmpty()) {
                Text(
                    text = "No active guests on stage yet.",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 12.sp
                )
            } else {
                guests.forEach { guest ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = guest.user.avatarUrl,
                            contentDescription = guest.user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(guest.user.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                text = if (guest.isMicMuted) "Mic Muted" else "Live Audio Active",
                                color = if (guest.isMicMuted) LiveNeonPink else LiveElectricBlue,
                                fontSize = 11.sp
                            )
                        }
                        if (isHost) {
                            IconButton(onClick = { onToggleGuestMic(guest.user.id) }) {
                                Icon(
                                    imageVector = if (guest.isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                    contentDescription = "Toggle Mic",
                                    tint = if (guest.isMicMuted) LiveNeonPink else LiveElectricBlue
                                )
                            }
                            IconButton(onClick = { onRemoveGuest(guest.user.id) }) {
                                Icon(
                                    imageVector = Icons.Default.PersonRemove,
                                    contentDescription = "Remove Guest",
                                    tint = LiveNeonPink
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Pending Stage Invitations (${invitations.size})",
                color = LiveImperialGold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            invitations.forEach { inv ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = inv.targetUser.avatarUrl,
                            contentDescription = inv.targetUser.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.targetUser.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = if (inv.invitedByHost) "Invited by Host" else "Requested to co-host",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = { onAcceptInvitation(inv.id) },
                            modifier = Modifier.testTag("accept_guest_invite_${inv.id}")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Accept", tint = Color(0xFF00E676))
                        }
                        IconButton(
                            onClick = { onRejectInvitation(inv.id) },
                            modifier = Modifier.testTag("reject_guest_invite_${inv.id}")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Reject", tint = LiveNeonPink)
                        }
                    }
                }
            }

            if (isHost && supporters.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Quick Invite Viewers to Stage",
                    color = Color.White.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(supporters, key = { "inv_cand_${it.user.id}" }) { sup ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, LiveElectricBlue.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .clickable { onInviteUser(sup.user) }
                                .testTag("invite_viewer_chip_${sup.user.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = LiveElectricBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(sup.user.username, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
