package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

/**
 * Audience options for post visibility permissions.
 */
enum class PostAudience(val title: String, val subtitle: String) {
    PUBLIC("Piblik", "Tout itilizatè sou Plaspam"),
    FRIENDS("Zanmi Sèlman", "Sèlman abòne ak koneksyon ou yo"),
    PRIVATE("Prive", "Sèlman ou menm (Bouyon kreyatè)")
}

/**
 * Full-screen page for editing a Post from the Plaspam Studio Board.
 */
@Composable
fun StudioEditPostScreen(
    post: Post,
    currentUser: User,
    onBack: () -> Unit,
    onSave: (
        targetPost: Post,
        title: String,
        content: String,
        thumbnailUrl: String,
        priceUsd: Double,
        tags: List<String>,
        audience: String,
        isVisible: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember(post.id) { mutableStateOf(post.title) }
    var content by remember(post.id) { mutableStateOf(post.content) }
    var thumbnailUrl by remember(post.id) {
        mutableStateOf(post.thumbnailUrl.ifEmpty { post.mediaUrl })
    }
    var isMonetized by remember(post.id) { mutableStateOf(post.priceUsd > 0.0) }
    var priceUsd by remember(post.id) { mutableDoubleStateOf(if (post.priceUsd > 0.0) post.priceUsd else 4.99) }
    var customPriceInput by remember(post.id) { mutableStateOf(if (post.priceUsd > 0.0) post.priceUsd.toString() else "4.99") }
    var selectedAudience by remember(post.id) { mutableStateOf(PostAudience.PUBLIC) }
    var isVisibleInFeed by remember(post.id) { mutableStateOf(true) }

    val tagsList = remember(post.id) {
        mutableStateListOf<String>().apply {
            if (post.tags.isNotEmpty()) {
                addAll(post.tags)
            } else {
                addAll(listOf("Plaspam", "Kreyatè", "Eksklizif"))
            }
        }
    }
    var newTagInput by remember { mutableStateOf("") }
    var showDiscardDialog by remember { mutableStateOf(false) }

    val thumbnailPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            thumbnailUrl = uri.toString()
        }
    }

    val hasUnsavedChanges = remember(title, content, thumbnailUrl, isMonetized, priceUsd, tagsList.toList(), isVisibleInFeed) {
        title != post.title ||
            content != post.content ||
            thumbnailUrl != (post.thumbnailUrl.ifEmpty { post.mediaUrl }) ||
            (isMonetized && priceUsd != post.priceUsd) ||
            tagsList.toList() != post.tags
    }

    val requestBack = {
        if (hasUnsavedChanges) showDiscardDialog = true else onBack()
    }
    val commitSave = {
        val finalPrice = if (isMonetized) priceUsd else 0.0
        onSave(
            post,
            title.trim().ifEmpty { post.title },
            content.trim().ifEmpty { post.content },
            thumbnailUrl.trim(),
            finalPrice,
            tagsList.toList(),
            selectedAudience.title,
            isVisibleInFeed
        )
    }

    BackHandler(onBack = requestBack)

    val isDark = LocalIsDarkTheme.current
    val softIndigoChipBg = if (isDark) Color(0xFF1E1B4B) else Color(0xFFEEF2FF)
    val softAmberBg = if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7)
    val amberInk = if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
    val amberSubInk = if (isDark) Color(0xFFFDE68A) else Color(0xFF78350F)

    val borderlessFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = Color.Transparent,
        focusedContainerColor = PlaspamGlassTokens.PrimaryWhite,
        unfocusedContainerColor = PlaspamGlassTokens.PrimaryWhite,
        focusedTextColor = PlaspamGlassTokens.TextPrimary,
        unfocusedTextColor = PlaspamGlassTokens.TextPrimary,
        focusedLabelColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedLabelColor = PlaspamGlassTokens.TextSecondary
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PlaspamGlassTokens.PrimaryBackground)
            .testTag("studio_edit_post_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = PlaspamGlassTokens.PrimaryBackground,
                shadowElevation = if (isDark) 0.dp else 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .plaspam3DGlassOrb()
                                    .clickable(onClick = requestBack)
                                    .testTag("edit_post_back_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retounen",
                                    tint = PlaspamGlassTokens.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = "Edite Piblikasyon",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = PlaspamGlassTokens.TextPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .plaspam3DGlossyPill(
                                    cornerRadius = 20.dp,
                                    elevation = 4.dp,
                                    gradient = PlaspamGlassTokens.BrandVioletGradient
                                )
                                .clickable(onClick = commitSave)
                                .testTag("save_post_changes_button")
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Sove",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("edit_post_scroll_container"),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "section_feed_post_card") {
                    StudioEditPostPreviewCard(
                        post = post,
                        currentUser = currentUser,
                        title = title,
                        content = content,
                        thumbnailUrl = thumbnailUrl,
                        tagsList = tagsList,
                        selectedAudience = selectedAudience,
                        isMonetized = isMonetized,
                        priceUsd = priceUsd,
                        isDark = isDark,
                        softIndigoChipBg = softIndigoChipBg,
                        softAmberBg = softAmberBg,
                        amberInk = amberInk,
                        onPickThumbnail = {
                            thumbnailPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }

                item(key = "section_title_content") {
                    StudioEditTitleContentSection(
                        title = title,
                        onTitleChange = { title = it },
                        content = content,
                        onContentChange = { content = it },
                        onQuickAddTag = { quickTag ->
                            if (!content.contains("#$quickTag")) {
                                content = if (content.isBlank()) "#$quickTag" else "$content #$quickTag"
                            }
                            if (!tagsList.contains(quickTag)) tagsList.add(quickTag)
                        },
                        softIndigoChipBg = softIndigoChipBg,
                        borderlessFieldColors = borderlessFieldColors
                    )
                }

                item(key = "section_audience") {
                    StudioEditAudienceSection(
                        selectedAudience = selectedAudience,
                        onSelectAudience = { selectedAudience = it },
                        softIndigoChipBg = softIndigoChipBg
                    )
                }

                item(key = "section_monetization") {
                    StudioEditMonetizationSection(
                        isMonetized = isMonetized,
                        onMonetizedChange = { isMonetized = it },
                        priceUsd = priceUsd,
                        customPriceInput = customPriceInput,
                        onSelectPricePreset = { preset ->
                            priceUsd = preset
                            customPriceInput = preset.toString()
                        },
                        onCustomPriceChange = { input ->
                            customPriceInput = input
                            input.toDoubleOrNull()?.let { priceUsd = it }
                        },
                        isDark = isDark,
                        softAmberBg = softAmberBg,
                        amberInk = amberInk,
                        amberSubInk = amberSubInk,
                        borderlessFieldColors = borderlessFieldColors
                    )
                }

                item(key = "section_tags") {
                    StudioEditTagsSection(
                        newTagInput = newTagInput,
                        onNewTagInputChange = { newTagInput = it },
                        tagsList = tagsList,
                        onAddTag = {
                            val clean = newTagInput.trim()
                            if (clean.isNotBlank() && !tagsList.contains(clean)) {
                                tagsList.add(clean)
                                newTagInput = ""
                            }
                        },
                        onRemoveTag = { tagsList.remove(it) },
                        softIndigoChipBg = softIndigoChipBg,
                        borderlessFieldColors = borderlessFieldColors
                    )
                }

                item(key = "section_visibility") {
                    StudioEditVisibilitySection(
                        isVisibleInFeed = isVisibleInFeed,
                        onVisibleChange = { isVisibleInFeed = it }
                    )
                }

                item(key = "section_bottom_actions") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = requestBack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Anile", color = PlaspamGlassTokens.TextSecondary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = commitSave,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PlaspamGlassTokens.PrimaryIndigo),
                            modifier = Modifier
                                .weight(1.5f)
                                .height(48.dp)
                        ) {
                            Text("Sove Tout Chanjman yo", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (showDiscardDialog) {
            AlertDialog(
                onDismissRequest = { showDiscardDialog = false },
                title = { Text("Kite san sove?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Ou gen chanjman ou poko sove sou piblikasyon sa a. Èske w vle abandone chanjman sa yo?",
                        fontSize = 13.sp,
                        color = PlaspamGlassTokens.TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDiscardDialog = false
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Kite San Sove", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDiscardDialog = false }) {
                        Text("Kontinye Edite")
                    }
                }
            )
        }
    }
}
