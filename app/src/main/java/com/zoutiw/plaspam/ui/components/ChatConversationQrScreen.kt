package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import java.security.MessageDigest

@Composable
fun ChatConversationQrScreen(
    conversation: Conversation?,
    bgPreset: ChatBackgroundPreset,
    onBack: () -> Unit,
    onShareQrDetailsToChat: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRulesDialog by remember { mutableStateOf(false) }

    val participantName = conversation?.participant?.name ?: "Itilizatè Plaspam"
    val participantUsername = conversation?.participant?.username ?: "itilizate"
    val participantAvatar = conversation?.participant?.avatarUrl.orEmpty()
    val convId = conversation?.id ?: "conv_plaspam"

    val verificationHash = remember(convId, participantUsername) {
        try {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest("$convId|$participantUsername|PLASPAM_E2E_V1".toByteArray())
            digest.take(10).joinToString("") { "%02X".format(it) }.chunked(4).joinToString("-")
        } catch (_: Exception) {
            "PLASPAM-8F4A-92C1-E70B-3D19"
        }
    }

    val qrDeepLink = "https://plaspam.com/verify/chat/$convId?u=$participantUsername&sig=$verificationHash"
    val shareableDetailsText = remember(participantName, participantUsername, verificationHash, qrDeepLink) {
        "🔐 Kòd QR & Sètifika Sekirite Konvèsasyon Plaspam\n" +
            "• Patisipan: $participantName (@$participantUsername)\n" +
            "• Anprent Sekirite: $verificationHash\n" +
            "• Lyen Verifikasyon: $qrDeepLink\n" +
            "• Règleman Platfòm: https://plaspam.com/regleman"
    }

    val triggerShareQrDetails: () -> Unit = {
        onShareQrDetailsToChat?.invoke(shareableDetailsText)
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Kòd QR Konvèsasyon Plaspam - $participantName")
                putExtra(Intent.EXTRA_TEXT, shareableDetailsText)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Pataje detay Kòd QR Konvèsasyon an"))
        } catch (_: Exception) {
            Toast.makeText(context, "Detay Kòd QR la pare pou pataje!", Toast.LENGTH_SHORT).show()
        }
    }

    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PlaspamGlassTokens.PrimaryBackground)
            .testTag("chat_qr_code_screen")
    ) {
        val headerShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = headerShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.22f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.25f)
                )
                .clip(headerShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF0B1120).copy(alpha = 0.98f) else Color.White.copy(alpha = 0.97f),
                            if (isDark) Color(0xFF0F172A).copy(alpha = 0.96f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.93f)
                        )
                    ),
                    shape = headerShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            bgPreset.accentColor.copy(alpha = 0.45f)
                        )
                    ),
                    shape = headerShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp)
                        .testTag("chat_qr_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tounen nan konvèsasyon",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Kòd QR Konvèsasyon",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Verifikasyon & Sekirite Plaspam",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = bgPreset.accentColor
                    )
                }

                IconButton(
                    onClick = triggerShareQrDetails,
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp, isActive = true)
                        .testTag("chat_qr_header_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Pataje detay Kòd QR la",
                        tint = bgPreset.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val qrCardShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = qrCardShape,
                        ambientColor = bgPreset.accentColor.copy(alpha = 0.28f),
                        spotColor = bgPreset.accentColor.copy(alpha = 0.34f)
                    )
                    .clip(qrCardShape)
                    .background(brush = bgPreset.brush, shape = qrCardShape)
                    .border(
                        width = 1.4.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.85f),
                                bgPreset.accentColor.copy(alpha = 0.55f)
                            )
                        ),
                        shape = qrCardShape
                    )
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (bgPreset.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.88f)
                            )
                            .border(
                                width = 1.dp,
                                color = Color.White.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        AsyncImage(
                            model = participantAvatar,
                            contentDescription = participantName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, bgPreset.accentColor, CircleShape)
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = participantName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = if (bgPreset.isDark) Color.White else PlaspamGlassTokens.TextPrimary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verifye",
                                    tint = bgPreset.accentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "@$participantUsername • Sesyon Prive Sètifye",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = if (bgPreset.isDark) Color.White.copy(alpha = 0.82f) else PlaspamGlassTokens.TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(236.dp)
                            .shadow(8.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(2.dp, bgPreset.accentColor.copy(alpha = 0.40f), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                            .testTag("chat_qr_canvas_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        DeterministicQrMatrixCanvas(
                            seedData = "$convId|$participantUsername|$verificationHash",
                            primaryModuleColor = Color(0xFF0F172A),
                            accentModuleColor = bgPreset.accentColor,
                            modifier = Modifier.fillMaxSize()
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(4.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(2.dp, bgPreset.accentColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Sekirite Plaspam",
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            try {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Plaspam QR Code", verificationHash))
                                Toast.makeText(context, "Kòd verifikasyon kopye: $verificationHash", Toast.LENGTH_SHORT).show()
                            } catch (_: Exception) {}
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (bgPreset.isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, bgPreset.accentColor.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("chat_qr_copy_code_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = verificationHash,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                ),
                                color = if (bgPreset.isDark) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Kopye Kòd",
                                tint = bgPreset.accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

