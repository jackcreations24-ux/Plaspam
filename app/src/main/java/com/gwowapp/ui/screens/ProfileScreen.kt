package com.gwowapp.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.gwowapp.data.mock.MockProfileData
import com.gwowapp.data.model.AppSettings
import com.gwowapp.data.model.Comment
import com.gwowapp.data.model.Post
import com.gwowapp.data.model.PostType
import com.gwowapp.data.model.User
import com.gwowapp.data.settings.SettingsManager
import com.gwowapp.ui.components.PostCard
import com.gwowapp.ui.components.PostCommentsBottomSheet
import com.gwowapp.ui.components.SkeletonPostCard
import com.gwowapp.ui.components.SkeletonProfileHeader
import com.gwowapp.ui.theme.GwowEmerald

private enum class ProfileContentTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    POSTS("Pòs", Icons.Filled.GridView, Icons.Filled.GridView, "profile_tab_posts"),
    MEDIA("Medya", Icons.Filled.Image, Icons.Outlined.Image, "profile_tab_media"),
    SAVED("Sove", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "profile_tab_saved")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    user: User,
    allPosts: List<Post>,
    isBiometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (name: String, username: String, bio: String, interests: List<String>) -> Unit,
    onLike: (Post) -> Unit,
    onComment: (Post) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    settingsManager: SettingsManager? = null,
    appSettings: AppSettings = AppSettings(),
    onOpenSettings: (() -> Unit)? = null,
    isOwnProfile: Boolean = true,
    onBack: (() -> Unit)? = null,
    onOpenAuthorProfile: (String) -> Unit = {},
    onEditPost: (Post, String, String) -> Unit = { _, _, _ -> },
    onDeletePost: (Post) -> Unit = {},
    currentUser: User = user,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditProfileSheet by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = onBack != null) {
        onBack?.invoke()
    }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var selectedPreviewPost by remember { mutableStateOf<Post?>(null) }
    var activeCommentPost by remember { mutableStateOf<Post?>(null) }
    var editingPost by remember { mutableStateOf<Post?>(null) }
    var editPostTitle by remember { mutableStateOf("") }
    var editPostContent by remember { mutableStateOf("") }
    var viewingAvatarFull by remember { mutableStateOf(false) }

    val profileMeta = remember(user) { MockProfileData.getMetadataForUser(user) }
    var customCoverUri by rememberSaveable(user.id) { mutableStateOf<String?>(null) }
    var customLocation by rememberSaveable(user.id) { mutableStateOf(profileMeta.location) }
    var customProfession by rememberSaveable(user.id) { mutableStateOf(profileMeta.profession) }

    val coverUrl = customCoverUri ?: profileMeta.coverUrl

    // Android Zero-Permission Photo Picker for Cover Image
    val coverPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            customCoverUri = uri.toString()
        } else {
            // In development/emulator environment where gallery may be empty, cycle sample cover
            val nextIdx = (MockProfileData.alternateCoverUrls.indexOf(coverUrl) + 1) %
                MockProfileData.alternateCoverUrls.size
            customCoverUri = MockProfileData.alternateCoverUrls[nextIdx]
        }
    }

    // Form state for Edit Profile Sheet
    var editName by remember(user.name) { mutableStateOf(user.name) }
    var editUsername by remember(user.username) { mutableStateOf(user.username) }
    var editBio by remember(user.bio) { mutableStateOf(user.bio) }
    var editLocation by remember(customLocation) { mutableStateOf(customLocation) }
    var editProfession by remember(customProfession) { mutableStateOf(customProfession) }
    var editInterests by remember(user.interests) { mutableStateOf(user.interests.joinToString(", ")) }

    // Real user posts from repository + isolated interactive preview fallback when user has no authored posts yet
    val realUserPosts = remember(allPosts, user) {
        allPosts.filter { it.author.id == user.id }.map { it.copy(author = user) }
    }
    var localPreviewPosts by remember(user.id) {
        mutableStateOf(MockProfileData.getPreviewPostsForUser(user))
    }
    val effectiveUserPosts = remember(realUserPosts, localPreviewPosts, user) {
        val syncedPreviewPosts = localPreviewPosts.map { it.copy(author = user) }
        if (realUserPosts.isEmpty()) {
            syncedPreviewPosts
        } else {
            val realIds = realUserPosts.map { it.id }.toSet()
            realUserPosts + syncedPreviewPosts.filter { it.id !in realIds }
        }
    }

    val mediaPosts = remember(effectiveUserPosts) {
        effectiveUserPosts.filter {
            it.type == PostType.IMAGE || it.type == PostType.VIDEO || it.thumbnailUrl.isNotBlank() || it.mediaUrl.isNotBlank()
        }
    }

    val savedPosts = remember(allPosts, localPreviewPosts) {
        val realSaved = allPosts.filter { it.isSaved }
        realSaved.ifEmpty { localPreviewPosts.filter { it.isSaved } }
    }

    val activeGridPosts = remember(selectedTab, mediaPosts, savedPosts) {
        when (selectedTab) {
            1 -> mediaPosts
            else -> savedPosts
        }
    }

    val gridRows = remember(activeGridPosts) {
        activeGridPosts.chunked(3)
    }

    // Statistics calculation using real data when available and preview metadata fallback
    val friendsCountText = remember(user.followersCount, profileMeta) {
        val count = if (user.followersCount > 0) user.followersCount else profileMeta.friendsCount
        MockProfileData.formatCompactCount(count)
    }
    val groupsCountText = remember(profileMeta) {
        MockProfileData.formatCompactCount(profileMeta.groupsCount)
    }
    val postsCountText = remember(realUserPosts.size, profileMeta) {
        val count = if (realUserPosts.isNotEmpty()) realUserPosts.size else profileMeta.totalPostsCount
        MockProfileData.formatCompactCount(count)
    }
    val savedCountText = remember(allPosts, profileMeta) {
        val realSavedCount = allPosts.count { it.isSaved }
        val count = if (realSavedCount > 1) realSavedCount else profileMeta.savedCount
        MockProfileData.formatCompactCount(count)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen")
    ) {
        // ==================================================
        // UNIFIED EDGE-TO-EDGE SCROLLABLE PROFILE CONTENT
        // (Cover starts at y = 0.dp directly behind native status bar)
        // ==================================================
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_lazy_column"),
            contentPadding = PaddingValues(top = 0.dp, bottom = 104.dp)
        ) {
            if (isLoading) {
                item(key = "skeleton_header") {
                    SkeletonProfileHeader()
                }
                item(key = "skeleton_card_1") {
                    SkeletonPostCard()
                }
            } else {
                // ==================================================
                // SECTIONS A, B, C, D, E — FULL-BLEED COVER UP TO
                // NATIVE STATUS BAR, OVERLAPPING AVATAR, IDENTITY,
                // AND SINGLE "Edit Pwofil" BUTTON
                // ==================================================
                item(key = "profile_header_identity") {
                    ProfileHeaderAndIdentitySection(
                        user = user,
                        coverUrl = coverUrl,
                        location = customLocation,
                        profession = customProfession,
                        isOnline = profileMeta.isOnline,
                        isOwnProfile = isOwnProfile,
                        onBack = onBack,
                        showOverflowMenu = showOverflowMenu,
                        onToggleOverflowMenu = { showOverflowMenu = it },
                        onOpenSettings = onOpenSettings,
                        onLockSession = onLockSession,
                        onLogout = onLogout,
                        onChangeCoverClick = {
                            coverPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onAvatarClick = { viewingAvatarFull = true },
                        onEditProfileClick = { showEditProfileSheet = true },
                        onFollowToggle = { onFollowAuthor(user.id, !user.isFollowing) }
                    )
                }

                // ==================================================
                // SECTION 5 — COMPACT STATISTICS PANEL
                // ==================================================
                item(key = "profile_statistics") {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileStatisticsPanel(
                        friendsCount = friendsCountText,
                        groupsCount = groupsCountText,
                        postsCount = postsCountText,
                        savedCount = savedCountText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // ==================================================
                // SECTION 6 — PROFILE CONTENT TABS (Pòs, Medya, Sove)
                // ==================================================
                item(key = "profile_content_tabs") {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileContentTabsRow(
                        selectedTabIndex = selectedTab,
                        onSelectTab = { selectedTab = it },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // ==================================================
                // SECTION 7 — TAB CONTENT:
                // - Tab 0 ("Pòs"): Real native GwowApp PostCard stream
                // - Tab 1 ("Medya") & Tab 2 ("Sove"): 3-Column Media Grid
                // ==================================================
                if (selectedTab == 0) {
                    if (effectiveUserPosts.isEmpty()) {
                        item(key = "profile_empty_state_posts") {
                            ProfileEmptyTabState(selectedTabIndex = 0)
                        }
                    } else {
                        items(
                            items = effectiveUserPosts,
                            key = { post -> "profile_native_post_${post.id}" }
                        ) { post ->
                            PostCard(
                                post = post,
                                showDescription = true,
                                onLike = { targetPost ->
                                    onLike(targetPost)
                                    localPreviewPosts = localPreviewPosts.map { p ->
                                        if (p.id == targetPost.id) {
                                            p.copy(
                                                isLiked = !p.isLiked,
                                                likesCount = if (p.isLiked) (p.likesCount - 1).coerceAtLeast(0) else p.likesCount + 1
                                            )
                                        } else p
                                    }
                                },
                                onComment = { targetPost ->
                                    onComment(targetPost)
                                    activeCommentPost = targetPost
                                },
                                onSave = { targetPost ->
                                    onSave(targetPost)
                                    localPreviewPosts = localPreviewPosts.map { p ->
                                        if (p.id == targetPost.id) p.copy(isSaved = !p.isSaved) else p
                                    }
                                },
                                onShare = onShare,
                                onFollowAuthor = onFollowAuthor,
                                onOpenWatchMode = onOpenWatchMode,
                                onOpenKnowledge = onOpenKnowledge,
                                onOpenAuthorProfile = { authorId ->
                                    if (authorId != user.id) {
                                        onOpenAuthorProfile(authorId)
                                    }
                                },
                                onEditPost = if (isOwnProfile && post.author.id == user.id) {
                                    { targetPost ->
                                        editingPost = targetPost
                                        editPostTitle = targetPost.title
                                        editPostContent = targetPost.content
                                    }
                                } else null,
                                onDeletePost = if (isOwnProfile && post.author.id == user.id) {
                                    { targetPost ->
                                        onDeletePost(targetPost)
                                        localPreviewPosts = localPreviewPosts.filterNot { it.id == targetPost.id }
                                    }
                                } else null
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                } else {
                    if (activeGridPosts.isEmpty()) {
                        item(key = "profile_empty_state") {
                            ProfileEmptyTabState(selectedTabIndex = selectedTab)
                        }
                    } else {
                        items(
                            items = gridRows,
                            key = { row -> "grid_row_${selectedTab}_${row.first().id}" }
                        ) { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (colIndex in 0 until 3) {
                                    val post = rowItems.getOrNull(colIndex)
                                    if (post != null) {
                                        ProfileMediaGridTile(
                                            post = post,
                                            onClick = {
                                                when (post.type) {
                                                    PostType.VIDEO -> onOpenWatchMode(post)
                                                    PostType.KNOWLEDGE -> onOpenKnowledge(post)
                                                    else -> selectedPreviewPost = post
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.88f)
                                                .testTag("profile_grid_tile_${post.id}")
                                        )
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================================================
        // EDIT PROFILE MODAL SHEET (Reusing existing update flow)
        // ==================================================
        if (showEditProfileSheet) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { showEditProfileSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Edit Pwofil",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { showEditProfileSheet = false }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Fèmen")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Non konplè") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editUsername,
                            onValueChange = { editUsername = it },
                            label = { Text("Non itilizatè (@username)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = editLocation,
                                onValueChange = { editLocation = it },
                                label = { Text("Kote w ye") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = editProfession,
                                onValueChange = { editProfession = it },
                                label = { Text("Pwofesyon") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Biyografi") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editInterests,
                            onValueChange = { editInterests = it },
                            label = { Text("Enterè (separe pa vigil)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val tags = editInterests.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                customLocation = editLocation.trim()
                                customProfession = editProfession.trim()
                                onUpdateProfile(
                                    editName.trim().ifEmpty { user.name },
                                    editUsername.trim().removePrefix("@").ifEmpty { user.username },
                                    editBio.trim(),
                                    tags
                                )
                                showEditProfileSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_btn")
                        ) {
                            Text("Sove Chanjman yo", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(76.dp))
                    }
                }
            }
        }

        // Native PostCommentsBottomSheet when tapping "Kòmante" on a PostCard in the Pòs tab
        activeCommentPost?.let { target ->
            val livePost = effectiveUserPosts.find { it.id == target.id }
                ?: allPosts.find { it.id == target.id }
                ?: target
            val comments = commentsMap[livePost.id] ?: emptyList()
            PostCommentsBottomSheet(
                post = livePost,
                comments = comments,
                onDismissRequest = { activeCommentPost = null },
                onAddComment = { postId, text, parentId ->
                    onAddComment(postId, text, parentId)
                    localPreviewPosts = localPreviewPosts.map { p ->
                        if (p.id == postId) p.copy(commentsCount = p.commentsCount + 1) else p
                    }
                },
                onLikeComment = { commentId -> onLikeComment(livePost.id, commentId) },
                onReactComment = { commentId, reaction -> onReactComment(livePost.id, commentId, reaction) },
                onUserClick = { authorId ->
                    activeCommentPost = null
                    if (authorId != user.id) {
                        onOpenAuthorProfile(authorId)
                    }
                },
                currentUser = currentUser
            )
        }

        // Edit Post Modal Sheet when tapping "Edite piblikasyon" in the centralized PostCard 3-dot menu
        editingPost?.let { postToEdit ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { editingPost = null },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Edite Piblikasyon",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { editingPost = null }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Fèmen")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = editPostTitle,
                            onValueChange = { editPostTitle = it },
                            label = { Text("Tit piblikasyon an") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = editPostContent,
                            onValueChange = { editPostContent = it },
                            label = { Text("Kontni / Deskripsyon") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val updatedTitle = editPostTitle.trim()
                                val updatedContent = editPostContent.trim()
                                onEditPost(postToEdit, updatedTitle, updatedContent)
                                localPreviewPosts = localPreviewPosts.map { p ->
                                    if (p.id == postToEdit.id) {
                                        p.copy(title = updatedTitle, content = updatedContent)
                                    } else p
                                }
                                editingPost = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_edited_post_btn")
                        ) {
                            Text("Sove Piblikasyon", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(76.dp))
                    }
                }
            }
        }

        // Fullscreen Media / Post Viewer Dialog when tapping a photo tile
        val previewPost = selectedPreviewPost
        if (previewPost != null) {
            ProfilePostPreviewDialog(
                post = previewPost,
                onDismiss = { selectedPreviewPost = null },
                onLike = {
                    onLike(previewPost)
                    localPreviewPosts = localPreviewPosts.map { p ->
                        if (p.id == previewPost.id) {
                            p.copy(
                                isLiked = !p.isLiked,
                                likesCount = if (p.isLiked) (p.likesCount - 1).coerceAtLeast(0) else p.likesCount + 1
                            )
                        } else p
                    }
                    selectedPreviewPost = previewPost.copy(
                        isLiked = !previewPost.isLiked,
                        likesCount = if (previewPost.isLiked) (previewPost.likesCount - 1).coerceAtLeast(0) else previewPost.likesCount + 1
                    )
                },
                onComment = {
                    selectedPreviewPost = null
                    onComment(previewPost)
                    activeCommentPost = previewPost
                },
                onSave = {
                    onSave(previewPost)
                    localPreviewPosts = localPreviewPosts.map { p ->
                        if (p.id == previewPost.id) p.copy(isSaved = !p.isSaved) else p
                    }
                    selectedPreviewPost = previewPost.copy(isSaved = !previewPost.isSaved)
                },
                onShare = {
                    selectedPreviewPost = null
                    onShare(previewPost)
                },
                onFollowAuthor = onFollowAuthor,
                onOpenWatchMode = {
                    selectedPreviewPost = null
                    onOpenWatchMode(it)
                },
                onOpenKnowledge = {
                    selectedPreviewPost = null
                    onOpenKnowledge(it)
                }
            )
        }

        // Fullscreen Avatar Viewer Dialog when tapping the profile avatar
        if (viewingAvatarFull) {
            Dialog(
                onDismissRequest = { viewingAvatarFull = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.94f))
                        .clickable { viewingAvatarFull = false },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = user.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                    IconButton(
                        onClick = { viewingAvatarFull = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(20.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTopAppBar(
    onBack: (() -> Unit)?,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button with 48dp accessible touch target and translucent dark pill background over cover
        Surface(
            onClick = { onBack?.invoke() },
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.45f),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(38.dp)
                .testTag("profile_back_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retounen",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        // GwowApp Brand Wordmark ("Gwow" in White + "App" in Primary over cover top scrim)
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Gwow")
                }
                withStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("App")
                }
            },
            fontSize = 20.sp,
            letterSpacing = (-0.5).sp,
            modifier = Modifier
                .weight(1f)
                .testTag("profile_brand_wordmark")
        )

        // Overflow Menu Button (Strictly no duplicate Edit Profile action inside)
        Box {
            Surface(
                onClick = { onToggleOverflowMenu(true) },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .testTag("profile_overflow_menu_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Plis opsyon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { onToggleOverflowMenu(false) }
            ) {
                if (onOpenSettings != null) {
                    DropdownMenuItem(
                        text = { Text("Paramèt") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onOpenSettings()
                        },
                        modifier = Modifier.testTag("settings_btn")
                    )
                }
                DropdownMenuItem(
                    text = { Text("Bloke Sesyon") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        onToggleOverflowMenu(false)
                        onLockSession()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Dekonekte") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    onClick = {
                        onToggleOverflowMenu(false)
                        onLogout()
                    }
                )
            }
        }
    }
}

/**
 * Sections A, B, C, D, and E:
 * Edge-to-Edge Rectangular Cover Image (extending up to the native status bar and flush with left/right screen edges),
 * Overlaid Top Bar, Overlapping Lower-Left Avatar, Identity Block, and Single "Edit Pwofil" Action.
 *
 * Spatial Coordinate System:
 * - Cover width: 100% full screen width (0.dp horizontal padding, sharp corners, no rounding)
 * - Cover height: 216.dp starting at y = 0.dp (extending behind the native status bar)
 * - Avatar diameter: 112.dp, starting at 16.dp from screen left edge, top at 160.dp (overlapping cover by 56.dp and extending 56.dp below cover)
 * - Identity block: placed to the right of the avatar (start = 136.dp, end = 16.dp) directly below the cover (top = 224.dp)
 * - Biography: placed below both the avatar and metadata row with 16.dp horizontal padding.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileHeaderAndIdentitySection(
    user: User,
    coverUrl: String,
    location: String,
    profession: String,
    isOnline: Boolean,
    isOwnProfile: Boolean,
    onBack: (() -> Unit)?,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    onChangeCoverClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onFollowToggle: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // 1. Full-Bleed Rectangular Cover Image (216.dp height, flush left/right/top, no rounded corners)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = "Foto kouvèti pwofil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("profile_cover_image")
                )

                // Top gradient scrim so native status bar (signal, battery) and top bar icons remain crisp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.52f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Overlaid Top App Bar (positioned right below the native status bar)
                ProfileTopAppBar(
                    onBack = onBack,
                    showOverflowMenu = showOverflowMenu,
                    onToggleOverflowMenu = onToggleOverflowMenu,
                    onOpenSettings = onOpenSettings,
                    onLockSession = onLockSession,
                    onLogout = onLogout,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Subtle bottom-right camera button for changing cover photo
                if (isOwnProfile) {
                    Surface(
                        onClick = onChangeCoverClick,
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 10.dp)
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .testTag("profile_cover_camera_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Chanje foto kouvèti",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 2. Identity Row (Name, Verified Badge, @username, Single "Edit Pwofil" Button, and Metadata)
            // Positioned directly below the 216.dp cover, to the right of the 112.dp avatar (16.dp + 112.dp + 8.dp = 136.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 224.dp, start = 136.dp, end = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Name + Verified Badge + @username
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    lineHeight = 22.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("profile_display_name")
                            )
                            if (user.isVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verifye",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .testTag("profile_verified_badge")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(1.dp))

                        Text(
                            text = "@${user.username}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_username")
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // SECTION E — SINGLE "Edit Pwofil" BUTTON (or Follow button when viewing another user)
                    if (isOwnProfile) {
                        Button(
                            onClick = onEditProfileClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(34.dp)
                                .testTag("edit_profile_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Edit Pwofil",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else {
                        Button(
                            onClick = onFollowToggle,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (user.isFollowing) {
                                    MaterialTheme.colorScheme.surfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                contentColor = if (user.isFollowing) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimary
                                }
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(34.dp)
                                .testTag("follow_creator_btn")
                        ) {
                            Text(
                                text = if (user.isFollowing) "Ap Swiv" else "+ Swiv",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Location & Profession Compact Metadata Row
                val hasLocation = location.isNotBlank()
                val hasProfession = profession.isNotBlank()
                if (hasLocation || hasProfession) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (hasLocation) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = location,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (hasLocation && hasProfession) {
                            Text(
                                text = "|",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                        }

                        if (hasProfession) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Work,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = profession,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 3. Avatar Overlapping the Lower-Left Edge of the Cover (112.dp diameter)
            Box(
                modifier = Modifier
                    .padding(start = 16.dp, top = 160.dp)
                    .size(112.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background)
                        .border(
                            width = 3.5.dp,
                            color = MaterialTheme.colorScheme.background,
                            shape = CircleShape
                        )
                        .padding(3.dp)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable { onAvatarClick() }
                        .testTag("profile_avatar_image")
                ) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = "Foto pwofil ${user.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Online status dot at bottom-right of avatar
                if (isOnline) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 6.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.background)
                            .padding(2.5.dp)
                            .background(GwowEmerald, CircleShape)
                            .testTag("profile_online_indicator")
                    )
                }
            }
        }

        // 4. Biography Row (Placed cleanly below the identity/avatar overlap area)
        if (user.bio.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = user.bio,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("profile_bio_text")
            )
        }
    }
}

/**
 * Section 5 — Compact Statistics Panel (Zanmi, Gwoup, Pòs, Sove)
 */
@Composable
private fun ProfileStatisticsPanel(
    friendsCount: String,
    groupsCount: String,
    postsCount: String,
    savedCount: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_statistics_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileStatisticMetricItem(
                icon = Icons.Default.People,
                value = friendsCount,
                label = "Zanmi",
                modifier = Modifier.weight(1f)
            )

            ProfileStatisticDivider()

            ProfileStatisticMetricItem(
                icon = Icons.Default.Groups,
                value = groupsCount,
                label = "Gwoup",
                modifier = Modifier.weight(1f)
            )

            ProfileStatisticDivider()

            ProfileStatisticMetricItem(
                icon = Icons.Default.Image,
                value = postsCount,
                label = "Pòs",
                modifier = Modifier.weight(1f)
            )

            ProfileStatisticDivider()

            ProfileStatisticMetricItem(
                icon = Icons.Default.Bookmark,
                value = savedCount,
                label = "Sove",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProfileStatisticMetricItem(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileStatisticDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    )
}

/**
 * Section 6 — Profile Content Tabs Row
 * Strictly displays ONLY: Pòs, Medya, Sove. (No Estati tab).
 */
@Composable
private fun ProfileContentTabsRow(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = ProfileContentTab.entries
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_tabs_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = selectedTabIndex == index
            Surface(
                onClick = { onSelectTab(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                },
                border = if (isSelected) {
                    null
                } else {
                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(40.dp)
                    .testTag(tab.testTag)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = null,
                        tint = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Section 7 — Individual Media Grid Tile
 */
@Composable
private fun ProfileMediaGridTile(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUrl = post.thumbnailUrl.ifBlank {
        post.mediaUrl.ifBlank {
            "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80"
        }
    }
    val isVideo = post.type == PostType.VIDEO

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = post.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Bottom dark scrim for crisp metric readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f)
                        )
                    )
                )
        )

        // Bottom-left media type indicator + view count, Bottom-right heart + likes count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = if (isVideo) Icons.Default.PlayArrow else Icons.Default.Image,
                    contentDescription = if (isVideo) "Videyo" else "Foto",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = MockProfileData.formatCompactCount(post.viewsCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Renmen",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = MockProfileData.formatCompactCount(post.likesCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ProfileEmptyTabState(selectedTabIndex: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = when (selectedTabIndex) {
                0 -> Icons.Default.GridView
                1 -> Icons.Default.Image
                else -> Icons.Default.BookmarkBorder
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = when (selectedTabIndex) {
                0 -> "Ou poko pibliye okenn pòs."
                1 -> "Ou poko gen okenn foto oswa videyo nan medya w."
                else -> "Ou poko sove okenn kontni nan achiv ou."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfilePostPreviewDialog(
    post: Post,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) { }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                            .testTag("close_post_preview_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = Color.White
                        )
                    }
                }

                PostCard(
                    post = post,
                    showDescription = true,
                    onLike = { onLike() },
                    onComment = { onComment() },
                    onSave = { onSave() },
                    onShare = { onShare() },
                    onFollowAuthor = onFollowAuthor,
                    onOpenWatchMode = onOpenWatchMode,
                    onOpenKnowledge = onOpenKnowledge,
                    onOpenAuthorProfile = { onDismiss() }
                )
            }
        }
    }
}
