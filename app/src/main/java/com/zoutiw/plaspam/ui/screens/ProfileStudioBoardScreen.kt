package com.zoutiw.plaspam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.ui.res.painterResource
import com.zoutiw.plaspam.ui.theme.PlaspamCategoryRegistry
import java.util.Locale

@Composable
fun ProfileStudioBoardScreen(
    currentUser: User,
    userPosts: List<Post>,
    onBack: () -> Unit,
    onEditPost: (Post, String, String, String) -> Unit, // post, title, content, thumbnailUrl
    onDeletePost: (Post) -> Unit,
    onToggleVisibility: (Post) -> Unit,
    onOpenPayoutSetup: () -> Unit, // Opens dedicated payout setup screen
    savedPaymentMethod: String,
    onEditPostAdvanced: ((Post, String, String, String, Double, List<String>, String, Boolean) -> Unit)? = null,
    liveSessions: List<LiveRoomSession> = emptyList(),
    transactionHistory: List<Triple<String, String, String>> = emptyList(),
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Pèfòmans, 1 = Kontwòl Kontni, 2 = Monetizasyon
    var showPayoutSuccessDialog by remember { mutableStateOf(false) }
    var fullScreenEditingPost by remember { mutableStateOf<Post?>(null) }

    // Full Screen Edit Post Page
    fullScreenEditingPost?.let { target ->
        StudioEditPostScreen(
            post = target,
            currentUser = currentUser,
            onBack = { fullScreenEditingPost = null },
            onSave = { updatedPost, title, content, thumb, price, tags, audience, isVisible ->
                if (onEditPostAdvanced != null) {
                    onEditPostAdvanced(updatedPost, title, content, thumb, price, tags, audience, isVisible)
                } else {
                    onEditPost(updatedPost, title, content, thumb)
                }
                fullScreenEditingPost = null
            },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    BackHandler {
        onBack()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_studio_board_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 0.dp, bottom = 48.dp)
        ) {
            // 1. Studio Header Top Bar
            item(key = "studio_top_bar") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .testTag("studio_back_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Retounen",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "Plaspam Studio Board",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "Jesyon Pèfòmans an Tan Reyèl & Monetizasyon",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2. Navigation Tabs (Pèfòmans, Kontwòl Kontni, Monetizasyon)
            item(key = "studio_tabs_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StudioScreenTabButton(
                        title = "Pèfòmans",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_analytics")
                    )
                    StudioScreenTabButton(
                        title = "Kontwòl Kontni",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_control")
                    )
                    StudioScreenTabButton(
                        title = "Monetizasyon",
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_monetization")
                    )
                }
            }

            // 3. Tab Content
            item(key = "studio_tab_content_body") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            StudioAnalyticsSection(
                                userPosts = userPosts,
                                liveSessions = liveSessions,
                                hostUserId = currentUser.id
                            )
                        }
                        1 -> {
                            StudioContentControlSection(
                                userPosts = userPosts,
                                onOpenEditPost = { post -> fullScreenEditingPost = post },
                                onEditPost = onEditPost,
                                onDeletePost = onDeletePost,
                                onToggleVisibility = onToggleVisibility
                            )
                        }
                        2 -> {
                            StudioMonetizationSection(
                                savedPaymentMethod = savedPaymentMethod,
                                liveSessions = liveSessions,
                                hostUserId = currentUser.id,
                                transactionHistory = transactionHistory,
                                onOpenPayouts = {
                                    if (savedPaymentMethod.isBlank() || savedPaymentMethod.contains("poko")) {
                                        onOpenPayoutSetup()
                                    } else {
                                        showPayoutSuccessDialog = true
                                    }
                                },
                                onChangePaymentMethod = onOpenPayoutSetup
                            )
                        }
                    }
                }
            }
        }
    }

    // Payout Success Confirmation Dialog
    if (showPayoutSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showPayoutSuccessDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF00C853),
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Demann Vèsman Siksè",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Demann vèsman lajan w lan voye ak siksè nan kont ou an: $savedPaymentMethod. Frè yo ap trete epi transfere nan 24è tan ki ap vini yo.",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPayoutSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("OK", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun StudioScreenTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StudioAnalyticsSection(
    userPosts: List<Post>,
    liveSessions: List<LiveRoomSession> = emptyList(),
    hostUserId: String = ""
) {
    val totalViews = userPosts.sumOf { it.viewsCount.coerceAtLeast(0) }
    val totalEngagement = userPosts.sumOf { (it.likesCount + it.commentsCount).coerceAtLeast(0) }
    val engagementRatePercent = if (totalViews > 0) {
        (totalEngagement * 100.0 / totalViews).coerceAtMost(100.0)
    } else {
        0.0
    }

    val userLives = remember(liveSessions, hostUserId) {
        if (hostUserId.isBlank()) liveSessions else liveSessions.filter { it.host.id == hostUserId }
    }
    val totalLives = userLives.size
    val totalLiveViewers = userLives.sumOf { it.viewerCount.coerceAtLeast(it.peakViewerCount).coerceAtLeast(0) }
    val peakConcurrent = userLives.maxOfOrNull { it.peakViewerCount.coerceAtLeast(0) } ?: 0
    val totalLiveLikes = userLives.sumOf { it.likesCount.coerceAtLeast(0) }
    val nowMs = System.currentTimeMillis()
    val totalLiveHours = userLives.sumOf { session ->
        if (session.startedAtMs > 0L) ((nowMs - session.startedAtMs).coerceAtLeast(0L)) / 3_600_000.0 else 0.0
    }
    val avgWatchMinutes = if (totalLives == 0) 0 else ((totalLiveHours * 60.0) / totalLives).toInt().coerceAtLeast(0)
    val liveEngagementPercent = if (totalLiveViewers > 0) {
        (totalLiveLikes * 100.0 / totalLiveViewers).coerceAtMost(100.0)
    } else {
        0.0
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live General Performance Card (Pèfomans Live Jeneral)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Podcasts, contentDescription = null, tint = Color(0xFFFF1E8A), modifier = Modifier.size(20.dp))
                        Text(text = "Pèfomans Jeneral Live", color = Color(0xFFFF1E8A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Text(text = "Dènye 30 Jou", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioStatItem(label = "Total Live", value = totalLives.toString(), modifier = Modifier.weight(1f))
                    StudioStatItem(label = "Lè Streaming", value = String.format(Locale.US, "%.1fh", totalLiveHours), modifier = Modifier.weight(1f))
                    StudioStatItem(
                        label = "Total Vizitè",
                        value = when {
                            totalLiveViewers >= 1_000_000 -> String.format(Locale.US, "%.1fM", totalLiveViewers / 1_000_000.0)
                            totalLiveViewers >= 1_000 -> String.format(Locale.US, "%.1fK", totalLiveViewers / 1_000.0)
                            else -> totalLiveViewers.toString()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioStatItem(label = "Peak Concurrent", value = String.format(Locale.US, "%,d", peakConcurrent), modifier = Modifier.weight(1f))
                    StudioStatItem(label = "Mwayèn Tan Gade", value = "$avgWatchMinutes min", modifier = Modifier.weight(1f))
                    StudioStatItem(
                        label = "Angajman Live",
                        value = if (totalLiveViewers == 0) "0%" else String.format(Locale.US, "%.1f%%", liveEngagementPercent),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("studio_stat_views_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Total Vyou (Views)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        text = String.format(Locale.US, "%,d", totalViews),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Text(
                        text = if (userPosts.isEmpty()) "Okenn pòs poko pibliye" else "${userPosts.size} piblikasyon reyèl",
                        color = if (totalViews > 0) Color(0xFF00C853) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier
                    .weight(1f)
                    .testTag("studio_stat_engagement_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Angajman (Engagement)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                    Text(
                        text = String.format(Locale.US, "%,d", totalEngagement),
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                    Text(
                        text = if (totalViews == 0) "To 0.0% (reyèl)" else String.format(Locale.US, "To %.1f%% reyèl", engagementRatePercent),
                        color = if (totalEngagement > 0) Color(0xFF00C853) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Rezilta Pèfòmans An Tan Reyèl",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Chak videyo ou pibliye ap swiv pa algoritm Plaspam pou optimize vizibilite yo epi ogmante chans pou w monetize kontni kiltirèl ou yo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.5.sp
                )
            }
        }
    }
}

@Composable
fun StudioStatItem(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = value, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun StudioContentControlSection(
    userPosts: List<Post>,
    onEditPost: (Post, String, String, String) -> Unit,
    onDeletePost: (Post) -> Unit,
    onToggleVisibility: (Post) -> Unit,
    onOpenEditPost: ((Post) -> Unit)? = null
) {
    var postToDelete by remember { mutableStateOf<Post?>(null) }
    var fallbackEditPost by remember { mutableStateOf<Post?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kontwòl Piblikasyon (${userPosts.size})",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "Viziblite • Miniyati • Edite",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        if (userPosts.isEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ou poko pibliye okenn kontni. Kreye premye pòs ou pou jere l isit la!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            userPosts.forEach { post ->
                StudioContentItemCard(
                    post = post,
                    onEdit = {
                        if (onOpenEditPost != null) {
                            onOpenEditPost(post)
                        } else {
                            fallbackEditPost = post
                        }
                    },
                    onDelete = { postToDelete = post },
                    onToggleVisibility = { onToggleVisibility(post) }
                )
            }
        }
    }

    postToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { postToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Konfimasyon Efase Pòs",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Èske w sèten ou vle efase piblikasyon sa a? Aksyon sa a pral retire l nèt nan sistèm nan epi li pa ka defèt.",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePost(target)
                        postToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Efase Nèt", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { postToDelete = null }) {
                    Text("Anile", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    fallbackEditPost?.let { editing ->
        StudioEditPostScreen(
            post = editing,
            currentUser = editing.author,
            onBack = { fallbackEditPost = null },
            onSave = { updatedPost, title, content, thumb, price, tags, audience, isVisible ->
                onEditPost(updatedPost, title, content, thumb)
                fallbackEditPost = null
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun StudioContentItemCard(
    post: Post,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleVisibility: () -> Unit
) {
    var isPublic by remember { mutableStateOf(true) }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("studio_content_item_${post.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEdit)
                ) {
                    if (post.thumbnailUrl.isNotEmpty() || post.mediaUrl.isNotEmpty()) {
                        if (post.type == com.zoutiw.plaspam.data.model.PostType.VIDEO) {
                            com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage(
                                videoUrl = post.mediaUrl,
                                customThumbnailUrl = post.thumbnailUrl,
                                contentDescription = post.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AsyncImage(
                                model = if (post.thumbnailUrl.isNotEmpty()) post.thumbnailUrl else post.mediaUrl,
                                contentDescription = post.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "Minyati",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (post.title.isNotEmpty()) post.title else post.content,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${post.viewsCount} Vyou • ${post.likesCount} Reyaksyon",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (isPublic) Color(0xFF00C853).copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = if (isPublic) "Piblik" else "Prive",
                                color = if (isPublic) Color(0xFF00C853) else Color.Red,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = {
                        isPublic = !isPublic
                        onToggleVisibility()
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isPublic) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Chanje Viziblite",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edite",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_post_btn_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Efase nèt",
                        tint = Color.Red.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StudioMonetizationSection(
    savedPaymentMethod: String,
    onOpenPayouts: () -> Unit,
    onChangePaymentMethod: () -> Unit,
    liveSessions: List<LiveRoomSession> = emptyList(),
    hostUserId: String = "",
    transactionHistory: List<Triple<String, String, String>> = emptyList()
) {
    val userLives = remember(liveSessions, hostUserId) {
        if (hostUserId.isBlank()) liveSessions else liveSessions.filter { it.host.id == hostUserId }
    }
    val totalDiamonds = userLives.sumOf { it.totalDiamondsEarned.coerceAtLeast(0) }
    val totalAvailableUsd = totalDiamonds * 0.125
    val pendingUsd = 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Detailed Live Revenue Breakdown Card (Detay Revni Live & Dyamèt)
        StudioLiveMonetizationBreakdownCard(totalDiamonds = totalDiamonds)

        // 1. Dashboard Balances Card (Edge-to-edge)
        Card(
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("monetization_dashboard_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tablo Balans & Revni",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Balans Total & Lajan ki poko disponib (Pending)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Balans Total",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Text(
                                text = String.format(Locale.US, "$%,.2f", totalAvailableUsd),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (totalAvailableUsd > 0.0) "Disponib pou vèsman" else "Poko gen balans disponib",
                                color = if (totalAvailableUsd > 0.0) Color(0xFF00C853) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Poko Disponib (Pending)",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                            Text(
                                text = String.format(Locale.US, "$%,.2f", pendingUsd),
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Okenn montan an atant",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Payment Method Info Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "Mòd Pèman Konfigire:",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            )
                            Text(
                                text = savedPaymentMethod.ifEmpty { "Okenn mòd pèman poko anrejistre" },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    TextButton(onClick = onChangePaymentMethod) {
                        Text(text = "Chanje", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = onOpenPayouts,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("request_payout_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachMoney,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Mande Vèsman (Payout) Monè",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // 2. Transaction History Detailed List
        Card(
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Istwa Tranzaksyon Peman",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "${transactionHistory.size} Tranzaksyon",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }

                if (transactionHistory.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Okenn tranzaksyon peman poko anrejistre.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    transactionHistory.forEach { (date, amount, method) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = method,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Dat: $date",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.5.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = amount,
                                    color = Color(0xFF00C853),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Resevwa",
                                    color = Color(0xFF00C853).copy(alpha = 0.8f),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Sponsor & Cultural Promotion Info Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Sponsor & Pwomosyon Kiltirèl",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Okenn kontra sponsor aktif poko anrejistre sou chèn ou an. Kontinye pibliye kontni reyèl pou debloke patenarya yo.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun StudioLiveMonetizationBreakdownCard(totalDiamonds: Int = 0) {
    val safeDiamonds = totalDiamonds.coerceAtLeast(0)
    val totalUsd = safeDiamonds * 0.125
    val totalUsdFormatted = String.format(Locale.US, "$%,.2f USD", totalUsd)
    val diamondsFormatted = "${String.format(Locale.US, "%,d", safeDiamonds)} 💎"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Diamond, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(20.dp))
                    Text(text = "Detay Revni Live & Dyamèt", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(text = "To: 1 💎 = $0.125 USD", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudioRevenueRow(category = "Kado Live & Sòt Kado Vityèl", amountUsd = totalUsdFormatted, diamonds = diamondsFormatted)
                StudioRevenueRow(category = "Badj Abòman Live (Subscriber Badges)", amountUsd = "$0.00 USD", diamonds = "0 💎")
                StudioRevenueRow(category = "PK Battle Bonus & Jiris Rewards", amountUsd = "$0.00 USD", diamonds = "0 💎")
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Total Revni Live Kimilatif", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = "$totalUsdFormatted ($diamondsFormatted)", color = Color(0xFFFFD700), fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun StudioRevenueRow(category: String, amountUsd: String, diamonds: String) {
    val categoryItem = PlaspamCategoryRegistry.resolve(category)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = categoryItem.drawableRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                contentScale = ContentScale.Fit
            )
            Text(text = category, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = amountUsd, color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(text = diamonds, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
    }
}

