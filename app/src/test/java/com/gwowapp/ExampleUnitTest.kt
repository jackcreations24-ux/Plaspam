package com.gwowapp

import com.gwowapp.data.model.Comment
import com.gwowapp.data.model.User
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun commentText_under100Characters_doesNotNeedTruncation() {
    val shortText = "Kòmantè sa a trè kout e konpak."
    val isLong = shortText.length > 100
    assertFalse(isLong)
  }

  @Test
  fun commentText_over100Characters_truncatesAt100() {
    val longText = "Sa se yon kòmantè ki trè long kote otè a ap eksplike anpil detay sou kijan pou itilize aplikasyon an yon fason efikas."
    assertTrue(longText.length > 100)
    val truncated = longText.take(100).trimEnd() + "..."
    assertTrue(truncated.endsWith("..."))
    assertTrue(truncated.length <= 103)
  }

  @Test
  fun comment_reactionsCount_and_latestReaction() {
    val author = User(id = "u1", username = "tester", name = "Tester", avatarUrl = "", bio = "")
    val comment = Comment(
      id = "c1",
      postId = "p1",
      author = author,
      text = "Bèl atik!",
      likesCount = 3,
      reactions = mapOf("❤️" to 3, "🔥" to 2, "👏" to 1),
      latestReaction = "🔥"
    )

    assertEquals("🔥", comment.latestReaction)
    assertEquals(6, comment.totalReactionsCount)
  }
}
