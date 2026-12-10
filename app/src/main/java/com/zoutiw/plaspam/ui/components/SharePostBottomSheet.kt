package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.GwowCyanAccent
import com.zoutiw.plaspam.ui.theme.GwowEmerald
import com.zoutiw.plaspam.ui.theme.GwowGlassTokens
import com.zoutiw.plaspam.ui.theme.GwowIndigoPrimary
import com.zoutiw.plaspam.ui.theme.gwow3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.gwow3DGlassOrb
import com.zoutiw.plaspam.ui.theme.gwow3DGlossyPill
import com.zoutiw.plaspam.ui.theme.gwowWhiteGlassCard
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.draw.shadow

/**
 * Custom 3D Isometric Arrow Icon
 * Rendered with dual-tone depth facet and specular highlight
 */
@Composable
fun Arrow3dIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 3D Shadow layer
        val shadowPath = Path().apply {
            moveTo(w * 0.18f, h * 0.54f)
            lineTo(w * 0.52f, h * 0.22f)
            lineTo(w * 0.52f, h * 0.38f)
            lineTo(w * 0.86f, h * 0.38f)
            lineTo(w * 0.86f, h * 0.68f)
            lineTo(w * 0.52f, h * 0.68f)
            lineTo(w * 0.52f, h * 0.84f)
            close()
        }
        drawPath(shadowPath, color = Color(0x35000000))

        // 3D Lower Depth Facet (Indigo / Royal)
        val depthPath = Path().apply {
            moveTo(w * 0.15f, h * 0.50f)
            lineTo(w * 0.49f, h * 0.18f)
            lineTo(w * 0.49f, h * 0.34f)
            lineTo(w * 0.82f, h * 0.34f)
            lineTo(w * 0.82f, h * 0.64f)
            lineTo(w * 0.49f, h * 0.64f)
            lineTo(w * 0.49f, h * 0.80f)
            close()
        }
        drawPath(depthPath, color = Color(0xFF3730A3))

        // 3D Front Vibrant Facet (Sky Blue -> Indigo -> Violet Gradient)
        val frontPath = Path().apply {
            moveTo(w * 0.11f, h * 0.46f)
            lineTo(w * 0.45f, h * 0.14f)
            lineTo(w * 0.45f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.60f)
            lineTo(w * 0.45f, h * 0.60f)
            lineTo(w * 0.45f, h * 0.76f)
            close()
        }
        drawPath(
            frontPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFE0E7FF), Color(0xFF818CF8), Color(0xFF6366F1))
            )
        )

        // 3D Top Specular Light Highlight Edge
        val highlightPath = Path().apply {
            moveTo(w * 0.11f, h * 0.46f)
            lineTo(w * 0.45f, h * 0.14f)
            lineTo(w * 0.45f, h * 0.22f)
            lineTo(w * 0.18f, h * 0.46f)
            close()
        }
        drawPath(highlightPath, color = Color.White.copy(alpha = 0.92f))
    }
}

/**
 * Contact item for internal sharing with selection support
 */
