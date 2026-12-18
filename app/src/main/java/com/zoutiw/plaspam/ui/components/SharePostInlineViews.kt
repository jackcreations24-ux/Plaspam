package com.zoutiw.plaspam.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

/**
 * Custom 3D Isometric Arrow Icon
 * Rendered with dual-tone depth facet and specular highlight
 */
@Composable
fun Arrow3dIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (size.minDimension <= 1f) return@Canvas
        val w = size.width
        val h = size.height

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

@Composable
internal fun ShareReportInlineView(
    reportReasons: List<String>,
    selectedReportReason: String,
    isDark: Boolean,
    context: Context,
    onSelectReason: (String) -> Unit,
    onReportContent: ((String) -> Unit)?,
    onDone: () -> Unit
) {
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
            color = PlaspamGlassTokens.TextSecondary
        )
        reportReasons.forEachIndexed { idx, reason ->
            val isSelectedReason = selectedReportReason == reason
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelectedReason) {
                    if (isDark) Color(0xFF3F1219) else Color(0xFFFFF1F2)
                } else {
                    if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelectedReason) Color(0xFFF43F5E) else PlaspamGlassTokens.CoolBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectReason(reason) }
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
                            color = if (isSelectedReason) {
                                if (isDark) Color(0xFFFCA5A5) else Color(0xFFE11D48)
                            } else {
                                PlaspamGlassTokens.TextPrimary
                            }
                        )
                    )
                    if (isSelectedReason) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFE11D48),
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
                .plaspam3DGlossyPill(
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
                    onDone()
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
}

@Composable
internal fun ShareQrInlineView(
    post: Post,
    shortShareLink: String,
    shareLink: String,
    context: Context,
    onCloseQr: () -> Unit
) {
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
                .plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 6.dp)
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = "QR Code",
                tint = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(140.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = shortShareLink,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = PlaspamGlassTokens.PrimaryIndigo,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = post.title.ifBlank { post.content.ifBlank { shareLink } },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = PlaspamGlassTokens.TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 2.dp)
                    .clickable {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Plaspam Short Link", shortShareLink))
                        Toast.makeText(context, "Lyen $shortShareLink kopye!", Toast.LENGTH_SHORT).show()
                    }
                    .padding(horizontal = 18.dp)
                    .testTag("copy_qr_short_link_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kopye plas.me",
                    color = PlaspamGlassTokens.PrimaryIndigo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
            Box(
                modifier = Modifier
                    .height(38.dp)
                    .plaspam3DGlossyPill(
                        cornerRadius = 50.dp,
                        elevation = 4.dp,
                        gradient = PlaspamGlassTokens.BrandVioletGradient
                    )
                    .clickable { onCloseQr() }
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
    }
}

@Composable
internal fun Share3DJewelOrb(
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

@Composable
internal fun ShareActionItem(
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
            color = PlaspamGlassTokens.TextPrimary,
            maxLines = 1
        )
    }
}
