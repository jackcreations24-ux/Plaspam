package com.zoutiw.plaspam.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun PostComposerStep2Settings(
    currentUser: User?,
    contentText: String,
    postTitle: String,
    onPostTitleChange: (String) -> Unit,
    isTitleRequired: Boolean,
    isTitleValid: Boolean,
    isLiveModeActive: Boolean,
    liveTopicTag: String,
    isMediaPost: Boolean,
    isPortraitVideo: Boolean,
    hasColoredBg: Boolean,
    attachedMediaUrl: String,
    attachedMediaType: String,
    customVideoThumbnailUrl: String,
    isTitleEmojiPickerOpen: Boolean,
    onToggleTitleEmojiPicker: () -> Unit,
    emojiRepository: EmojiRepository,
    audienceLevel: String,
    onAudienceLevelChange: (String) -> Unit,
    postToStatus: Boolean,
    onPostToStatusChange: (Boolean) -> Unit,
    allowComments: Boolean,
    onAllowCommentsChange: (Boolean) -> Unit,
    allowShares: Boolean,
    onAllowSharesChange: (Boolean) -> Unit,
    notifyFollowers: Boolean,
    onNotifyFollowersChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onPublish: () -> Unit,
    onPickCustomThumbnail: () -> Unit,
    onClearCustomThumbnail: () -> Unit,
    onTrimChanged: (String) -> Unit,
    onOpenFullScreenTrimmer: (Uri) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(36.dp)
                    .testTag("post_settings_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Tounen",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Anviwònman Piblikasyon",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Button(
                onClick = onPublish,
                enabled = isTitleValid,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLiveModeActive) Color(0xFFFF1E8A) else PlaspamIndigoPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("publish_final_header_btn")
            ) {
                Text(
                    text = if (isPortraitVideo) "Pibliye sou estati w" else (if (isLiveModeActive) "Difize" else "Pibliye"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
            thickness = 0.8.dp
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AsyncImage(
                        model = currentUser?.avatarUrl.orEmpty(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isLiveModeActive) "Live • $liveTopicTag" else (currentUser?.name ?: "Itilizatè Plaspam"),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                attachedMediaType == "AUDIO" -> "Pòs Odyo • Kapsil Sonò"
                                isMediaPost -> if (attachedMediaType == "VIDEO") (if (isPortraitVideo) "Videyo (Pòtrè • Estati)" else "Videyo") else "Foto"
                                hasColoredBg -> "Ti Panse Enstriktif"
                                else -> "Tèks"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (attachedMediaUrl.isNotBlank()) {
                    if (attachedMediaType == "AUDIO") {
                        if (customVideoThumbnailUrl.isNotBlank()) {
                            AsyncImage(
                                model = customVideoThumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .testTag("step2_media_preview_40dp")
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F172A))
                                    .testTag("step2_media_preview_40dp"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else if (attachedMediaType == "VIDEO") {
                        SmartVideoThumbnailImage(
                            videoUrl = attachedMediaUrl,
                            customThumbnailUrl = customVideoThumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .testTag("step2_media_preview_40dp")
                        )
                    } else {
                        AsyncImage(
                            model = attachedMediaUrl.substringBefore("#"),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .testTag("step2_media_preview_40dp")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = postTitle,
                onValueChange = onPostTitleChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_title_input"),
                label = {
                    Text(
                        text = if (isTitleRequired) "Tit piblikasyon an *" else "Tit piblikasyon an (Opsyonèl)",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                placeholder = {
                    Text(
                        text = if (isTitleRequired) "Tape yon bèl tit pou kontni sa a..." else "Ajoute yon tit si w vle...",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                    )
                },
                visualTransformation = remember(emojiRepository) { PuaEmojiVisualTransformation(emojiRepository) },
                isError = isTitleRequired && postTitle.isBlank(),
                supportingText = {
                    if (isTitleRequired) {
                        Text(
                            text = if (postTitle.isBlank()) "⚠️ Tit obligatwa pou pibliye foto oswa videyo" else "Tit valide",
                            color = if (postTitle.isBlank()) Color(0xFFFF5252) else Color(0xFF10B981),
                            fontSize = 11.sp
                        )
                    } else {
                        Text(
                            text = "Opsyonèl — si w pa mete l, n ap sèvi ak tèks ou a",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                },
                trailingIcon = {
                    IconButton(
                        onClick = onToggleTitleEmojiPicker,
                        modifier = Modifier.testTag("post_title_emoji_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SentimentSatisfiedAlt,
                            contentDescription = "Ajoute emoji nan tit la",
                            tint = if (isTitleEmojiPickerOpen) PlaspamIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isTitleRequired && postTitle.isBlank()) Color(0xFFFF5252) else PlaspamIndigoPrimary,
                    unfocusedBorderColor = if (isTitleRequired && postTitle.isBlank()) Color(0xFFFF5252).copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                )
            )

            if (attachedMediaType == "VIDEO" && attachedMediaUrl.isNotBlank()) {
                PostComposerStep2VideoCards(
                    attachedMediaUrl = attachedMediaUrl,
                    customVideoThumbnailUrl = customVideoThumbnailUrl,
                    onPickCustomThumbnail = onPickCustomThumbnail,
                    onClearCustomThumbnail = onClearCustomThumbnail,
                    onTrimChanged = onTrimChanged,
                    onOpenFullScreenTrimmer = onOpenFullScreenTrimmer
                )
            }

            if (attachedMediaType == "AUDIO") {
                PostComposerStep2AudioCoverCard(
                    customVideoThumbnailUrl = customVideoThumbnailUrl,
                    onPickCustomThumbnail = onPickCustomThumbnail,
                    onClearCustomThumbnail = onClearCustomThumbnail
                )
            }

            AnimatedVisibility(
                visible = isTitleEmojiPickerOpen,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("post_title_emoji_picker")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Plaspam3DEmojiPicker(
                        onEmojiSelected = { emojiItem ->
                            onPostTitleChange(insertInline3DEmojiInText(postTitle, emojiItem, emojiRepository))
                        },
                        onLegacyEmojiSelected = { unicodeEmoji ->
                            onPostTitleChange(postTitle + unicodeEmoji)
                        },
                        onBackspaceClick = {
                            if (postTitle.isNotEmpty()) {
                                onPostTitleChange(deleteLastGraphemeOr3DEmoji(postTitle, emojiRepository))
                            }
                        }
                    )
                }
            }

            if (contentText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = contentText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

        SettingsSectionCard(
            title = "Odyans & Vizibilite",
            subtitle = "Chwazi ki moun ki ka wè piblikasyon sa a",
            icon = Icons.Default.Public
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                VisibilityOptionCard(
                    title = "Piblik (Tout Moun)",
                    description = "Tout moun sou Plaspam ka wè kontni sa a",
                    icon = Icons.Default.Public,
                    isSelected = audienceLevel == "Piblik",
                    onClick = { onAudienceLevelChange("Piblik") }
                )
                VisibilityOptionCard(
                    title = "Abòne sèlman",
                    description = "Sèlman moun k ap swiv ou yo ka wè l",
                    icon = Icons.Default.People,
                    isSelected = audienceLevel == "Abòne sèlman",
                    onClick = { onAudienceLevelChange("Abòne sèlman") }
                )
                VisibilityOptionCard(
                    title = "Prive",
                    description = "Ou menm sèlman ki ka wè piblikasyon sa a",
                    icon = Icons.Default.Lock,
                    isSelected = audienceLevel == "Prive",
                    onClick = { onAudienceLevelChange("Prive") }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

        SettingsSectionCard(
            title = "Paramèt Entèraksyon",
            icon = Icons.Default.Security
        ) {
            SettingsToggleRow(
                title = "Pibliye tou sou Estati mwen",
                subtitle = if (isPortraitVideo) "Aktive otomatikman pou videyo pòtrè" else "Pataje l dirèk nan ba estati a",
                checked = postToStatus,
                enabled = !isPortraitVideo,
                onCheckedChange = onPostToStatusChange
            )
            SettingsToggleRow(
                title = "Otorize kòmantè",
                checked = allowComments,
                onCheckedChange = onAllowCommentsChange
            )
            SettingsToggleRow(
                title = "Otorize pataj",
                checked = allowShares,
                onCheckedChange = onAllowSharesChange
            )
            SettingsToggleRow(
                title = "Notifye abòne m yo",
                checked = notifyFollowers,
                onCheckedChange = onNotifyFollowersChange
            )
        }
    }
}
