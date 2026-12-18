package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType

@Composable
fun KnowledgeScreen(
    posts: List<Post>,
    onPurchaseKnowledge: (Post) -> Unit,
    onCreateKnowledge: (title: String, content: String, price: Double, category: String, tags: List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    var selectedKnowledgePost by remember { mutableStateOf<Post?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val knowledgePosts = remember(posts) { posts.filter { it.type == PostType.KNOWLEDGE } }
    val purchasedPosts = remember(knowledgePosts) { knowledgePosts.filter { it.isPurchased } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Eksplore Konesans (${knowledgePosts.size})", fontWeight = FontWeight.SemiBold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Achte / Debloke (${purchasedPosts.size})", fontWeight = FontWeight.SemiBold) }
                )
            }

            val displayList = if (selectedTab == 0) knowledgePosts else purchasedPosts

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("knowledge_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (displayList.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (selectedTab == 0) "Pa gen kontni konesans pou kounye a." else "Ou poko achte okenn kontni konesans. Eksplore katalòg la!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(displayList.distinctBy { it.id }, key = { it.id }) { post ->
                        KnowledgePostItemCard(
                            post = post,
                            onSelect = { selectedKnowledgePost = post }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showCreateDialog = true },
            icon = { Icon(imageVector = Icons.Default.Add, contentDescription = "Kreye") },
            text = { Text("Mete Konesans an Vant", fontWeight = FontWeight.Bold) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_knowledge_fab")
        )

        selectedKnowledgePost?.let { post ->
            KnowledgeDetailBottomSheet(
                post = post,
                onDismiss = { selectedKnowledgePost = null },
                onPurchaseConfirmed = {
                    onPurchaseKnowledge(post)
                    selectedKnowledgePost = post.copy(isPurchased = true)
                }
            )
        }

        if (showCreateDialog) {
            CreateKnowledgeBottomSheet(
                onDismiss = { showCreateDialog = false },
                onPublish = onCreateKnowledge
            )
        }
    }
}
