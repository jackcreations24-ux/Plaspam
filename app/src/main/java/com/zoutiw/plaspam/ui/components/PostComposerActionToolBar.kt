package com.zoutiw.plaspam.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun PostComposerActionToolBar(
    isTextCustomizationOpen: Boolean,
    hasColoredBg: Boolean,
    currentBgIndex: Int,
    currentTextAlign: TextAlign,
    attachedMediaUrl: String,
    attachedMediaType: String,
    isComposerEmojiPickerOpen: Boolean,
    isLiveModeActive: Boolean,
    onCloseTextCustomization: () -> Unit,
    onOpenTextCustomization: () -> Unit,
    onCycleFont: () -> Unit,
    onCycleAlignment: () -> Unit,
    onCycleBgPreset: () -> Unit,
    onToggleEmojiPicker: () -> Unit,
    onToggleLiveMode: () -> Unit,
    onToggleAudioMode: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .then(
                if (isTextCustomizationOpen) Modifier.testTag("post_text_customization_bar")
                else Modifier.testTag("post_main_action_bar")
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isTextCustomizationOpen) {
            IconButton(
                onClick = onCloseTextCustomization,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PlaspamIndigoPrimary)
                    .testTag("post_tool_text_toggle_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.TextFields,
                    contentDescription = "Fèmen pèsonalizasyon tèks la",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onCycleFont,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasColoredBg) Color.White.copy(alpha = 0.22f) else PlaspamIndigoPrimary.copy(alpha = 0.12f)
                    )
                    .testTag("post_tool_font_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.TextFields,
                    contentDescription = "Chanje polis tèks la",
                    tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            val alignIcon = when (currentTextAlign) {
                TextAlign.Start -> Icons.AutoMirrored.Filled.FormatAlignLeft
                TextAlign.Center -> Icons.Default.FormatAlignCenter
                else -> Icons.AutoMirrored.Filled.FormatAlignRight
            }
            IconButton(
                onClick = onCycleAlignment,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasColoredBg) Color.White.copy(alpha = 0.22f) else PlaspamIndigoPrimary.copy(alpha = 0.12f)
                    )
                    .testTag("post_tool_align_btn")
            ) {
                Icon(
                    imageVector = alignIcon,
                    contentDescription = "Pozisyon tèks la",
                    tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (attachedMediaUrl.isBlank()) {
                val nextPreset = StudioBgGradientPresets[(currentBgIndex + 1) % StudioBgGradientPresets.size]
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(nextPreset.colors))
                        .border(
                            width = 1.5.dp,
                            color = if (hasColoredBg) Color.White else Color.Black.copy(alpha = 0.2f),
                            shape = CircleShape
                        )
                        .clickable {
                            onCycleBgPreset()
                            val nextIdx = (currentBgIndex + 1) % StudioBgGradientPresets.size
                            Toast.makeText(
                                context,
                                "Fon: ${StudioBgGradientPresets[nextIdx].name}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        .testTag("post_tool_color_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.7f))
                    )
                }
            }

            IconButton(
                onClick = onToggleEmojiPicker,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isComposerEmojiPickerOpen) PlaspamIndigoPrimary.copy(alpha = 0.25f)
                        else (if (hasColoredBg) Color.White.copy(alpha = 0.22f) else PlaspamIndigoPrimary.copy(alpha = 0.12f))
                    )
                    .border(
                        1.dp,
                        if (isComposerEmojiPickerOpen) PlaspamIndigoPrimary else Color.Transparent,
                        CircleShape
                    )
                    .testTag("post_tool_emoji_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.SentimentSatisfiedAlt,
                    contentDescription = "Emoji",
                    tint = if (isComposerEmojiPickerOpen) PlaspamIndigoPrimary else (if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            IconButton(
                onClick = onOpenTextCustomization,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (hasColoredBg) Color.White.copy(alpha = 0.2f) else PlaspamIndigoPrimary.copy(alpha = 0.08f)
                    )
                    .testTag("post_tool_text_toggle_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.TextFields,
                    contentDescription = "Pèsonalize tèks la",
                    tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isLiveModeActive) Color(0xFFFF1E8A) else Color(0xFFFF1E8A).copy(alpha = 0.15f),
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (isLiveModeActive) Color.White else Color(0xFFFF1E8A).copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onToggleLiveMode)
                    .testTag("post_tool_live_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_go_live),
                        contentDescription = "Go Live",
                        tint = if (isLiveModeActive) Color.White else Color(0xFFFF1E8A),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "GO LIVE",
                        color = if (isLiveModeActive) Color.White else Color(0xFFFF1E8A),
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            IconButton(
                onClick = onToggleAudioMode,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (attachedMediaType == "AUDIO") PlaspamIndigoPrimary.copy(alpha = 0.25f)
                        else (if (hasColoredBg) Color.White.copy(alpha = 0.2f) else PlaspamIndigoPrimary.copy(alpha = 0.08f))
                    )
                    .border(
                        width = if (attachedMediaType == "AUDIO") 1.dp else 0.dp,
                        color = if (attachedMediaType == "AUDIO") PlaspamIndigoPrimary else Color.Transparent,
                        shape = CircleShape
                    )
                    .testTag("post_tool_audio_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = "Pòs Odyo",
                    tint = if (attachedMediaType == "AUDIO") PlaspamIndigoPrimary else (if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onOpenCamera,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (hasColoredBg) Color.White.copy(alpha = 0.2f)
                        else PlaspamIndigoPrimary.copy(alpha = 0.08f)
                    )
                    .testTag("post_tool_camera_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Kamera",
                    tint = if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onOpenGallery,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (attachedMediaUrl.isNotBlank() && attachedMediaType != "AUDIO") PlaspamIndigoPrimary.copy(alpha = 0.25f)
                        else (if (hasColoredBg) Color.White.copy(alpha = 0.2f) else PlaspamIndigoPrimary.copy(alpha = 0.08f))
                    )
                    .testTag("post_tool_gallery_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = "Galeri",
                    tint = if (attachedMediaUrl.isNotBlank() && attachedMediaType != "AUDIO") PlaspamIndigoPrimary else (if (hasColoredBg) Color.White else PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
