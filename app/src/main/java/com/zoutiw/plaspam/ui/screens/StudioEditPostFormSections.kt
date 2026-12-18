package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
internal fun StudioEditTitleContentSection(
    title: String,
    onTitleChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    onQuickAddTag: (String) -> Unit,
    softIndigoChipBg: Color,
    borderlessFieldColors: TextFieldColors
) {
    EditSectionCard(
        title = "Tit ak Deskripsyon",
        subtitle = "Eksplike klèman sou kisa piblikasyon ou an ye",
        icon = Icons.Default.EditNote,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 100) onTitleChange(it) },
                label = { Text("Tit Piblikasyon an") },
                singleLine = true,
                supportingText = {
                    Text(
                        text = "${title.length}/100 karaktè",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = 10.sp
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = borderlessFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_post_title_input")
            )

            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                label = { Text("Deskripsyon / Kontni") },
                minLines = 3,
                maxLines = 6,
                supportingText = {
                    Text(
                        text = "${content.length} karaktè",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = 10.sp
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = borderlessFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_post_content_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ajoute vit:",
                    fontSize = 11.sp,
                    color = PlaspamGlassTokens.TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                listOf("Plaspam", "Masterclass", "AI", "Kodaj", "Biznis", "Android").forEach { quickTag ->
                    Surface(
                        onClick = { onQuickAddTag(quickTag) },
                        shape = RoundedCornerShape(50),
                        color = softIndigoChipBg
                    ) {
                        Text(
                            text = "+#$quickTag",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudioEditTagsSection(
    newTagInput: String,
    onNewTagInputChange: (String) -> Unit,
    tagsList: List<String>,
    onAddTag: () -> Unit,
    onRemoveTag: (String) -> Unit,
    softIndigoChipBg: Color,
    borderlessFieldColors: TextFieldColors
) {
    EditSectionCard(
        title = "Tags & Kategori",
        subtitle = "Ogmante vizibilite piblikasyon an ak mo kle",
        icon = Icons.Default.LocalOffer,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newTagInput,
                onValueChange = onNewTagInputChange,
                placeholder = { Text("Ajoute yon tag...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = borderlessFieldColors
            )
            Button(
                onClick = onAddTag,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Ajoute Tag")
            }
            androidx.compose.foundation.layout.FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tagsList.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = softIndigoChipBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "#$tag", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onRemoveTag(tag) }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Retire", modifier = Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun EditSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = subtitle, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            content()
        }
    }
}

@Composable
internal fun StudioEditVisibilitySection(
    isVisibleInFeed: Boolean,
    onVisibleChange: (Boolean) -> Unit
) {
    EditSectionCard(
        title = "Vizibilite Piblikasyon",
        subtitle = "Chwazi kilès ki ka wè kontni sa a",
        icon = if (isVisibleInFeed) Icons.Default.Visibility else Icons.Default.VisibilityOff,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = if (isVisibleInFeed) "Vizib nan Fil la" else "Kache nan Fil la")
            Switch(checked = isVisibleInFeed, onCheckedChange = onVisibleChange)
        }
    }
}

@Composable
internal fun StudioEditAudienceSection(
    selectedAudience: PostAudience,
    onSelectAudience: (PostAudience) -> Unit,
    softIndigoChipBg: Color
) {
    EditSectionCard(
        title = "Odyans & Aksè",
        subtitle = "Chwazi ki moun ki gen dwa wè piblikasyon sa a",
        icon = Icons.Default.Public,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PostAudience.entries.forEach { audience ->
                val isSelected = selectedAudience == audience
                Surface(
                    onClick = { onSelectAudience(audience) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) softIndigoChipBg else PlaspamGlassTokens.PrimaryWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.SubtleIceSurface
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (audience) {
                                    PostAudience.PUBLIC -> Icons.Default.Public
                                    PostAudience.FRIENDS -> Icons.Default.Group
                                    PostAudience.PRIVATE -> Icons.Default.Lock
                                },
                                contentDescription = null,
                                tint = if (isSelected) Color.White else PlaspamGlassTokens.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audience.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = audience.subtitle,
                                fontSize = 11.sp,
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StudioEditMonetizationSection(
    isMonetized: Boolean,
    onMonetizedChange: (Boolean) -> Unit,
    priceUsd: Double,
    customPriceInput: String,
    onSelectPricePreset: (Double) -> Unit,
    onCustomPriceChange: (String) -> Unit,
    isDark: Boolean,
    softAmberBg: Color,
    amberInk: Color,
    amberSubInk: Color,
    borderlessFieldColors: TextFieldColors
) {
    EditSectionCard(
        title = "Monetizasyon & Peman",
        subtitle = "Defini si kontni an gratis oswa peye pou debloke",
        icon = Icons.Default.MonetizationOn,
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMonetized) "Peman pou Gade (Peye Pou Aksè)" else "Kontni Gratis (Aksè Lib)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = if (isMonetized) "Itilizatè yo dwe peye pou debloke tout kontni an" else "Nenpòt moun ka gade kontni sa a san peye",
                        fontSize = 11.sp,
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
                Switch(
                    checked = isMonetized,
                    onCheckedChange = onMonetizedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFFD97706),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFCBD5E1)
                    )
                )
            }

            AnimatedVisibility(visible = isMonetized) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Chwazi pwi an USD:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PlaspamGlassTokens.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.99, 4.99, 9.99, 19.99, 24.99).forEach { preset ->
                            val isSelected = priceUsd == preset
                            Surface(
                                onClick = { onSelectPricePreset(preset) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFFF59E0B) else softAmberBg,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$$preset",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color.White else amberInk
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customPriceInput,
                        onValueChange = onCustomPriceChange,
                        label = { Text("Pwi Pèsonalize ($ USD)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AttachMoney,
                                contentDescription = null,
                                tint = amberInk
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = borderlessFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val creatorEarn = priceUsd * 0.85
                    val platformFee = priceUsd * 0.15
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) softAmberBg else Color(0xFFFEF3C7).copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Ou resevwa 85% sou chak vant:",
                                    fontSize = 11.sp,
                                    color = amberSubInk
                                )
                                Text(
                                    text = "+$${String.format("%.2f", creatorEarn)} USD dirèk nan bous ou",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = amberInk
                                )
                            }
                            Text(
                                text = "Frè Plaspam: 15%\n($${String.format("%.2f", platformFee)})",
                                fontSize = 10.sp,
                                color = amberSubInk,
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}

