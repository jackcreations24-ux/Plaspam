package com.gwowapp.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.gwowapp.data.model.PostType
import com.gwowapp.data.model.User
import com.gwowapp.ui.theme.GwowCyanAccent
import com.gwowapp.ui.theme.GwowEmerald
import com.gwowapp.ui.theme.GwowIndigoPrimary

/**
 * Beautiful Neumorphic Action Button with soft dual-tone highlight & 8.sp title
 */
@Composable
fun NeumorphicActionButton(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (isSelected) {
                        Brush.linearGradient(
                            listOf(
                                accentColor.copy(alpha = 0.28f),
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            )
                        )
                    }
                )
                .border(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    brush = if (isSelected) {
                        Brush.linearGradient(listOf(accentColor, accentColor.copy(alpha = 0.35f)))
                    } else {
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.25f)
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            fontSize = 8.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/**
 * Clean, Ultra-Professional Post Creation Modal Bottom Sheet for GwowApp
 * Step 1: Clean composer with single textarea and Neumorphic tools (Galeri, Konesans, Live, Tèks)
 * Step 2: Comprehensive Post Settings Screen opened via 'Kontinye'
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostBottomSheet(
    currentUser: User?,
    initialType: PostType = PostType.TEXT,
    onPublishPost: (
        title: String,
        content: String,
        price: Double,
        category: String,
        tags: List<String>,
        mediaUrl: String,
        type: PostType
    ) -> Unit,
    onStartLiveBroadcast: ((title: String, description: String, topicTag: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Navigation state: false = Composer, true = Post Settings
    var isSettingsView by remember { mutableStateOf(false) }
    var isLiveStudioConfigActive by remember { mutableStateOf(false) }

    // Editor state
    var contentText by remember { mutableStateOf("") }
    var activeTool by remember {
        mutableStateOf(
            when (initialType) {
                PostType.KNOWLEDGE -> "konesans"
                PostType.LIVE -> "live"
                else -> "text"
            }
        )
    }

    var liveTopicTag by remember { mutableStateOf("Masterclass Live") }
    var attachedImageUrl by remember {
        mutableStateOf(
            if (initialType == PostType.IMAGE) "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=800&q=80" else ""
        )
    }
    var attachedVideoUrl by remember {
        mutableStateOf(
            if (initialType == PostType.VIDEO) "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" else ""
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedImageUrl = uri.toString()
            Toast.makeText(context, "Imaj chwazi avèk siksè nan galeri a!", Toast.LENGTH_SHORT).show()
        }
    }

    // Post Settings State
    var audienceLevel by remember { mutableStateOf("Piblik") } // "Piblik", "Zanmi", "Prive"
    var accessLevel by remember { mutableStateOf("Tout moun gratis") } // "Tout moun gratis", "Abòne VIP", "Pay-per-view"
    var allowComments by remember { mutableStateOf(true) }
    var allowShares by remember { mutableStateOf(true) }
    var notifyFollowers by remember { mutableStateOf(true) }
    var postToStatus by remember { mutableStateOf(true) } // Status visibility switch (24h story)
    var isMonetized by remember { mutableStateOf(initialType == PostType.KNOWLEDGE) }
    var monetizationPrice by remember { mutableDoubleStateOf(19.99) }
    var customPriceInput by remember { mutableStateOf("19.99") }
    var postCategory by remember { mutableStateOf("Konesans & AI") }
    var enableWatermarkProtection by remember { mutableStateOf(true) }

    val canContinue = contentText.isNotBlank() || attachedImageUrl.isNotBlank() || attachedVideoUrl.isNotBlank() || activeTool == "konesans" || activeTool == "live"

    val publishAction = {
        val effectiveTitle = contentText.take(60).ifBlank {
            if (activeTool == "live") "${currentUser?.name ?: "Alexandre"} • Live Studio" else "Nouvo Piblikasyon Gwow"
        }

        if (activeTool == "live" && onStartLiveBroadcast != null) {
            onStartLiveBroadcast(
                effectiveTitle,
                contentText.ifBlank { "Sesyon an dirèk sou Gwow Live Room!" },
                liveTopicTag
            )
            onDismiss()
        } else {
            val finalPrice = if (isMonetized) {
                customPriceInput.toDoubleOrNull() ?: monetizationPrice
            } else {
                0.0
            }

            val finalType = when {
                activeTool == "live" -> PostType.LIVE
                isMonetized || activeTool == "konesans" -> PostType.KNOWLEDGE
                attachedImageUrl.isNotBlank() -> PostType.IMAGE
                attachedVideoUrl.isNotBlank() -> PostType.VIDEO
                else -> PostType.TEXT
            }

            onPublishPost(
                effectiveTitle,
                contentText,
                finalPrice,
                postCategory,
                listOf("Gwow", postCategory.replace(" ", "")),
                attachedImageUrl.ifBlank { attachedVideoUrl },
                finalType
            )

            val statusMsg = if (postToStatus) " ak Estati w" else ""
            Toast.makeText(context, "Piblikasyon afiche avèk siksè sou Gwow$statusMsg!", Toast.LENGTH_SHORT).show()
            onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
        }
    ) {
        if (activeTool == "live" && isLiveStudioConfigActive) {
            LiveStudioScreen(
                currentUser = currentUser,
                initialTitle = contentText,
                onBack = { isLiveStudioConfigActive = false },
                onContinueToLiveRoom = { config ->
                    if (onStartLiveBroadcast != null) {
                        onStartLiveBroadcast(
                            config.title,
                            contentText.ifBlank { config.hashtags.joinToString(" ") },
                            config.category
                        )
                        onDismiss()
                    } else {
                        publishAction()
                    }
                }
            )
        } else if (!isSettingsView) {
            // ==========================================
            // STEP 1: CLEAN COMPOSER VIEW
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 20.dp)
            ) {
                // 1. Header with Close, Title & "Kontinye" Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Kreye yon Piblikasyon",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // "Kontinye" Button in Header
                    Button(
                        onClick = {
                            if (canContinue) {
                                isSettingsView = true
                            }
                        },
                        enabled = canContinue,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GwowIndigoPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("composer_kontinye_btn")
                    ) {
                        Text(
                            text = "Kontinye",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Author Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                        contentDescription = "Avatar",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = currentUser?.name ?: "Alexandre Dupont",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (audienceLevel) {
                                    "Zanmi" -> Icons.Default.People
                                    "Prive" -> Icons.Default.Lock
                                    else -> Icons.Default.Public
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = audienceLevel,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. Single Clean Textarea (Border-free, comfortable, modern)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            if (contentText.isEmpty()) {
                                Text(
                                    text = when (activeTool) {
                                        "konesans" -> "Pataje sa moun pral aprann nan kou oswa masterclass sa a..."
                                        "live" -> "Ki tèm ou pral abòde nan emisyon live ou a jodi a?..."
                                        else -> "Kisa w ap panse jodi a? Pataje yon lide, analiz, oswa konesans..."
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.5.sp,
                                        lineHeight = 21.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                                )
                            }
                            BasicTextField(
                                value = contentText,
                                onValueChange = { contentText = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("composer_single_textarea")
                            )
                        }

                        // Media Preview (if attached)
                        if (attachedImageUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                AsyncImage(
                                    model = attachedImageUrl,
                                    contentDescription = "Foto atache",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { attachedImageUrl = "" },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(26.dp)
                                        .background(Color(0xAA000000), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Retire foto",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        // Mode indicator badge (if Konesans or Live is chosen)
                        if (activeTool == "konesans") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GwowCyanAccent.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = GwowCyanAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Mòd Konesans & Masterclass aktif (Monetizasyon pare)",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = GwowCyanAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        } else if (activeTool == "live") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF16082C),
                                border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Podcasts,
                                                contentDescription = null,
                                                tint = Color(0xFFFF1E8A),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Gwow Live Studio",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                        }
                                    }

                                    val composerCategories = listOf(
                                        "Nouvo Lang",
                                        "Levanjil",
                                        "Teknoloji & AI",
                                        "Biznis & Finans",
                                        "Konesans & Masterclass",
                                        "Podcast & Deba",
                                        "Mizik & Kilti",
                                        "Gaming & E-sport",
                                        "Sante & Byennèt",
                                        "Q&A VIP"
                                    )

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 210.dp)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        composerCategories.chunked(2).forEach { rowCats ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                rowCats.forEach { tag ->
                                                    val selected = liveTopicTag == tag
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = if (selected) Color(0xFFFF1E8A) else Color.White.copy(alpha = 0.08f),
                                                        border = BorderStroke(1.dp, if (selected) Color(0xFFFF1E8A) else Color.White.copy(alpha = 0.12f)),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable { liveTopicTag = tag }
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 8.dp, vertical = 7.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = tag,
                                                                color = Color.White,
                                                                fontSize = 11.sp,
                                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                                if (rowCats.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    if (onStartLiveBroadcast != null) {
                                        Button(
                                            onClick = {
                                                isLiveStudioConfigActive = true
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1E8A)),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(42.dp)
                                                .testTag("continue_to_live_studio_btn")
                                        ) {
                                            Icon(Icons.Default.Podcasts, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Kontinye • Parametre Live Studio",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                            thickness = 0.75.dp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // 4. Neumorphic Buttons inside the composer area with 8.sp titles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Galeri
                            NeumorphicActionButton(
                                icon = Icons.Default.PhotoLibrary,
                                label = "Galeri",
                                isSelected = attachedImageUrl.isNotBlank(),
                                accentColor = GwowEmerald,
                                onClick = {
                                    activeTool = "galeri"
                                    if (attachedImageUrl.isBlank()) {
                                        galleryLauncher.launch("image/*")
                                    } else {
                                        attachedImageUrl = ""
                                    }
                                }
                            )

                            // 2. Konesans
                            NeumorphicActionButton(
                                icon = Icons.Default.School,
                                label = "Konesans",
                                isSelected = activeTool == "konesans",
                                accentColor = GwowCyanAccent,
                                onClick = {
                                    activeTool = if (activeTool == "konesans") "text" else "konesans"
                                    isMonetized = (activeTool == "konesans")
                                }
                            )

                            // 3. Live
                            NeumorphicActionButton(
                                icon = Icons.Default.Podcasts,
                                label = "Live",
                                isSelected = activeTool == "live",
                                accentColor = Color(0xFFEF4444),
                                onClick = {
                                    activeTool = if (activeTool == "live") "text" else "live"
                                    Toast.makeText(context, "Mòd Live Streaming seleksyone", Toast.LENGTH_SHORT).show()
                                }
                            )

                            // 4. Tèks
                            NeumorphicActionButton(
                                icon = Icons.Default.TextFields,
                                label = "Tèks",
                                isSelected = activeTool == "text",
                                accentColor = Color(0xFF8B5CF6),
                                onClick = {
                                    activeTool = "text"
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // ==========================================
            // STEP 2: PROFESSIONAL POST SETTINGS SCREEN
            // ==========================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            ) {
                // Header with Back Arrow, Title & "Pibliye"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { isSettingsView = false },
                        modifier = Modifier
                            .size(32.dp)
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
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Button(
                        onClick = publishAction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GwowIndigoPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("publish_final_header_btn")
                    ) {
                        Text(
                            text = "Pibliye",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Post Content Preview Snippet
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentUser?.name ?: "Alexandre Dupont",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = contentText.ifBlank { "Piblikasyon san tit" },
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ========================================================
                // 1. POST VISIBILITY TOGGLE (Public / Friends / Private)
                // ========================================================
                SettingsSectionCard(
                    title = "Vizibilite Piblikasyon an",
                    subtitle = "Chwazi kiyès ki ka dekouvri epi wè pòs sa a sou Gwow",
                    icon = Icons.Default.Public
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        VisibilityOptionCard(
                            title = "Piblik (Tout Moun)",
                            description = "Nenpòt moun sou Gwow ak sou entènèt la ka wè piblikasyon sa a",
                            icon = Icons.Default.Public,
                            isSelected = audienceLevel == "Piblik",
                            onClick = { audienceLevel = "Piblik" }
                        )

                        VisibilityOptionCard(
                            title = "Zanmi Sèlman (Followers)",
                            description = "Sèlman moun k ap swiv ou oswa nan rezo w ka wè l",
                            icon = Icons.Default.People,
                            isSelected = audienceLevel == "Zanmi",
                            onClick = { audienceLevel = "Zanmi" }
                        )

                        VisibilityOptionCard(
                            title = "Prive (Ou Menm Sèlman)",
                            description = "Se ou menm sèlman ki gen aksè a piblikasyon sa a nan achiv ou",
                            icon = Icons.Default.Lock,
                            isSelected = audienceLevel == "Prive",
                            onClick = { audienceLevel = "Prive" }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ========================================================
                // 2. STATUS VISIBILITY SWITCH (Cross-post to 24h Story)
                // ========================================================
                SettingsSectionCard(
                    title = "Estati Gwow (24h Story)",
                    subtitle = "Pibliye kontni an dirèkteman nan sèk estati anlè feed la",
                    icon = Icons.Default.AutoStories
                ) {
                    Column {
                        SettingsToggleRow(
                            title = "Pibliye tou nan Estati mwen",
                            subtitle = "Piblikasyon an ap parèt otomatikman kòm istwa pandan 24 èdtan pou maksimize vizibilite",
                            checked = postToStatus,
                            onCheckedChange = { postToStatus = it }
                        )

                        if (postToStatus) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GwowCyanAccent.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, GwowCyanAccent.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.sweepGradient(listOf(GwowIndigoPrimary, GwowCyanAccent, GwowEmerald))
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoStories,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Bannè estati anime aktive pou 24 èdtan",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = GwowCyanAccent
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ========================================================
                // 3. MONETIZATION OPTIONS (Price, Watermark, Payout)
                // ========================================================
                SettingsSectionCard(
                    title = "Opsyon Monetizasyon",
                    subtitle = "Fè lajan ak konesans ou — mande yon peman pou debloke",
                    icon = Icons.Default.MonetizationOn
                ) {
                    Column {
                        SettingsToggleRow(
                            title = "Monetize piblikasyon sa a",
                            subtitle = "Mete yon pri pou itilizatè yo ka achte aksè a kontni sa a",
                            checked = isMonetized,
                            onCheckedChange = { isMonetized = it }
                        )

                        AnimatedVisibility(
                            visible = isMonetized,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = "Chwazi pri aksè a ($ USD) :",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Quick Price Selection Chips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(1.99, 4.99, 9.99, 19.99, 49.99).forEach { priceVal ->
                                        FilterChip(
                                            selected = monetizationPrice == priceVal,
                                            onClick = {
                                                monetizationPrice = priceVal
                                                customPriceInput = priceVal.toString()
                                            },
                                            label = { Text("$$priceVal", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Custom Price Input
                                OutlinedTextField(
                                    value = customPriceInput,
                                    onValueChange = {
                                        customPriceInput = it
                                        val p = it.toDoubleOrNull()
                                        if (p != null) monetizationPrice = p
                                    },
                                    label = { Text("Pri Koutim ($ USD)") },
                                    leadingIcon = {
                                        Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Content Category
                                OutlinedTextField(
                                    value = postCategory,
                                    onValueChange = { postCategory = it },
                                    label = { Text("Kategori kou / masterclass") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Digital Watermark Protection Toggle
                                SettingsToggleRow(
                                    title = "Pwoteksyon Watermark Dijital",
                                    subtitle = "Mete idantifyan lisans sou kontni pou anpeche pirataj ak kopye",
                                    checked = enableWatermarkProtection,
                                    onCheckedChange = { enableWatermarkProtection = it }
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Revenue Split Callout
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GwowEmerald.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, GwowEmerald.copy(alpha = 0.30f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Pri Vant : $${String.format("%.2f", monetizationPrice)} USD",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Revni w (85%) : $${String.format("%.2f", monetizationPrice * 0.85)} USD",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GwowEmerald
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Vèsman dirèk sou balans Gwow ou apre chak peman.",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ========================================================
                // 4. AKSÈ & PÈMISYON (Access Control & Permissions)
                // ========================================================
                SettingsSectionCard(
                    title = "Aksè & Entèraksyon",
                    subtitle = "Jere ki moun ki ka kominike ak piblikasyon an",
                    icon = Icons.Default.Security
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Tout moun gratis", "Abòne VIP").forEach { acc ->
                                FilterChip(
                                    selected = accessLevel == acc,
                                    onClick = { accessLevel = acc },
                                    label = { Text(acc, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        SettingsToggleRow(
                            title = "Pèmèt kòmantè sou piblikasyon an",
                            subtitle = "Itilizatè yo ka kite opinyon ak fidbak",
                            checked = allowComments,
                            onCheckedChange = { allowComments = it }
                        )

                        SettingsToggleRow(
                            title = "Pèmèt lòt moun pataje sa a",
                            subtitle = "Pèmèt moun reposte oswa voye pòs la nan mesaj",
                            checked = allowShares,
                            onCheckedChange = { allowShares = it }
                        )

                        SettingsToggleRow(
                            title = "Voye notifikasyon bay abòne yo",
                            subtitle = "Alète moun k ap swiv ou yo le pli vit ke w pibliye",
                            checked = notifyFollowers,
                            onCheckedChange = { notifyFollowers = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ========================================================
                // 5. FINAL PRIMARY PUBLISH BUTTON
                // ========================================================
                Button(
                    onClick = publishAction,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GwowIndigoPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("publish_post_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isMonetized) "Pibliye & Mete an Vant sou Gwow" else "Pibliye Piblikasyon an",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    )
                }
            }
        }
    }
}

/**
 * Reusable Card for Visibility selection option (Public, Friends, Private)
 */
@Composable
private fun VisibilityOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Icon(
                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Reusable Card container for Settings sections
 */
@Composable
private fun SettingsSectionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

/**
 * Reusable Toggle Switch Row for Settings
 */
@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = GwowIndigoPrimary
            )
        )
    }
}
