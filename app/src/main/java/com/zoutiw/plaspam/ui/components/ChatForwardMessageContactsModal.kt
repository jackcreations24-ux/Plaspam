package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatForwardMessageContactsModal(
    messageToForward: Message,
    selectedMessagesCount: Int = 1,
    sourceBgSpec: String,
    contacts: List<User>,
    conversations: List<Conversation>,
    cleanMessagePreview: String,
    onDismiss: () -> Unit,
    onForwardToUsers: (selectedUsers: List<User>, openChatAfterSend: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    val selectedUserIds = remember { mutableStateListOf<String>() }

    val sourcePreset = remember(sourceBgSpec) {
        resolveChatBackgroundPreset(sourceBgSpec)
    }

    val allAvailableUsers = remember(contacts, conversations) {
        val fromConvs = conversations.filter { !it.isGroup }.map { it.participant }
        (contacts + fromConvs).distinctBy { it.id }
    }

    val filteredUsers = remember(allAvailableUsers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allAvailableUsers
        } else {
            allAvailableUsers.filter { user ->
                user.name.contains(q, ignoreCase = true) ||
                    user.username.contains(q, ignoreCase = true) ||
                    user.bio.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(PlaspamGlassTokens.SheetDragHandle)
            )
        },
        modifier = Modifier.testTag("chat_forward_contacts_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp, isActive = true),
                        contentAlignment = Alignment.Center
                    ) {
                        CurvedTurnArrowIcon(
                            turnLeft = false,
                            tint = sourcePreset.accentColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (selectedMessagesCount > 1) {
                                "Pataje $selectedMessagesCount Mesaj nan Lis Kontak"
                            } else {
                                "Pataje nan Lis Kontak Jeneral"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = "Konsève estil tèks, medya ak tèm (${sourcePreset.label})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .plaspam3DGlassOrb(elevation = 2.dp)
                        .testTag("chat_forward_modal_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            ChatForwardMessagePreviewCard(
                messageToForward = messageToForward,
                sourcePreset = sourcePreset,
                cleanMessagePreview = cleanMessagePreview
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PlaspamGlassTokens.SubtleIceSurface)
                    .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Chèche kontak",
                    tint = sourcePreset.accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Chèche yon kontak nan lis jeneral la...",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.75f)
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PlaspamGlassTokens.TextPrimary
                        ),
                        cursorBrush = SolidColor(sourcePreset.accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_forward_contact_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Efase",
                        tint = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 320.dp)
                    .testTag("chat_forward_contacts_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(filteredUsers, key = { it.id }) { user ->
                    val isSelected = selectedUserIds.contains(user.id)
                    ChatForwardContactRow(
                        user = user,
                        isSelected = isSelected,
                        sourcePreset = sourcePreset,
                        onToggleSelect = {
                            if (isSelected) selectedUserIds.remove(user.id) else selectedUserIds.add(user.id)
                        }
                    )
                }
            }

            val selectedUsers = remember(selectedUserIds.size, allAvailableUsers) {
                allAvailableUsers.filter { it.id in selectedUserIds }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 18.dp,
                            elevation = if (selectedUsers.isNotEmpty()) 6.dp else 1.dp,
                            gradient = if (selectedUsers.isNotEmpty()) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        sourcePreset.accentColor,
                                        PlaspamGlassTokens.PrimaryIndigo
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFCBD5E1),
                                        Color(0xFF94A3B8)
                                    )
                                )
                            }
                        )
                        .clickable(enabled = selectedUsers.isNotEmpty()) {
                            onForwardToUsers(selectedUsers, true)
                        }
                        .testTag("chat_forward_confirm_send_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = if (selectedUsers.isEmpty()) {
                                "Chwazi yon kontak pou pataje"
                            } else {
                                "Pataje bay (${selectedUsers.size}) kontak"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
