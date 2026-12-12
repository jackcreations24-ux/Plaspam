package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.Conversation

internal fun buildInitialPlaspamConversations(): List<Conversation> {
    return emptyList()
}

internal suspend fun seedPlaspamMessagesAndNotifications(dao: PlaspamDao) {
    // Clean state: zero pre-seeded messages or notifications
}
