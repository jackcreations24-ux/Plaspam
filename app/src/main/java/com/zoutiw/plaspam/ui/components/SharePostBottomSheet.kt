package com.zoutiw.plaspam.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.util.PlaspamShareLinks

/**
 * Premium 3D Glassmorphism Share Bottom Sheet
 * - Strict white surface (#FFFFFF) with translucent frosted glass cards and 3D glossy orbs
 * - Multi-selection of up to 25 contacts for internal sharing
 * - 3D Arrow SVG / Canvas icon for external share
 * - Realistic 3D glass action orbs with specular top rims
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharePostBottomSheet(
    post: Post,
    conversations: List<Conversation>,
    onSendToChat: (conversationId: String, text: String) -> Unit,
    onNavigateToChat: (conversationId: String) -> Unit,
    onShareToStatus: ((title: String, content: String) -> Unit)? = null,
    onReportContent: ((reason: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val shortShareLink = remember(post.id) { PlaspamShareLinks.shortPostUrl(post.id) }
    val shareLink = remember(post.id) { PlaspamShareLinks.officialPostUrl(post.id) }
    val shareText = remember(post) { PlaspamShareLinks.buildPostShareText(post) }

    var selectedContactIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var selectedReportReason by remember { mutableStateOf("Kontni ki pa apwopriye") }
    val reportReasons = remember {
        listOf(
            "Kontni ki pa apwopriye",
            "Spam oswa Fwod",
            "Diskou rayisman oswa arasman",
            "Enfòmasyon ki pa vre"
        )
    }

    val allContacts = remember(conversations) {
        val list = mutableListOf<ShareContactItem>()
        conversations.forEach { conv ->
            if (list.none { it.id == conv.id || it.name == conv.participant.name }) {
                list.add(
                    ShareContactItem(
                        id = conv.id,
                        name = conv.participant.name.ifBlank { conv.participant.username.ifBlank { "Kontak" } },
                        username = conv.participant.username,
                        avatarUrl = conv.participant.avatarUrl,
                        conversationId = conv.id
                    )
                )
            }
        }
        list.distinctBy { it.id }.take(25)
    }

    val isDark = LocalIsDarkTheme.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = PlaspamGlassTokens.SheetSurface,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF334155), Color(0xFF818CF8), Color(0xFF334155))
                            } else {
                                listOf(Color(0xFFCBD5E1), Color(0xFFA5B4FC), Color(0xFFCBD5E1))
                            }
                        )
                    )
            )
        },
        modifier = Modifier.testTag("share_post_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PlaspamGlassTokens.PrimaryBackground)
                .padding(top = 4.dp, bottom = 22.dp)
                .testTag("share_post_bottom_sheet_content"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 9.dp,
                                elevation = 3.dp,
                                gradient = PlaspamGlassTokens.BrandVioletGradient
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = when {
                            showQrDialog -> "Kòd QR Pataje"
                            showReportDialog -> "Rapòte Kontni"
                            else -> "Pataje"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .plaspam3DGlassOrb(elevation = 3.dp)
                        .clickable {
                            when {
                                showQrDialog -> showQrDialog = false
                                showReportDialog -> showReportDialog = false
                                else -> onDismiss()
                            }
                        }
                        .testTag("share_sheet_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (showReportDialog) {
                ShareReportInlineView(
                    reportReasons = reportReasons,
                    selectedReportReason = selectedReportReason,
                    isDark = isDark,
                    context = context,
                    onSelectReason = { selectedReportReason = it },
                    onReportContent = onReportContent,
                    onDone = {
                        showReportDialog = false
                        onDismiss()
                    }
                )
            } else if (showQrDialog) {
                ShareQrInlineView(
                    post = post,
                    shortShareLink = shortShareLink,
                    shareLink = shareLink,
                    context = context,
                    onCloseQr = { showQrDialog = false }
                )
            } else {
                SharePostPreviewAndLinkCards(
                    post = post,
                    shortShareLink = shortShareLink,
                    shareLink = shareLink,
                    isDark = isDark,
                    context = context
                )

                SharePostContactsSelector(
                    allContacts = allContacts,
                    selectedContactIds = selectedContactIds,
                    isDark = isDark,
                    context = context,
                    shareText = shareText,
                    onToggleContact = { contactId ->
                        if (selectedContactIds.contains(contactId)) {
                            selectedContactIds = selectedContactIds - contactId
                        } else if (selectedContactIds.size < 25) {
                            selectedContactIds = selectedContactIds + contactId
                        } else {
                            Toast.makeText(context, "Ou ka seleksyone jiska 25 kontak sèlman", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSendToChat = onSendToChat,
                    onDismiss = onDismiss
                )

                Text(
                    text = "Aksyon & Pataje Deyò",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 2.dp)
                )

                SharePostQuickActionsRow(
                    post = post,
                    shortShareLink = shortShareLink,
                    shareLink = shareLink,
                    shareText = shareText,
                    isDark = isDark,
                    context = context,
                    onShareToStatus = onShareToStatus,
                    onShowReportDialog = { showReportDialog = true },
                    onShowQrDialog = { showQrDialog = true },
                    onDismiss = onDismiss
                )
            }
        }
    }
}
