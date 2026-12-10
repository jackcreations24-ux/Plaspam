package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUpOffAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.formatCount
import com.zoutiw.plaspam.ui.theme.GwowCyanAccent
import com.zoutiw.plaspam.ui.theme.GwowGlassTokens
import com.zoutiw.plaspam.ui.theme.gwow3DGlassOrb
import com.zoutiw.plaspam.ui.theme.gwow3DGlossyPill

/**
 * Audience options for post visibility permissions.
 */
enum class PostAudience(val title: String, val subtitle: String) {
    PUBLIC("Piblik", "Tout itilizatè sou Plaspam"),
    FRIENDS("Zanmi Sèlman", "Sèlman abòne ak koneksyon ou yo"),
    PRIVATE("Prive", "Sèlman ou menm (Bouyon kreyatè)")
}

/**
 * Full-screen page for editing a Post from the Gwow Studio Board.
 *
 * Implements:
 * - Edge-to-edge Feed Post Card ("fè kat la kole nan 2 bò ekran an ak tout kontni lijan sa ye nan feed la")
 * - Small top-left "Edit" icon button on the thumbnail exclusively to import a new thumbnail image from gallery
 * - Borderless, clean, harmonious UI sections for:
 *   - Tit ak Deskripsyon
 *   - Odyans & Aksè
 *   - Monetizasyon & Peman
 *   - Tags & Kategori
 *   - Viziblite nan Feed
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
    // Form States
    var title by remember(post.id) { mutableStateOf(post.title) }
    var content by remember(post.id) { mutableStateOf(post.content) }
    var thumbnailUrl by remember(post.id) {
        mutableStateOf(
            post.thumbnailUrl.ifEmpty {
                post.mediaUrl.ifEmpty {
                    "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop&q=80"
                }
            }
        )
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

    // Android Zero-Permission Photo Picker for importing thumbnail image directly via the top-left edit icon
    val thumbnailPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            thumbnailUrl = uri.toString()
        }
    }

    // Has user modified anything?
    val hasUnsavedChanges = remember(title, content, thumbnailUrl, isMonetized, priceUsd, tagsList.toList(), isVisibleInFeed) {
        title != post.title ||
            content != post.content ||
            thumbnailUrl != (post.thumbnailUrl.ifEmpty { post.mediaUrl }) ||
            (isMonetized && priceUsd != post.priceUsd) ||
            tagsList.toList() != post.tags
    }

    BackHandler {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    val borderlessFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        errorBorderColor = Color.Transparent,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GwowGlassTokens.PrimaryWhite)
            .testTag("studio_edit_post_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ==============================================================
            // 1. CLEAN TOP APP BAR (Back Orb, "Edite Piblikasyon", Save Pill)
            // ==============================================================
            Surface(
                color = GwowGlassTokens.PrimaryWhite,
                shadowElevation = 2.dp,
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
                                    .gwow3DGlassOrb()
                                    .clickable {
                                        if (hasUnsavedChanges) {
                                            showDiscardDialog = true
                                        } else {
                                            onBack()
                                        }
                                    }
                                    .testTag("edit_post_back_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retounen",
                                    tint = GwowGlassTokens.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Text(
                                text = "Edite Piblikasyon",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = GwowGlassTokens.TextPrimary
                            )
                        }

                        // Save Button (3D Glossy Pill)
                        Box(
                            modifier = Modifier
                                .gwow3DGlossyPill(
                                    cornerRadius = 20.dp,
                                    elevation = 4.dp,
                                    gradient = GwowGlassTokens.BrandVioletGradient
                                )
                                .clickable {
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

            // ==============================================================
            // 2. SCROLLABLE CONTENT: EDGE-TO-EDGE FEED POST CARD + CONTROLS
            // ==============================================================
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("edit_post_scroll_container"),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ----------------------------------------------------------
                // EDGE-TO-EDGE FEED POST CARD (0.dp horizontal padding)
                // ----------------------------------------------------------
                item(key = "section_feed_post_card") {
                    Surface(
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_post_live_feed_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // 1. Post Header (matches Feed PostHeader)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AsyncImage(
                                        model = currentUser.avatarUrl.ifEmpty { "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300" },
                                        contentDescription = "Avatar ${currentUser.name}",
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = currentUser.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.5.sp,
                                                color = GwowGlassTokens.TextPrimary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = null,
                                                tint = Color(0xFF3B82F6),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "@${currentUser.username} • Kounye a •",
                                                fontSize = 11.5.sp,
                                                color = GwowGlassTokens.TextSecondary
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Visibility,
                                                contentDescription = "Kantite moun ki wè pòs la",
                                                tint = GwowGlassTokens.TextSecondary.copy(alpha = 0.78f),
                                                modifier = Modifier.size(11.5.dp)
                                            )
                                            Text(
                                                text = "${formatCount(post.viewsCount)} •",
                                                fontSize = 11.sp,
                                                color = GwowGlassTokens.TextSecondary
                                            )
                                            Icon(
                                                imageVector = when (selectedAudience) {
                                                    PostAudience.PUBLIC -> Icons.Default.Public
                                                    PostAudience.FRIENDS -> Icons.Default.Group
                                                    PostAudience.PRIVATE -> Icons.Default.Lock
                                                },
                                                contentDescription = null,
                                                tint = GwowGlassTokens.TextSecondary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = selectedAudience.title,
                                                fontSize = 11.sp,
                                                color = GwowGlassTokens.TextSecondary
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isMonetized && priceUsd > 0.0) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFFEF3C7)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = null,
                                                    tint = Color(0xFFB45309),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "$${String.format("%.2f", priceUsd)}",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFFB45309)
                                                )
                                            }
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .gwow3DGlassOrb(elevation = 2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreHoriz,
                                            contentDescription = null,
                                            tint = GwowGlassTokens.TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // 2. Post Caption / Content (Title + Body + Hashtag Chips Row above Media)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                if (title.isNotBlank()) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.5.sp,
                                        color = GwowGlassTokens.TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }

                                if (content.isNotBlank()) {
                                    val formattedCaption = remember(content) {
                                        buildAnnotatedString {
                                            val lines = content.split("\n")
                                            lines.forEachIndexed { lineIndex, line ->
                                                val words = line.split(" ")
                                                words.forEachIndexed { wordIndex, word ->
                                                    when {
                                                        word.startsWith("#") && word.length > 1 -> {
                                                            withStyle(SpanStyle(color = Color(0xFF1877F2), fontWeight = FontWeight.SemiBold)) {
                                                                append(word)
                                                            }
                                                        }
                                                        word.startsWith("@") && word.length > 1 -> {
                                                            withStyle(SpanStyle(color = GwowCyanAccent, fontWeight = FontWeight.SemiBold)) {
                                                                append(word)
                                                            }
                                                        }
                                                        else -> append(word)
                                                    }
                                                    if (wordIndex < words.size - 1) append(" ")
                                                }
                                                if (lineIndex < lines.size - 1) append("\n")
                                            }
                                        }
                                    }

                                    Text(
                                        text = formattedCaption,
                                        fontSize = 13.5.sp,
                                        color = GwowGlassTokens.TextPrimary,
                                        lineHeight = 19.sp,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Hashtag Pills Row anchored directly above PostMedia (matches Feed PostCard)
                                if (tagsList.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(top = 2.dp, bottom = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        tagsList.forEach { tag ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFFF0F4FF)
                                            ) {
                                                Text(
                                                    text = "#$tag",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = GwowGlassTokens.PrimaryIndigo,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // 3. Edge-to-Edge Post Media with Top-Left Small "Edit" Icon to Import Thumbnail
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .background(Color(0xFFF1F5F9))
                            ) {
                                AsyncImage(
                                    model = thumbnailUrl,
                                    contentDescription = "Minyati Piblikasyon",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Small "Edit" Icon at Top-Left exclusively for importing thumbnail from gallery
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp)
                                        .size(34.dp)
                                        .shadow(4.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.92f))
                                        .clickable {
                                            thumbnailPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("edit_post_import_thumbnail_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Enpòte minyati",
                                        tint = GwowGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                // Monetization badge overlay at bottom-right if monetized
                                if (isMonetized && priceUsd > 0.0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp)
                                            .background(
                                                Color.Black.copy(alpha = 0.72f),
                                                RoundedCornerShape(50)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = Color(0xFFFDE047),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Peye Pou Gade • $${String.format("%.2f", priceUsd)}",
                                                color = Color(0xFFFDE047),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Engagement Summary Row (matches Feed PostEngagement)
                            val sharesCount = (post.viewsCount / 12).coerceAtLeast(1)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (post.likesCount > 0) "${post.likesCount} jèm" else "",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GwowGlassTokens.TextSecondary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${post.commentsCount} kòmantè • $sharesCount pataj",
                                        fontSize = 11.5.sp,
                                        color = GwowGlassTokens.TextSecondary
                                    )
                                }
                            }

                            HorizontalDivider(
                                color = Color(0xFFF1F5F9),
                                thickness = 0.75.dp,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )

                            // 5. Feed Action Bar (Renmen, Kòmantè, Pataje, Sove)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FeedActionItem(icon = Icons.Default.ThumbUpOffAlt, label = "Renmen")
                                FeedActionItem(icon = Icons.Default.ChatBubbleOutline, label = "Kòmantè")
                                FeedActionItem(icon = Icons.Default.Share, label = "Pataje")
                                FeedActionItem(icon = Icons.Default.BookmarkBorder, label = "Sove")
                            }
                        }
                    }
                }

                // ----------------------------------------------------------
                // SECTION 1: TIT & DESKRIPSYON (BORDERLESS & CLEAN)
                // ----------------------------------------------------------
                item(key = "section_title_content") {
                    EditSectionCard(
                        title = "Tit ak Deskripsyon",
                        subtitle = "Eksplike klèman sou kisa piblikasyon ou an ye",
                        icon = Icons.Default.EditNote,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { if (it.length <= 100) title = it },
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
                                onValueChange = { content = it },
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

                            // Quick hashtag inserters (borderless pills)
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
                                    color = GwowGlassTokens.TextSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                listOf("Plaspam", "Masterclass", "AI", "Kodaj", "Biznis", "Android").forEach { quickTag ->
                                    Surface(
                                        onClick = {
                                            if (!content.contains("#$quickTag")) {
                                                content = if (content.isBlank()) "#$quickTag" else "$content #$quickTag"
                                            }
                                            if (!tagsList.contains(quickTag)) {
                                                tagsList.add(quickTag)
                                            }
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFEEF2FF)
                                    ) {
                                        Text(
                                            text = "+#$quickTag",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GwowGlassTokens.PrimaryIndigo,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ----------------------------------------------------------
                // SECTION 2: ODYANS & AKSÈ (BORDERLESS & CLEAN)
                // ----------------------------------------------------------
                item(key = "section_audience") {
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
                                    onClick = { selectedAudience = audience },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) Color(0xFFEEF2FF) else Color.White,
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
                                                    if (isSelected) GwowGlassTokens.PrimaryIndigo else Color(0xFFF1F5F9)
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
                                                tint = if (isSelected) Color.White else GwowGlassTokens.TextSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = audience.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = GwowGlassTokens.TextPrimary
                                            )
                                            Text(
                                                text = audience.subtitle,
                                                fontSize = 11.sp,
                                                color = GwowGlassTokens.TextSecondary
                                            )
                                        }

                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = GwowGlassTokens.PrimaryIndigo,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ----------------------------------------------------------
                // SECTION 3: MONETIZASYON & PEMAN (BORDERLESS & CLEAN)
                // ----------------------------------------------------------
                item(key = "section_monetization") {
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
                                        color = GwowGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = if (isMonetized) "Itilizatè yo dwe peye pou debloke tout kontni an" else "Nenpòt moun ka gade kontni sa a san peye",
                                        fontSize = 11.sp,
                                        color = GwowGlassTokens.TextSecondary
                                    )
                                }
                                Switch(
                                    checked = isMonetized,
                                    onCheckedChange = { isMonetized = it },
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
                                        color = GwowGlassTokens.TextPrimary
                                    )

                                    // Borderless price presets
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(0.99, 4.99, 9.99, 19.99, 24.99).forEach { preset ->
                                            val isSelected = priceUsd == preset
                                            Surface(
                                                onClick = {
                                                    priceUsd = preset
                                                    customPriceInput = preset.toString()
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) Color(0xFFF59E0B) else Color(0xFFFEF3C7),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "$$preset",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        color = if (isSelected) Color.White else Color(0xFF92400E)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Borderless custom price input
                                    OutlinedTextField(
                                        value = customPriceInput,
                                        onValueChange = { input ->
                                            customPriceInput = input
                                            input.toDoubleOrNull()?.let { priceUsd = it }
                                        },
                                        label = { Text("Pwi Pèsonalize ($ USD)") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.AttachMoney,
                                                contentDescription = null,
                                                tint = Color(0xFFB45309)
                                            )
                                        },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = borderlessFieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    // Creator Revenue Estimation Card (85% to Creator)
                                    val creatorEarn = priceUsd * 0.85
                                    val platformFee = priceUsd * 0.15
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFFEF3C7).copy(alpha = 0.65f)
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
                                                    color = Color(0xFF78350F)
                                                )
                                                Text(
                                                    text = "+$${String.format("%.2f", creatorEarn)} USD dirèk nan bous ou",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    color = Color(0xFFB45309)
                                                )
                                            }
                                            Text(
                                                text = "Frè Gwow: 15%\n($${String.format("%.2f", platformFee)})",
                                                fontSize = 10.sp,
                                                color = Color(0xFF92400E),
                                                textAlign = TextAlign.End
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ----------------------------------------------------------
                // SECTION 4: TAGS & KATEGORI (BORDERLESS & CLEAN)
                // ----------------------------------------------------------
                item(key = "section_tags") {
                    EditSectionCard(
                        title = "Tags & Kategori",
                        subtitle = "Ogmante vizibilite piblikasyon an ak mo kle",
                        icon = Icons.Default.LocalOffer,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newTagInput,
                                    onValueChange = { newTagInput = it.replace(" ", "").removePrefix("#") },
                                    label = { Text("Nouvo Tag (eg: AI, Biznis)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = borderlessFieldColors,
                                    modifier = Modifier.weight(1f)
                                )

                                Button(
                                    onClick = {
                                        val clean = newTagInput.trim()
                                        if (clean.isNotBlank() && !tagsList.contains(clean)) {
                                            tagsList.add(clean)
                                            newTagInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = GwowGlassTokens.PrimaryIndigo),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Ajoute tag")
                                }
                            }

                            if (tagsList.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    tagsList.forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFEEF2FF)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                                            ) {
                                                Text(
                                                    text = "#$tag",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GwowGlassTokens.PrimaryIndigo
                                                )
                                                IconButton(
                                                    onClick = { tagsList.remove(tag) },
                                                    modifier = Modifier.size(18.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Retire $tag",
                                                        tint = GwowGlassTokens.PrimaryIndigo,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ----------------------------------------------------------
                // SECTION 5: VIZIBLITE NAN FEED (BORDERLESS & CLEAN)
                // ----------------------------------------------------------
                item(key = "section_visibility") {
                    EditSectionCard(
                        title = "Viziblite nan Feed",
                        subtitle = "Kontwole si piblikasyon an ap vizib nan fil prensipal la",
                        icon = if (isVisibleInFeed) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isVisibleInFeed) "Piblikasyon an Aktif nan Feed" else "Piblikasyon an Kache nan Feed",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isVisibleInFeed) Color(0xFF059669) else Color(0xFFDC2626)
                                )
                                Text(
                                    text = if (isVisibleInFeed)
                                        "Li vizib pou tout itilizatè yo sou fil prensipal la ak sou paj pwofil ou."
                                    else
                                        "Li retire nan feed piblik la. Sèlman ou menm ki ka jere l nan Studio Board.",
                                    fontSize = 11.sp,
                                    color = GwowGlassTokens.TextSecondary
                                )
                            }
                            Switch(
                                checked = isVisibleInFeed,
                                onCheckedChange = { isVisibleInFeed = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF10B981),
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFF94A3B8)
                                )
                            )
                        }
                    }
                }

                // ----------------------------------------------------------
                // BOTTOM ACTION BUTTONS
                // ----------------------------------------------------------
                item(key = "section_bottom_actions") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = {
                                if (hasUnsavedChanges) {
                                    showDiscardDialog = true
                                } else {
                                    onBack()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Anile", color = GwowGlassTokens.TextSecondary, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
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
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GwowGlassTokens.PrimaryIndigo),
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

        // ==============================================================
        // Discard Confirmation Dialog
        // ==============================================================
        if (showDiscardDialog) {
            AlertDialog(
                onDismissRequest = { showDiscardDialog = false },
                title = { Text("Kite san sove?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Ou gen chanjman ou poko sove sou piblikasyon sa a. Èske w vle abandone chanjman sa yo?",
                        fontSize = 13.sp,
                        color = GwowGlassTokens.TextSecondary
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

@Composable
private fun FeedActionItem(
    icon: ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = GwowGlassTokens.TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = GwowGlassTokens.TextSecondary
        )
    }
}

/**
 * Clean, borderless section card container in harmonious soft surface tone (#F8FAFC).
 */
@Composable
private fun EditSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFFF8FAFC),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = GwowGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = GwowGlassTokens.TextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = GwowGlassTokens.TextSecondary
                    )
                }
            }

            content()
        }
    }
}
