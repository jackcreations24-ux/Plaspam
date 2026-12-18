package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.StatusGradientPresets
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StatusEditBottomSheet(
    status: StatusItem,
    onDismiss: () -> Unit,
    onSave: (StatusEditPayload) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editTitle by remember(status.id) { mutableStateOf(status.title) }
    var editContent by remember(status.id) { mutableStateOf(status.content) }
    var editGradientIdx by remember(status.id) {
        mutableIntStateOf(status.backgroundGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex))
    }
    var editFontIdx by remember(status.id) {
        mutableIntStateOf(status.fontStyleIndex.coerceIn(0, 3))
    }
    var editAlignIdx by remember(status.id) {
        mutableIntStateOf(status.textAlignIndex.coerceIn(0, 2))
    }
    var editCategory by remember(status.id) {
        mutableStateOf(status.categoryBadge.ifBlank { "Ide Itil" })
    }
    var editAudience by remember(status.id) {
        mutableStateOf(status.privacyAudience.ifBlank { "Tout kontak" })
    }
    var showContentError by remember(status.id) { mutableStateOf(false) }

    val fontLabels = remember { listOf("Modèn", "Serif", "Kòd", "Briye") }
    val alignLabels = remember { listOf("Sant", "Goch", "Dwat") }
    val categoryOptions = remember(status.categoryBadge) {
        listOf("Ide Itil", "Eksperyans", "Konsèy", "Nouvo", status.categoryBadge.trim())
            .filter { it.isNotBlank() }
            .distinct()
    }
    val audienceOptions = remember(status.privacyAudience) {
        listOf("Piblik", "Tout kontak", "Zanmi", "Sèlman mwen", status.privacyAudience.trim())
            .filter { it.isNotBlank() }
            .distinct()
    }
    val visibleGradientIndices = remember(status.backgroundGradientIndex) {
        val base = (0 until minOf(15, StatusGradientPresets.size)).toMutableList()
        val initial = status.backgroundGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)
        if (initial !in base) base.add(0, initial)
        base.distinct()
    }

    val activePreset = StatusGradientPresets[editGradientIdx.coerceIn(0, StatusGradientPresets.lastIndex)]
    val previewAlign = when (editAlignIdx) {
        1 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val previewFontFamily = when (editFontIdx) {
        1 -> FontFamily.Serif
        2 -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val previewFontStyle = if (editFontIdx == 1) FontStyle.Italic else FontStyle.Normal

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("status_edit_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Modifye estati",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp, max = 140.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(activePreset.colors))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = editContent.ifBlank { "Apèsi estati w la..." },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = previewFontFamily,
                        fontStyle = previewFontStyle,
                        fontWeight = if (editFontIdx == 0 || editFontIdx == 3) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        textAlign = previewAlign,
                        shadow = if (editFontIdx == 3) {
                            Shadow(color = activePreset.accentColor, offset = Offset(0f, 0f), blurRadius = 14f)
                        } else {
                            Shadow(color = Color.Black.copy(alpha = 0.4f), offset = Offset(0f, 1f), blurRadius = 4f)
                        }
                    ),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = editTitle,
                onValueChange = { if (it.length <= 200) editTitle = it },
                label = { Text("Tit estati a (opsyonèl)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_edit_title_input")
            )

            OutlinedTextField(
                value = editContent,
                onValueChange = {
                    if (it.length <= 2000) {
                        editContent = it
                        if (showContentError && it.isNotBlank()) showContentError = false
                    }
                },
                label = { Text("Tèks estati a") },
                minLines = 3,
                maxLines = 6,
                isError = showContentError,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showContentError) "Tanpri ekri tèks estati a." else "",
                            color = MaterialTheme.colorScheme.error
                        )
                        Text("${editContent.length}/2000")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_edit_content_input")
            )

            Text(
                text = "Koulè ak Estil Fond",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                visibleGradientIndices.forEach { presetIdx ->
                    val preset = StatusGradientPresets[presetIdx]
                    val isSelected = editGradientIdx == presetIdx
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(preset.colors))
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { editGradientIdx = presetIdx }
                            .testTag("status_edit_gradient_$presetIdx"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = preset.name,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Polis ak Aliyeman",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fontLabels.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = editFontIdx == idx,
                        onClick = { editFontIdx = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PlaspamIndigoPrimary.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("status_edit_font_$idx")
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                alignLabels.forEachIndexed { idx, label ->
                    val alignIcon = when (idx) {
                        1 -> Icons.AutoMirrored.Filled.FormatAlignLeft
                        2 -> Icons.AutoMirrored.Filled.FormatAlignRight
                        else -> Icons.Default.FormatAlignCenter
                    }
                    FilterChip(
                        selected = editAlignIdx == idx,
                        onClick = { editAlignIdx = idx },
                        leadingIcon = {
                            Icon(
                                imageVector = alignIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(label) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("status_edit_align_$idx")
                    )
                }
            }

            Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categoryOptions.forEachIndexed { idx, cat ->
                    FilterChip(
                        selected = editCategory == cat,
                        onClick = { editCategory = cat },
                        label = { Text(cat) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("status_edit_category_$idx")
                    )
                }
            }

            Text(
                text = "Odyans (Konfidansyalite)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                audienceOptions.forEachIndexed { idx, aud ->
                    FilterChip(
                        selected = editAudience == aud,
                        onClick = { editAudience = aud },
                        label = { Text(aud) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("status_edit_audience_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("status_edit_cancel_btn")
                ) {
                    Text("Anile")
                }
                Button(
                    onClick = {
                        val trimmed = editContent.trim()
                        if (trimmed.isBlank()) {
                            showContentError = true
                            return@Button
                        }
                        val hadStudioPreset = status.mediaUrl?.startsWith("BG_PRESET_") == true
                        val styleChanged = editGradientIdx != status.backgroundGradientIndex ||
                            editFontIdx != status.fontStyleIndex ||
                            editAlignIdx != status.textAlignIndex
                        val resolvedMediaUrl = if (hadStudioPreset && styleChanged) null else status.mediaUrl
                        onSave(
                            StatusEditPayload(
                                statusId = status.id,
                                title = editTitle.trim(),
                                content = trimmed,
                                mediaUrl = resolvedMediaUrl,
                                backgroundGradientIndex = editGradientIdx,
                                categoryBadge = editCategory.trim().ifBlank { "Ide Itil" },
                                privacyAudience = editAudience.trim().ifBlank { "Tout kontak" },
                                fontStyleIndex = editFontIdx,
                                textAlignIndex = editAlignIdx
                            )
                        )
                    },
                    enabled = editContent.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PlaspamIndigoPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("status_edit_save_btn")
                ) {
                    Text("Anrejistre", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