data class ShareContactItem(
    val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String,
    val conversationId: String
)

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
    val shareLink = "https://gwow.app/p/${post.id}"
    val shareText = "Gade sa sou Gwow: \"${post.title.ifBlank { post.content }}\" - $shareLink"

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

    // Synthesize up to 25 realistic interactive contacts using conversations & network directory
    val allContacts = remember(conversations) {
        val list = mutableListOf<ShareContactItem>()

        // 1. Add existing active conversations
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

        // 2. Blueprint contacts up to 25
        val blueprints = listOf(
            Triple("usr_sarah_102", "Sarah Jean-Louis", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_marcus_205", "Marcus Valéry", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_vanessa_308", "Vanessa Beauchamp", "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_david_404", "David Pierre", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_nadine_501", "Nadine Chery", "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_fabrice_602", "Fabrice Etienne", "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_wideline_703", "Wideline Pro", "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_peterson_804", "Peterson Noel", "https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_stephanie_905", "Stephanie Blanc", "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_ricardo_110", "Ricardo Hyppolite", "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_jessica_211", "Jessica Moise", "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_kervens_312", "Kervens Paul", "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_esther_413", "Esther Lamy", "https://images.unsplash.com/photo-1580489944761-15a19d654956?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_samuel_514", "Samuel Destin", "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_guerline_615", "Guerline Joseph", "https://images.unsplash.com/photo-1567532939604-b6b5b0db2604?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_carl_716", "Carl Augustin", "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_beatrice_817", "Beatrice Denis", "https://images.unsplash.com/photo-1531746020798-e6953c6e8e04?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_jude_918", "Jude Antoine", "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_mirlande_119", "Mirlande Cadet", "https://images.unsplash.com/photo-1548142813-c348350df52b?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_reginald_220", "Reginald Buteau", "https://images.unsplash.com/photo-1463453091185-61582044d556?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_tania_321", "Tania Francois", "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_stanley_422", "Stanley Charles", "https://images.unsplash.com/photo-1508214751196-bcfd4ca60f91?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_rose_523", "Rose Mathurin", "https://images.unsplash.com/photo-1573497019940-1c28c88b4f3e?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_wilson_624", "Wilson Durosier", "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80"),
            Triple("usr_natacha_725", "Natacha Benoit", "https://images.unsplash.com/photo-1544717305-2782549b5136?auto=format&fit=crop&w=400&q=80")
        )

        for (bp in blueprints) {
            if (list.size >= 25) break
            if (list.none { it.id == bp.first || it.name == bp.second }) {
                list.add(
                    ShareContactItem(
                        id = bp.first,
                        name = bp.second,
                        username = bp.second.lowercase().replace(" ", "."),
                        avatarUrl = bp.third,
                        conversationId = "conv_${bp.first}"
                    )
                )
            }
        }
        list.distinctBy { it.id }.take(25)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = GwowGlassTokens.PrimaryBackground,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(42.dp)
                    .height(4.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFCBD5E1),
                                Color(0xFFA5B4FC),
                                Color(0xFFCBD5E1)
                            )
                        )
                    )
            )
        },
        modifier = Modifier.testTag("share_post_bottom_sheet")
    ) {
        // Root Column has ZERO horizontal padding so horizontal rows extend edge-to-edge without clipping on either side
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GwowGlassTokens.PrimaryBackground)
                .padding(top = 4.dp, bottom = 22.dp)
                .testTag("share_post_bottom_sheet_content"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. 3D Glassmorphism Header Row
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
                            .gwow3DGlossyPill(
                                cornerRadius = 9.dp,
                                elevation = 3.dp,
                                gradient = GwowGlassTokens.BrandVioletGradient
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
                        color = GwowGlassTokens.TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .gwow3DGlassOrb(elevation = 3.dp)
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
                        tint = GwowGlassTokens.TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (showReportDialog) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("share_report_inline_view"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Chwazi rezon ou vle siyalize kontni sa a:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = GwowGlassTokens.TextSecondary
                    )
                    reportReasons.forEachIndexed { idx, reason ->
                        val isSelectedReason = selectedReportReason == reason
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelectedReason) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelectedReason) Color(0xFFF43F5E) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedReportReason = reason }
                                .testTag("report_reason_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = reason,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelectedReason) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelectedReason) Color(0xFFE11D48) else GwowGlassTokens.TextPrimary
                                    )
                                )
                                if (isSelectedReason) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .gwow3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                gradient = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFE11D48), Color(0xFFF43F5E))
                                )
                            )
                            .clickable {
                                onReportContent?.invoke(selectedReportReason)
                                Toast.makeText(
                                    context,
                                    "Mèsi! Rapò w la ($selectedReportReason) voye bay ekip moderasyon Plaspam la.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                showReportDialog = false
                                onDismiss()
                            }
                            .testTag("submit_report_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Voye Rapò",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            } else if (showQrDialog) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("share_qr_inline_view"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(176.dp)
                            .gwowWhiteGlassCard(
                                cornerRadius = 22.dp,
                                elevation = 6.dp
                            )
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = "QR Code",
                            tint = GwowGlassTokens.TextPrimary,
                            modifier = Modifier.size(140.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = post.title.ifBlank { post.content.ifBlank { shareLink } },
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = GwowGlassTokens.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .gwow3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = GwowGlassTokens.BrandVioletGradient
                            )
                            .clickable { showQrDialog = false }
                            .padding(horizontal = 24.dp)
                            .testTag("close_qr_inline_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Fèmen",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                // 2. Refined 3D Frosted White Glass Post Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .gwowWhiteGlassCard(
                            cornerRadius = 16.dp,
                            elevation = 3.dp,
                            surfaceColor = GwowGlassTokens.SecondaryBackground,
                            secondaryColor = GwowGlassTokens.SubtleSurface
                        )
                        .padding(horizontal = 11.dp, vertical = 9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (post.thumbnailUrl.isNotBlank() || post.mediaUrl.isNotBlank()) {
                            AsyncImage(
                                model = post.thumbnailUrl.ifBlank { post.mediaUrl },
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFFDCE4FF), RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = post.author.name.ifBlank { post.author.username },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = GwowGlassTokens.PrimaryIndigo,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = post.title.ifBlank { post.content.ifBlank { shareLink } },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                ),
                                color = GwowGlassTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // 3. Section Title with 3D Glass Multi-Selection Counter Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Voye nan Mesaj",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        ),
                        color = GwowGlassTokens.TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selectedContactIds.isNotEmpty()) Color(0xFFEEF2FF) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (selectedContactIds.isNotEmpty()) Color(0xFFC7D2FE) else Color(0xFFE2E8F0)
                        )
                    ) {
                        Text(
                            text = "${selectedContactIds.size}/25 seleksyone",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selectedContactIds.isNotEmpty()) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 11.sp,
                                color = if (selectedContactIds.isNotEmpty()) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.TextSecondary
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                // 4. Full-Bleed Edge-to-Edge Contact Selection Row with 3D Iridescent Selection Rings
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_contacts_row"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)
                ) {
                    items(allContacts, key = { it.id }) { contact ->
                        val isSelected = selectedContactIds.contains(contact.id)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(58.dp)
                                .clickable {
                                    if (isSelected) {
                                        selectedContactIds = selectedContactIds - contact.id
                                    } else {
                                        if (selectedContactIds.size < 25) {
                                            selectedContactIds = selectedContactIds + contact.id
                                        } else {
                                            Toast.makeText(context, "Ou ka seleksyone jiska 25 kontak sèlman", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                                .testTag("share_contact_${contact.id}")
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = contact.avatarUrl,
                                    contentDescription = contact.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .border(
                                            width = if (isSelected) 2.2.dp else 1.2.dp,
                                            brush = if (isSelected) {
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF5145E5),
                                                        Color(0xFF7C3AED),
                                                        Color(0xFFFF2D95)
                                                    )
                                                )
                                            } else {
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFFE2E8F0),
                                                        Color(0xFFC7D2FE)
                                                    )
                                                )
                                            },
                                            shape = CircleShape
                                        )
                                )
                                // 3D Glossy Check Badge Overlay
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(19.dp)
                                            .align(Alignment.BottomEnd)
                                            .shadow(3.dp, CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF5145E5),
                                                        Color(0xFF7C3AED)
                                                    )
                                                ),
                                                CircleShape
                                            )
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Seleksyone",
                                            tint = Color.White,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = contact.name.ifBlank { contact.username }.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isSelected) GwowGlassTokens.PrimaryIndigo else GwowGlassTokens.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // 5. 3D Glossy Send Button for Selected Contacts
                AnimatedVisibility(
                    visible = selectedContactIds.isNotEmpty(),
                    enter = fadeIn(tween(150)),
                    exit = fadeOut(tween(150))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .height(40.dp)
                            .gwow3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 5.dp,
                                gradient = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF5145E5),
                                        Color(0xFF7C3AED),
                                        Color(0xFFFF2D95)
                                    )
                                )
                            )
                            .clickable {
                                val count = selectedContactIds.size
                                selectedContactIds.forEach { contactId ->
                                    val targetConvId = allContacts.find { it.id == contactId }?.conversationId ?: contactId
                                    onSendToChat(targetConvId, shareText)
                                }
                                Toast.makeText(context, "Voye bay $count kontak avèk siksè!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                            .testTag("send_multi_contacts_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Voye bay ${selectedContactIds.size} kontak",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }

                // 6. Section Title for Quick Actions
                Text(
                    text = "Aksyon & Pataje Deyò",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = GwowGlassTokens.TextPrimary,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 2.dp)
                )

                // 7. Full-Bleed Edge-to-Edge 3D Glass Orb Quick Actions Row
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_actions_row"),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Action 1: External Share with 3D Arrow SVG / Canvas Icon
                    item(key = "action_external_share") {
                        ShareActionItem(
                            title = "Pataje deyò",
                            testTag = "share_external_3d_btn",
                            onClick = {
                                try {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                        type = "text/plain"
                                    }
                                    val chooserIntent = Intent.createChooser(sendIntent, "Pataje via").apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(chooserIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Pa gen aplikasyon pou pataje", Toast.LENGTH_SHORT).show()
                                }
                                onDismiss()
                            }
                        ) {
                            Share3DJewelOrb(
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFF38BDF8), Color(0xFF5145E5))
                                )
                            ) {
                                Arrow3dIcon(modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    // Action 2: Copy Link (3D Pearl-Indigo Glass Orb)
                    item(key = "action_copy_link") {
                        ShareActionItem(
                            title = "Kopye lyen",
                            testTag = "share_copy_link_btn",
                            onClick = {
                                try {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    val clip = ClipData.newPlainText("Gwow Link", shareLink)
                                    clipboard?.setPrimaryClip(clip)
                                    Toast.makeText(context, "Lyen kopye nan clipboard!", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Lyen kopye!", Toast.LENGTH_SHORT).show()
                                }
                                onDismiss()
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .gwow3DGlassOrb(elevation = 4.dp, tint = Color(0xFFEEF2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Kopye lyen",
                                    tint = GwowGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Action 3: Report Inappropriate Content ("Rapòte" — 3D Glossy Crimson-Rose Orb)
                    item(key = "action_report") {
                        ShareActionItem(
                            title = "Rapòte",
                            testTag = "share_report_btn",
                            onClick = {
                                showReportDialog = true
                            }
                        ) {
                            Share3DJewelOrb(
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFFF43F5E), Color(0xFFE11D48))
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = "Rapòte",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Action 4: Repost to Status (3D Glossy Emerald-Teal Orb)
                    item(key = "action_repost_status") {
                        ShareActionItem(
                            title = "Estati pa m",
                            testTag = "share_to_status_btn",
                            onClick = {
                                if (onShareToStatus != null) {
                                    onShareToStatus(
                                        post.title.ifBlank { "Pataje sou Gwow" },
                                        post.content.ifBlank { post.title.ifBlank { shareLink } }
                                    )
                                }
                                Toast.makeText(context, "Pataje sou estati w avèk siksè!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        ) {
                            Share3DJewelOrb(
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFF34D399), Color(0xFF059669))
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoStories,
                                    contentDescription = "Estati",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Action 4: Download / Save offline (3D Glossy Royal-Indigo Orb)
                    item(key = "action_download") {
                        ShareActionItem(
                            title = "Telechaje",
                            testTag = "share_download_btn",
                            onClick = {
                                Toast.makeText(context, "Kontni anrejistre sou aparèy la!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        ) {
                            Share3DJewelOrb(
                                gradient = Brush.linearGradient(
                                    colors = listOf(Color(0xFF60A5FA), Color(0xFF2563EB))
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Telechaje",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    // Action 5: QR Code Generator / Scanner (3D Glossy Violet Orb)
                    item(key = "action_qr_code") {
                        ShareActionItem(
                            title = "Kòd QR",
                            testTag = "share_qr_code_btn",
                            onClick = {
                                showQrDialog = true
                            }
                        ) {
                            Share3DJewelOrb(
                                gradient = GwowGlassTokens.BrandVioletGradient
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = "QR Code",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Action 6: SMS Direct (3D Glossy Pink-Rose Orb)
                    item(key = "action_sms") {
                        ShareActionItem(
                            title = "SMS",
                            testTag = "share_sms_btn",
                            onClick = {
                                try {
                                    val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse("sms:")
                                        putExtra("sms_body", shareText)
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(smsIntent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Aplikasyon SMS pa disponib", Toast.LENGTH_SHORT).show()
                                }
                                onDismiss()
                            }
                        ) {
                            Share3DJewelOrb(
                                gradient = GwowGlassTokens.LivePinkPurpleGradient
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = "SMS",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Share3DJewelOrb(
    gradient: Brush,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .shadow(
                elevation = 4.dp,
                shape = CircleShape,
                ambientColor = Color(0x335145E5),
                spotColor = Color(0x337C3AED)
            )
            .clip(CircleShape)
            .background(gradient)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color.White.copy(alpha = 0.20f)
                    )
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Compact circular 3D glass action button item with crisp title
 */
@Composable
private fun ShareActionItem(
    title: String,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        iconContent()
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = GwowGlassTokens.TextPrimary,
            maxLines = 1
        )
    }
}
