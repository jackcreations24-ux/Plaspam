package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.VoiceDraftData
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User

@Composable
internal fun ConversationListLazyBody(
    listState: LazyListState,
    isViewingArchived: Boolean,
    archivedConversations: List<Conversation>,
    unreadArchivedCount: Int,
    filteredConversations: List<Conversation>,
    effectiveStatuses: List<StatusItem>,
    currentUser: User,
    viewedStatusMap: Map<String, Boolean>,
    searchQuery: String,
    selectedCategory: ConversationCategory,
    selectedConversationIds: Set<String>,
    isSelectionMode: Boolean,
    onExitArchived: () -> Unit,
    onEnterArchived: () -> Unit,
    onAddStatus: () -> Unit,
    onSelectStatus: (String) -> Unit,
    onResetFilters: () -> Unit,
    onConversationTap: (Conversation) -> Unit,
    onConversationLongClick: (String) -> Unit,
    onAvatarClick: ((User) -> Unit)?,
    customInfoProvider: (String) -> ContactCustomInfo = { ContactCustomInfo() },
    draftProvider: (String) -> String = { "" },
    voiceDraftProvider: (String) -> VoiceDraftData? = { null }
) {
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag(if (isViewingArchived) "archived_conversation_list" else "conversation_list"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 110.dp)
    ) {
        if (isViewingArchived) {
            if (archivedConversations.isEmpty()) {
                item(key = "archived_empty_state") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp, start = 32.dp, end = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Archive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Pa gen konvèsasyon ki achive",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Peze lontan sou yon konvèsasyon nan lis chat la pou achive li.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TextButton(onClick = onExitArchived) {
                            Text("Retounen nan lis chat la")
                        }
                    }
                }
            } else {
                items(archivedConversations.distinctBy { it.id }, key = { "arch_${it.id}" }) { conv ->
                    ConversationRowItem(
                        conversation = conv,
                        onClick = { onConversationTap(conv) },
                        onAvatarClick = { onAvatarClick?.invoke(conv.participant) },
                        isSelected = conv.id in selectedConversationIds,
                        isSelectionMode = isSelectionMode,
                        onLongClick = { onConversationLongClick(conv.id) },
                        customContactInfo = customInfoProvider(conv.id),
                        draftText = draftProvider(conv.id),
                        voiceDraft = voiceDraftProvider(conv.id)
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                        thickness = 0.5.dp
                    )
                }
            }
        } else {
            if (searchQuery.isBlank() && selectedCategory != ConversationCategory.GROUPS) {
                item(key = "stories_carousel") {
                    ChatStoriesCarousel(
                        statuses = effectiveStatuses,
                        currentUser = currentUser,
                        viewedStatusMap = viewedStatusMap,
                        onAddStatus = onAddStatus,
                        onSelectStatus = onSelectStatus
                    )
                }
            }

            if (archivedConversations.isNotEmpty() && searchQuery.isBlank() && selectedCategory == ConversationCategory.ALL) {
                item(key = "archived_banner") {
                    ArchivedConversationsBanner(
                        archivedCount = archivedConversations.size,
                        unreadArchivedCount = unreadArchivedCount,
                        onClick = onEnterArchived
                    )
                }
            }

            if (filteredConversations.isEmpty()) {
                item(key = "empty_state") {
                    if (archivedConversations.isNotEmpty() && searchQuery.isBlank() && selectedCategory == ConversationCategory.ALL) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp, start = 32.dp, end = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Tout konvèsasyon ou yo achive",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Peze banyè Achive anlè a pou wè oswa retire yo nan achiv.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        ChatListEmptyState(
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            onReset = onResetFilters
                        )
                    }
                }
            } else {
                val pinnedItems = if (searchQuery.isBlank() && selectedCategory == ConversationCategory.ALL) {
                    filteredConversations.filter { it.isPinned }
                } else emptyList()
                val standardItems = if (searchQuery.isBlank() && selectedCategory == ConversationCategory.ALL) {
                    filteredConversations.filter { !it.isPinned }
                } else filteredConversations

                if (pinnedItems.isNotEmpty()) {
                    item(key = "header_pinned") {
                        SectionHeaderLabel(title = "Epingle", icon = Icons.Default.PushPin, count = pinnedItems.size)
                    }
                    items(pinnedItems.distinctBy { it.id }, key = { "pin_${it.id}" }) { conv ->
                        ConversationRowItem(
                            conversation = conv,
                            onClick = { onConversationTap(conv) },
                            onAvatarClick = { onAvatarClick?.invoke(conv.participant) },
                            isSelected = conv.id in selectedConversationIds,
                            isSelectionMode = isSelectionMode,
                            onLongClick = { onConversationLongClick(conv.id) },
                            customContactInfo = customInfoProvider(conv.id),
                            draftText = draftProvider(conv.id),
                            voiceDraft = voiceDraftProvider(conv.id)
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                            thickness = 0.5.dp
                        )
                    }
                }

                if (standardItems.isNotEmpty()) {
                    if (pinnedItems.isNotEmpty()) {
                        item(key = "header_all") {
                            SectionHeaderLabel(
                                title = "Tout konvèsasyon yo",
                                icon = Icons.AutoMirrored.Filled.Chat,
                                count = standardItems.size
                            )
                        }
                    }
                    items(standardItems.distinctBy { it.id }, key = { it.id }) { conv ->
                        ConversationRowItem(
                            conversation = conv,
                            onClick = { onConversationTap(conv) },
                            onAvatarClick = { onAvatarClick?.invoke(conv.participant) },
                            isSelected = conv.id in selectedConversationIds,
                            isSelectionMode = isSelectionMode,
                            onLongClick = { onConversationLongClick(conv.id) },
                            customContactInfo = customInfoProvider(conv.id),
                            draftText = draftProvider(conv.id),
                            voiceDraft = voiceDraftProvider(conv.id)
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }
}
