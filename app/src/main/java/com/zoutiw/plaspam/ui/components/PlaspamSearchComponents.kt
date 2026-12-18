package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType

enum class PlaspamSearchFilter(val label: String) {
    ALL("Tout"),
    VIDEOS("Videyo"),
    KNOWLEDGE("Konesans"),
    CREATORS("Kreyatè"),
    TEXT("Tèks")
}

/**
 * Plaspam Official Search Experience Body (Chips, History, Trending, Live Video Cards, Channels)
 */
@Composable
fun PlaspamSearchContent(
    posts: List<Post>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectPost: (Post) -> Unit,
    onSelectKnowledge: (Post) -> Unit,
    onSelectAuthor: (String) -> Unit,
    onOpenVoiceSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(PlaspamSearchFilter.ALL) }
    val recentSearches = remember {
        mutableStateListOf(
            "Finans ak envestisman",
            "Kreyasyon kontni videyo",
            "Devlopman aplikasyon",
            "Masterclass Plaspam"
        )
    }

    val trendingTopics = remember {
        listOf(
            "Entèlijans Atifisyèl",
            "Monetizasyon Konesans",
            "#Plaspam",
            "Podcasting Ayisyen",
            "Biznis sou Entènèt",
            "Teknoloji 2026"
        )
    }

    val trimmedQuery = searchQuery.trim().lowercase()
    val cleanTagQuery = trimmedQuery.removePrefix("#")
    val filteredPosts = remember(posts, trimmedQuery, selectedFilter) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            posts.filter { p ->
                val matchesQuery = p.title.lowercase().contains(trimmedQuery) ||
                    p.content.lowercase().contains(trimmedQuery) ||
                    p.author.name.lowercase().contains(trimmedQuery) ||
                    p.author.username.lowercase().contains(trimmedQuery) ||
                    p.tags.any { tag ->
                        val normalizedTag = tag.trim().removePrefix("#").lowercase()
                        cleanTagQuery.isNotEmpty() && normalizedTag.contains(cleanTagQuery)
                    }

                val matchesCategory = when (selectedFilter) {
                    PlaspamSearchFilter.ALL -> true
                    PlaspamSearchFilter.VIDEOS -> p.type == PostType.VIDEO
                    PlaspamSearchFilter.KNOWLEDGE -> p.type == PostType.KNOWLEDGE
                    PlaspamSearchFilter.CREATORS -> true
                    PlaspamSearchFilter.TEXT -> p.type == PostType.TEXT
                }
                matchesQuery && matchesCategory
            }
        }
    }

    val matchedCreators = remember(posts, trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else posts.map { it.author }
            .distinctBy { it.id }
            .filter {
                it.name.lowercase().contains(trimmedQuery) ||
                    it.username.lowercase().contains(trimmedQuery) ||
                    it.bio.lowercase().contains(trimmedQuery)
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlaspamSearchFilter.values().forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = filter.label,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = null,
                    modifier = Modifier.testTag("search_filter_${filter.name.lowercase()}")
                )
            }
        }

        if (trimmedQuery.isEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("plaspam_search_idle_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (recentSearches.isNotEmpty()) {
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rechèch Resan",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                TextButton(onClick = { recentSearches.clear() }) {
                                    Text("Efase tout", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                recentSearches.forEach { query ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onSearchQueryChange(query) }
                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = query,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { recentSearches.remove(query) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Efase",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tandans kounye a sou Plaspam",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            trendingTopics.forEach { topic ->
                                Surface(
                                    onClick = { onSearchQueryChange(topic) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("plaspam_search_results_list"),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "${filteredPosts.size + matchedCreators.size} rezilta pou \"$searchQuery\"",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                if (matchedCreators.isNotEmpty() && (selectedFilter == PlaspamSearchFilter.ALL || selectedFilter == PlaspamSearchFilter.CREATORS)) {
                    items(matchedCreators, key = { "creator_${it.id}" }) { creator ->
                        PlaspamChannelResultCard(
                            creator = creator,
                            onClick = { onSelectAuthor(creator.id) }
                        )
                    }
                }

                if (filteredPosts.isNotEmpty()) {
                    items(filteredPosts, key = { it.id }) { post ->
                        when (post.type) {
                            PostType.VIDEO -> PlaspamVideoResultCard(post = post, onClick = { onSelectPost(post) })
                            PostType.KNOWLEDGE -> PlaspamKnowledgeResultCard(post = post, onClick = { onSelectKnowledge(post) })
                            else -> PlaspamGeneralResultCard(post = post, onClick = { onSelectPost(post) })
                        }
                    }
                } else if (matchedCreators.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = "Pa gen okenn rezilta pou \"$searchQuery\"",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Eseye chanje mo rechèch la oswa chwazi yon lòt kategori.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
