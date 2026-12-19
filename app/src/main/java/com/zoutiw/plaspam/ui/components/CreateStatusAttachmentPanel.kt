package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.util.LocalAudioTrack

@Composable
internal fun CreateStatusAttachmentPanel(
    visible: Boolean,
    isDark: Boolean,
    selectedMode: String,
    attachmentTabIndex: Int,
    onSelectAttachmentTab: (Int) -> Unit,
    onClosePanel: () -> Unit,
    onPanelBoundsChanged: (Rect) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    smartTagFilterMode: Int,
    onSmartTagFilterModeChange: (Int) -> Unit,
    onSmartGestureHint: (String) -> Unit,
    customPickedAudioTracks: List<LocalAudioTrack>,
    deviceAudioTracks: List<LocalAudioTrack>,
    audioSearchQuery: String,
    onAudioSearchQueryChange: (String) -> Unit,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    selectedVoiceAudioUri: String?,
    playingPreviewAudioUri: String?,
    hasAudioPermission: Boolean,
    hasRequestedAudioPermission: Boolean,
    isLoadingDeviceAudio: Boolean,
    onLaunchSafAudioPicker: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onToggleTrackSelection: (LocalAudioTrack, Boolean, Boolean) -> Unit,
    onToggleAudioPreview: (String) -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        var panelDragX by remember { mutableFloatStateOf(0f) }
        var panelDragY by remember { mutableFloatStateOf(0f) }

        Surface(
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
            color = if (isDark) Color(0xFF111A2E) else Color(0xFFF1F5F9),
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(
                1.dp,
                if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords -> onPanelBoundsChanged(coords.boundsInRoot()) }
                .testTag("status_attachment_panel")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    panelDragX = 0f
                                    panelDragY = 0f
                                },
                                onDrag = { _, dragAmount ->
                                    panelDragX += dragAmount.x
                                    panelDragY += dragAmount.y
                                },
                                onDragEnd = {
                                    val absX = kotlin.math.abs(panelDragX)
                                    val absY = kotlin.math.abs(panelDragY)
                                    if (absX > 60f && absX > absY * 1.2f) {
                                        onSelectAttachmentTab(if (panelDragX < 0f) 1 else 0)
                                    } else if (panelDragY > 65f && absY > absX * 1.2f) {
                                        onClosePanel()
                                    }
                                }
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.22f)
                                else Color.Black.copy(alpha = 0.16f)
                            )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isDark) Color(0xFF0B1120).copy(alpha = 0.78f)
                                else Color.White.copy(alpha = 0.90f)
                            )
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs = listOf(
                            Triple(0, "Odyo Telefòn", Icons.Default.LibraryMusic),
                            Triple(1, "Hashtag & Mention", Icons.Default.Tag)
                        )
                        tabs.forEach { (idx, label, icon) ->
                            val isSelectedTab = attachmentTabIndex == idx
                            val tabBg by animateColorAsState(
                                targetValue = if (isSelectedTab) PlaspamIndigoPrimary else Color.Transparent,
                                animationSpec = tween(180),
                                label = "status_attach_tab_bg"
                            )
                            val tabTextColor = if (isSelectedTab) {
                                Color.White
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(tabBg)
                                    .clickable { onSelectAttachmentTab(idx) }
                                    .padding(vertical = 8.dp, horizontal = 6.dp)
                                    .testTag(
                                        if (idx == 0) "status_attachment_tab_audio"
                                        else "status_attachment_tab_tags"
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = tabTextColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelectedTab) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = tabTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (attachmentTabIndex == 0) {
                    CreateStatusAttachmentAudioTab(
                        isDark = isDark,
                        selectedMode = selectedMode,
                        customPickedAudioTracks = customPickedAudioTracks,
                        deviceAudioTracks = deviceAudioTracks,
                        audioSearchQuery = audioSearchQuery,
                        onAudioSearchQueryChange = onAudioSearchQueryChange,
                        selectedAudioTrack = selectedAudioTrack,
                        selectedAudioTrackUri = selectedAudioTrackUri,
                        selectedVoiceAudioUri = selectedVoiceAudioUri,
                        playingPreviewAudioUri = playingPreviewAudioUri,
                        hasAudioPermission = hasAudioPermission,
                        hasRequestedAudioPermission = hasRequestedAudioPermission,
                        isLoadingDeviceAudio = isLoadingDeviceAudio,
                        onLaunchSafAudioPicker = onLaunchSafAudioPicker,
                        onRefreshLibrary = onRefreshLibrary,
                        onRequestAudioPermission = onRequestAudioPermission,
                        onToggleTrackSelection = onToggleTrackSelection,
                        onToggleAudioPreview = onToggleAudioPreview
                    )
                } else {
                    CreateStatusSmartHashtagMentionTab(
                        isDark = isDark,
                        selectedMode = selectedMode,
                        content = content,
                        onContentChange = onContentChange,
                        smartTagFilterMode = smartTagFilterMode,
                        onSmartTagFilterModeChange = onSmartTagFilterModeChange,
                        onSmartGestureHint = onSmartGestureHint
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Swipe,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Jès Entelijan: Glise agoch/adwat pou chanje tèm oswa onglè • Klike deyò pou fèmen",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

