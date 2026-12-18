package com.zoutiw.plaspam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User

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
