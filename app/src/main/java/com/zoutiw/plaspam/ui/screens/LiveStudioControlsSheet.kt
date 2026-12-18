package com.zoutiw.plaspam.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.ui.components.LiveDeepViolet
import com.zoutiw.plaspam.ui.components.LiveElectricBlue
import com.zoutiw.plaspam.ui.components.LiveImperialGold
import com.zoutiw.plaspam.ui.components.LiveNeonPink

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LiveStudioControlsAndSettingsSheet(
    session: LiveRoomSession,
    isHost: Boolean,
    isHostMicEnabled: Boolean,
    isHostCameraEnabled: Boolean,
    isFrontCamera: Boolean,
    onToggleHostMic: () -> Unit,
    onToggleHostCamera: () -> Unit,
    onFlipCamera: () -> Unit,
    onSelectEffect: (LiveStreamEffect) -> Unit,
    onToggleSlowMode: (Boolean) -> Unit,
    onToggleGiftSound: (Boolean) -> Unit,
    onToggleAllowGuests: (Boolean) -> Unit,
    onReportRoom: () -> Unit,
    onRequestEndOrLeave: () -> Unit,
    onOpenOrganizerStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF50B061A)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("live_more_controls_sheet")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = LiveElectricBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isHost) "Host Broadcast Studio & Moderation" else "Live Room Controls & Audio",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isHost) {
                Text(
                    text = "Camera & Microphone Controls",
                    color = LiveImperialGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleHostMic,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHostMicEnabled) LiveDeepViolet else LiveNeonPink
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("host_toggle_mic_button")
                    ) {
                        Icon(
                            imageVector = if (isHostMicEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHostMicEnabled) "Mic On" else "Muted", color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onToggleHostCamera,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHostCameraEnabled) LiveDeepViolet else LiveNeonPink
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("host_toggle_camera_button")
                    ) {
                        Icon(
                            imageVector = if (isHostCameraEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHostCameraEnabled) "Cam On" else "Cam Off", color = Color.White, fontSize = 12.sp)
                    }

                    Button(
                        onClick = onFlipCamera,
                        colors = ButtonDefaults.buttonColors(containerColor = LiveDeepViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("host_flip_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cameraswitch,
                            contentDescription = null,
                            tint = LiveElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isFrontCamera) "Front" else "Rear", color = Color.White, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                text = "Live Studio Lighting & Color Effects",
                color = LiveElectricBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LiveStreamEffect.entries) { effect ->
                    val selected = session.activeEffect == effect
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) LiveNeonPink else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) LiveImperialGold else Color.White.copy(alpha = 0.14f)
                        ),
                        modifier = Modifier
                            .clickable { onSelectEffect(effect) }
                            .testTag("live_effect_chip_${effect.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(effect.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(effect.description, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("3D Gift Sound & Haptics", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text("Play dimensional audio cues on luxury gifts", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
                Switch(
                    checked = session.isGiftSoundEnabled,
                    onCheckedChange = onToggleGiftSound,
                    colors = SwitchDefaults.colors(checkedThumbColor = LiveElectricBlue)
                )
            }

            if (isHost) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Allow Multi-Guest Co-Host Requests", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Let viewers apply to join your live video stage", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                    Switch(
                        checked = session.allowGuestRequests,
                        onCheckedChange = onToggleAllowGuests,
                        colors = SwitchDefaults.colors(checkedThumbColor = LiveElectricBlue)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Chat Slow Mode Protection", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Prevent spam in high-traffic broadcasts", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    }
                    Switch(
                        checked = session.isSlowModeEnabled,
                        onCheckedChange = onToggleSlowMode,
                        colors = SwitchDefaults.colors(checkedThumbColor = LiveElectricBlue)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onOpenOrganizerStudio,
                colors = ButtonDefaults.buttonColors(containerColor = LiveImperialGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("open_organizer_studio_btn")
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Estidyo Oganizatè: Rezilta Match & Klasman", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isHost) {
                    OutlinedButton(
                        onClick = onReportRoom,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("live_report_room_button")
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = null, tint = LiveImperialGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Report Room", color = LiveImperialGold, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onRequestEndOrLeave,
                    colors = ButtonDefaults.buttonColors(containerColor = LiveNeonPink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("live_sheet_end_or_leave_button")
                ) {
                    Text(
                        text = if (isHost) "End Live Broadcast" else "Leave Live Room",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
