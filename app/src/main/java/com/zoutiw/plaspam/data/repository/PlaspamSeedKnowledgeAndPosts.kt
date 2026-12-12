package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.KnowledgeContent
import com.zoutiw.plaspam.data.model.StatusItem

internal fun buildInitialPlaspamStatuses(): List<StatusItem> = emptyList()

internal fun registerPlaspamKnowledgeBlueprints(knowledgeDetailsMap: MutableMap<String, KnowledgeContent>) {
    // Clean state: zero pre-seeded knowledge classes
}

internal suspend fun seedPlaspamPostsAndCommentsIfNeeded(
    context: Context,
    dao: PlaspamDao
): Map<String, List<Comment>> {
    // Clean state: zero pre-seeded posts or comments
    return emptyMap()
}
