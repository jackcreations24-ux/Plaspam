package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.CommentSortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostCommentsBottomSheetTest {

    private val user1 = User(id = "user_1", username = "jeandupont", name = "Jean Dupont", avatarUrl = "", bio = "Dev")
    private val user2 = User(id = "user_2", username = "marieclaire", name = "Marie Claire", avatarUrl = "", bio = "Designer")

    @Test
    fun testCommentRepliesAndReactionsCalculation() {
        val reply1 = Comment(
            id = "reply_1",
            postId = "post_1",
            author = user2,
            text = "Premye repons",
            parentCommentId = "comment_1"
        )
        val reply2 = Comment(
            id = "reply_2",
            postId = "post_1",
            author = user1,
            text = "Dezyèm repons",
            parentCommentId = "comment_1"
        )
        val parentComment = Comment(
            id = "comment_1",
            postId = "post_1",
            author = user1,
            text = "Kòmantè prensipal",
            likesCount = 5,
            replies = listOf(reply1, reply2)
        )

        assertEquals(2, parentComment.replies.size)
        assertEquals(5, parentComment.totalReactionsCount)
        assertEquals("user_1", parentComment.author.id)
    }

    @Test
    fun testCommentSortingOptions() {
        val commentOld = Comment(
            id = "c1",
            postId = "p1",
            author = user1,
            text = "Old",
            timestamp = 1000L,
            likesCount = 2
        )
        val commentNew = Comment(
            id = "c2",
            postId = "p1",
            author = user2,
            text = "New",
            timestamp = 5000L,
            likesCount = 10
        )
        val comments = listOf(commentOld, commentNew)

        val newestSorted = comments.sortedByDescending { it.timestamp }
        assertEquals("c2", newestSorted.first().id)

        val oldestSorted = comments.sortedBy { it.timestamp }
        assertEquals("c1", oldestSorted.first().id)

        val relevantSorted = comments.sortedByDescending { it.likesCount }
        assertEquals("c2", relevantSorted.first().id)
    }

    @Test
    fun testAuthorProfileNavigationSimulation() {
        var navigatedUserId: String? = null
        var isSheetClosed = false

        val onDismissSheet: () -> Unit = { isSheetClosed = true }
        val onUserClick: (String) -> Unit = { id -> navigatedUserId = id }

        val comment = Comment(
            id = "c100",
            postId = "p1",
            author = user2,
            text = "Kòmantè tès"
        )

        // Simulate click
        onDismissSheet()
        onUserClick(comment.author.id)

        assertTrue(isSheetClosed)
        assertEquals("user_2", navigatedUserId)
    }

    @Test
    fun testTypingIndicatorBubbleState() {
        val user = user1
        fun computeTypingState(text: String, replyingComment: Comment?): Pair<Boolean, String> {
            val isWriting = text.trim().isNotEmpty()
            val label = if (replyingComment != null) "ap reponn @${replyingComment.author.name}..." else "ap ekri yon kòmantè..."
            return Pair(isWriting, label)
        }

        // When text is blank, typing indicator is not active
        val emptyState = computeTypingState("", null)
        org.junit.Assert.assertFalse(emptyState.first)

        val whitespaceState = computeTypingState("   ", null)
        org.junit.Assert.assertFalse(whitespaceState.first)

        // When real comment is being written
        val realCommentState = computeTypingState("Mwen renmen analiz sa a", null)
        assertTrue(realCommentState.first)
        assertEquals("ap ekri yon kòmantè...", realCommentState.second)

        // When replying to a real comment
        val replyingState = computeTypingState("Dakò avè w", Comment(id = "c1", postId = "p1", author = user2, text = "Hello"))
        assertTrue(replyingState.first)
        assertEquals("ap reponn @Marie Claire...", replyingState.second)
    }
}

