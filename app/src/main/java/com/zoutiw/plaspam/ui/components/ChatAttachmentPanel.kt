package com.zoutiw.plaspam.ui.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
fun WhatsAppAttachmentPanel(
    onPickDocument: () -> Unit,
    onLaunchCamera: () -> Unit,
    onPickGallery: () -> Unit,
    onPickAudio: () -> Unit,
    onShareLocation: () -> Unit,
    onShareContact: () -> Unit,
    onPickVideo: () -> Unit,
    modifier: Modifier = Modifier,
    bgPreset: ChatBackgroundPreset? = null,
    hasCustomBgImage: Boolean = false
) {
    val isDark = LocalIsDarkTheme.current
    val harmony = remember(bgPreset, isDark, hasCustomBgImage) {
        bgPreset?.toHarmonyPalette(isDarkTheme = isDark, hasCustomBgImage = hasCustomBgImage)
    }
    val useDarkChrome = harmony?.isDarkChrome ?: isDark
    val panelBgColors = harmony?.panelBgColors ?: if (isDark) {
        listOf(
            PlaspamGlassTokens.DarkSheetSurface.copy(alpha = 0.98f),
            PlaspamGlassTokens.DarkOledSurface.copy(alpha = 0.98f)
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.95f),
            PlaspamGlassTokens.LightSecondaryPearl.copy(alpha = 0.92f),
            PlaspamGlassTokens.LightSubtleIceSurface.copy(alpha = 0.92f)
        )
    }
    val panelBorderColors = harmony?.panelBorderColors ?: if (isDark) {
        listOf(
            PlaspamGlassTokens.DarkSheetBorder,
            PlaspamGlassTokens.DarkCoolBorder,
            Color(0xFF818CF8).copy(alpha = 0.30f)
        )
    } else {
        listOf(
            Color.White,
            PlaspamGlassTokens.LightCoolBorder,
            Color(0xFFC7D2FE).copy(alpha = 0.65f)
        )
    }
    val glowColors = if (useDarkChrome) {
        listOf(
            (harmony?.accentColor ?: Color(0xFF818CF8)).copy(alpha = 0.14f),
            Color.Transparent
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.65f),
            Color(0xFFEEF2FF).copy(alpha = 0.35f),
            Color.Transparent
        )
    }
    val panelShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .shadow(
                elevation = if (useDarkChrome) 0.dp else 10.dp,
                shape = panelShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(panelShape)
            .background(brush = Brush.verticalGradient(colors = panelBgColors), shape = panelShape)
            .border(width = 1.dp, brush = Brush.verticalGradient(colors = panelBorderColors), shape = panelShape)
            .testTag("chat_attachment_panel")
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(16.dp)
                .background(brush = Brush.radialGradient(colors = glowColors))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(
                        if (useDarkChrome) PlaspamGlassTokens.DarkSheetDragHandle else Color(0xFFCBD5E1)
                    )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pataje Atachman",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    ),
                    color = if (useDarkChrome) Color.White else PlaspamGlassTokens.LightTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Description,
                    label = "Dokiman",
                    gradientColors = listOf(Color(0xFF5145E5), Color(0xFF7C3AED)),
                    testTag = "attachment_btn_document",
                    onClick = onPickDocument
                )
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.PhotoCamera,
                    label = "Kamera",
                    gradientColors = listOf(Color(0xFFFF2D95), Color(0xFFD946EF)),
                    testTag = "attachment_btn_camera",
                    onClick = onLaunchCamera
                )
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Image,
                    label = "Galeri",
                    gradientColors = listOf(Color(0xFF7C3AED), Color(0xFFA855F7)),
                    testTag = "attachment_btn_gallery",
                    onClick = onPickGallery
                )
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.GraphicEq,
                    label = "Odyo",
                    gradientColors = listOf(Color(0xFFF59E0B), Color(0xFFFB923C)),
                    testTag = "attachment_btn_audio",
                    onClick = onPickAudio
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Place,
                    label = "Lokalizasyon",
                    gradientColors = listOf(Color(0xFF10B981), Color(0xFF34D399)),
                    testTag = "attachment_btn_location",
                    onClick = onShareLocation
                )
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Person,
                    label = "Kontak",
                    gradientColors = listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8)),
                    testTag = "attachment_btn_contact",
                    onClick = onShareContact
                )
                WhatsAppAttachmentCircle(
                    icon = Icons.Default.Videocam,
                    label = "Videyo",
                    gradientColors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6)),
                    testTag = "attachment_btn_video",
                    onClick = onPickVideo
                )
                Spacer(modifier = Modifier.size(60.dp))
            }
        }
    }
}

@Composable
fun WhatsAppAttachmentCircle(
    icon: ImageVector,
    label: String,
    gradientColors: List<Color>,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = gradientColors.first().copy(alpha = 0.35f),
                    spotColor = gradientColors.first().copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors), CircleShape)
                .drawWithContent {
                    drawContent()
                    drawArc(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)
                        ),
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(size.width * 0.10f, size.height * 0.07f),
                        size = Size(size.width * 0.80f, size.height * 0.50f),
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                }
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.80f), Color.White.copy(alpha = 0.20f))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = PlaspamGlassTokens.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
