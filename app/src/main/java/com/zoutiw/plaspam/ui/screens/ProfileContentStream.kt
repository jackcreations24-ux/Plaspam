package com.zoutiw.plaspam.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.ui.components.PostCard
import com.zoutiw.plaspam.ui.components.ProfileBlockedUserBanner
import com.zoutiw.plaspam.ui.components.ProfileStudioBoard
import com.zoutiw.plaspam.ui.components.SkeletonPostCard
import com.zoutiw.plaspam.ui.components.SkeletonProfileHeader

@Composable
internal fun ProfileContentStream(
    isLoading: Boolean,
    user: User,
    displayUser: User,
    currentUser: User,
    isOwnProfile: Boolean,
    coverUrl: String,
    customLocation: String,
    customProfession: String,
    effectiveRole: UserRole,
    privacySettings: UserPrivacySettings,
    userEmail: String,
    userPhone: String,
    isTargetUserBlocked: Boolean,
    activeBlockRecord: BlockedUserRecord?,
    blockedUsersCount: Int,
    revealBlockedPostsTemporarily: Boolean,
    onToggleRevealBlockedPosts: () -> Unit,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onBack: (() -> Unit)?,
    onOpenSettings: (() -> Unit)?,
    onOpenPrivacySettings: (() -> Unit)?,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    onChangeCoverClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onAvatarCameraClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenStudioBoard: () -> Unit,
    onBlockUserClick: () -> Unit,
    onUnblockUserClick: (String) -> Unit,
    onReportUserClick: (User) -> Unit,
    onOpenBlockedUsersList: () -> Unit,
    friendsCountText: String,
    followingCountText: String,
    groupsCountText: String,
    postsCountText: String,
    savedCountText: String,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    effectiveUserPosts: List<Post>,
    activeGridPosts: List<Post>,
    gridRows: List<List<Post>>,
    liveSessions: List<LiveRoomSession>,
    onLike: (Post) -> Unit,
    onComment: (Post) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    onOpenAuthorProfile: (String) -> Unit,
    onStartEditPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onSelectPreviewPost: (Post) -> Unit
) {
    val context = LocalContext.current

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
            item(key = "profile_header_identity") {
                ProfileHeaderAndIdentitySection(
                    user = displayUser,
                    coverUrl = coverUrl,
                    location = customLocation,
                    profession = customProfession,
                    isOnline = if (isOwnProfile) !isTargetUserBlocked else (displayUser.isOnline && !isTargetUserBlocked),
                    isOwnProfile = isOwnProfile,
                    userRole = effectiveRole,
                    privacySettings = privacySettings,
                    userEmail = if (isOwnProfile) userEmail else "",
                    userPhone = userPhone,
                    isTargetUserBlocked = isTargetUserBlocked,
                    blockedUsersCount = blockedUsersCount,
                    onBack = onBack,
                    showOverflowMenu = showOverflowMenu,
                    onToggleOverflowMenu = onToggleOverflowMenu,
                    onOpenSettings = if (isOwnProfile) onOpenSettings else null,
                    onOpenPrivacySettings = if (isOwnProfile) onOpenPrivacySettings else null,
                    onLockSession = if (isOwnProfile) onLockSession else ({}),
                    onLogout = if (isOwnProfile) onLogout else ({}),
                    onChangeCoverClick = onChangeCoverClick,
                    onAvatarClick = onAvatarClick,
                    onAvatarCameraClick = onAvatarCameraClick,
                    onEditProfileClick = onEditProfileClick,
                    onFollowToggle = {
                        if (isTargetUserBlocked) {
                            onUnblockUserClick(displayUser.id)
                        } else {
                            val wasFollowing = displayUser.isFollowing
                            onFollowAuthor(displayUser.id, wasFollowing)
                            val label = displayUser.name.ifBlank { "@${displayUser.username}" }
                            Toast.makeText(
                                context,
                                if (!wasFollowing) "Kounye a ou ap swiv $label" else "Ou pa swiv $label ankò",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onOpenStudioBoard = if (isOwnProfile) onOpenStudioBoard else ({}),
                    onBlockUserClick = onBlockUserClick,
                    onReportUserClick = { onReportUserClick(displayUser) },
                    onOpenBlockedUsersList = onOpenBlockedUsersList
                )
            }

            if (!isOwnProfile && isTargetUserBlocked) {
                item(key = "profile_blocked_user_banner") {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileBlockedUserBanner(
                        targetUser = user,
                        blockReason = activeBlockRecord?.reason.orEmpty(),
                        revealBlockedPosts = revealBlockedPostsTemporarily,
                        onToggleRevealPosts = onToggleRevealBlockedPosts,
                        onUnblockClick = { onUnblockUserClick(user.id) },
                        onReportClick = { onReportUserClick(user) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item(key = "profile_statistics") {
                Spacer(modifier = Modifier.height(12.dp))
                ProfileStatisticsPanel(
                    friendsCount = friendsCountText,
                    followingCount = followingCountText,
                    groupsCount = groupsCountText,
                    postsCount = postsCountText,
                    savedCount = savedCountText,
                    isOwnProfile = isOwnProfile,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (!isTargetUserBlocked || revealBlockedPostsTemporarily) {
                item(key = "profile_content_tabs") {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileContentTabsRow(
                        selectedTabIndex = selectedTab,
                        onSelectTab = onSelectTab,
                        isOwnProfile = isOwnProfile,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (selectedTab == 0) {
                    if (effectiveUserPosts.isEmpty()) {
                        item(key = "profile_empty_state_posts") {
                            ProfileEmptyTabState(selectedTabIndex = 0, isOwnProfile = isOwnProfile)
                        }
                    } else {
                        items(
                            items = effectiveUserPosts,
                            key = { post -> "profile_native_post_${post.id}" }
                        ) { post ->
                            PostCard(
                                post = post,
                                showDescription = true,
                                onLike = onLike,
                                onComment = onComment,
                                onSave = onSave,
                                onShare = onShare,
                                onFollowAuthor = onFollowAuthor,
                                onOpenWatchMode = onOpenWatchMode,
                                onOpenKnowledge = onOpenKnowledge,
                                onOpenAuthorProfile = { authorId ->
                                    if (authorId != user.id) {
                                        onOpenAuthorProfile(authorId)
                                    }
                                },
                                currentUserId = currentUser.id,
                                onEditPost = if (isOwnProfile && post.author.id == user.id) onStartEditPost else null,
                                onDeletePost = if (isOwnProfile && post.author.id == user.id) onDeletePost else null
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                } else if (selectedTab == 1 || (isOwnProfile && selectedTab == 2)) {
                    if (activeGridPosts.isEmpty()) {
                        item(key = "profile_empty_state") {
                            ProfileEmptyTabState(selectedTabIndex = selectedTab, isOwnProfile = isOwnProfile)
                        }
                    } else {
                        items(
                            items = gridRows,
                            key = { row -> "grid_row_${selectedTab}_${row.firstOrNull()?.id ?: "empty"}" }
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
                                                    else -> onSelectPreviewPost(post)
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
                } else if (isOwnProfile && selectedTab == 3) {
                    item(key = "profile_studio_board") {
                        ProfileStudioBoard(
                            currentUser = user,
                            userPosts = effectiveUserPosts,
                            liveSessions = liveSessions,
                            onEditPost = onStartEditPost,
                            onDeletePost = onDeletePost,
                            onToggleVisibility = { },
                            onOpenPayouts = { }
                        )
                    }
                }
            }
        }
    }
}
