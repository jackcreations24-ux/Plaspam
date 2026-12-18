package com.zoutiw.plaspam

import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.screens.ChatDateTimelineFormatter
import com.zoutiw.plaspam.ui.screens.ChatTimelineItem
import com.zoutiw.plaspam.ui.screens.ChatTimelineSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ChatDateTimelineFormatterTest {

    private fun epochMillis(
        year: Int,
        monthOneBased: Int,
        day: Int,
        hour: Int = 12,
        minute: Int = 0,
        second: Int = 0,
        tz: TimeZone = TimeZone.getTimeZone("America/Port-au-Prince")
    ): Long {
        return Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthOneBased - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun msg(id: String, timestamp: Long, text: String = "Mesaj $id"): Message = Message(
        id = id,
        conversationId = "conv_1",
        senderId = "user_1",
        text = text,
        timestamp = timestamp,
        isOutgoing = true
    )

    @Test
    fun formatDateLabel_kreyol_todayYesterdayWeekdaySameYearAndPriorYear() {
        val tz = TimeZone.getTimeZone("America/Port-au-Prince")
        // Thursday, December 17, 2026 15:30
        val now = epochMillis(2026, 12, 17, 15, 30, 0, tz)

        assertEquals(
            "Jodi a",
            ChatDateTimelineFormatter.formatDateLabel(
                timestampMillis = epochMillis(2026, 12, 17, 0, 1, 0, tz),
                language = AppLanguage.KREYOL,
                nowMillis = now,
                timeZone = tz
            )
        )
        assertEquals(
            "Yè",
            ChatDateTimelineFormatter.formatDateLabel(
                timestampMillis = epochMillis(2026, 12, 16, 23, 59, 59, tz),
                language = AppLanguage.KREYOL,
                nowMillis = now,
                timeZone = tz
            )
        )
        // 2 days ago: Tuesday, Dec 15, 2026 -> "Madi"
        assertEquals(
            "Madi",
            ChatDateTimelineFormatter.formatDateLabel(
                timestampMillis = epochMillis(2026, 12, 15, 10, 0, 0, tz),
                language = AppLanguage.KREYOL,
                nowMillis = now,
                timeZone = tz
            )
        )
        // 6 days ago: Friday, Dec 11, 2026 -> "Vandredi"
        assertEquals(
            "Vandredi",
            ChatDateTimelineFormatter.formatDateLabel(
                timestampMillis = epochMillis(2026, 12, 11, 8, 0, 0, tz),
                language = AppLanguage.KREYOL,
                nowMillis = now,
                timeZone = tz
            )
        )
        // Same year (>= 7 days ago): Nov 14, 2026 -> "14 Novanm"
        assertEquals(
            "14 Novanm",
            ChatDateTimelineFormatter.formatDateLabel(
                timestampMillis = epochMillis(2026, 11, 14, 9, 0, 0, tz),
                language = AppLanguage.KREYOL,
                nowMillis = now,
                timeZone = tz
            )
        )
        // Prior year: Dec 25, 2025 -> "25 Desanm 2025"
        assertEquals(
            "25 Desanm 2025",
            ChatDateTimelineFormatter.formatDateLabel(
                timestampMillis = epochMillis(2025, 12, 25, 18, 0, 0, tz),
                language = AppLanguage.KREYOL,
                nowMillis = now,
                timeZone = tz
            )
        )
    }

    @Test
    fun formatDateLabel_supportsAllFourAppLanguages() {
        val tz = TimeZone.getTimeZone("UTC")
        val now = epochMillis(2026, 12, 17, 14, 0, 0, tz)
        val todayTs = epochMillis(2026, 12, 17, 9, 0, 0, tz)
        val yesterdayTs = epochMillis(2026, 12, 16, 20, 0, 0, tz)
        val priorYearTs = epochMillis(2025, 5, 18, 12, 0, 0, tz)

        assertEquals("Aujourd'hui", ChatDateTimelineFormatter.formatDateLabel(todayTs, AppLanguage.FRANCAIS, now, tz))
        assertEquals("Hier", ChatDateTimelineFormatter.formatDateLabel(yesterdayTs, AppLanguage.FRANCAIS, now, tz))
        assertEquals("18 mai 2025", ChatDateTimelineFormatter.formatDateLabel(priorYearTs, AppLanguage.FRANCAIS, now, tz))

        assertEquals("Today", ChatDateTimelineFormatter.formatDateLabel(todayTs, AppLanguage.ENGLISH, now, tz))
        assertEquals("Yesterday", ChatDateTimelineFormatter.formatDateLabel(yesterdayTs, AppLanguage.ENGLISH, now, tz))
        assertEquals("May 18, 2025", ChatDateTimelineFormatter.formatDateLabel(priorYearTs, AppLanguage.ENGLISH, now, tz))

        assertEquals("Hoy", ChatDateTimelineFormatter.formatDateLabel(todayTs, AppLanguage.ESPANOL, now, tz))
        assertEquals("Ayer", ChatDateTimelineFormatter.formatDateLabel(yesterdayTs, AppLanguage.ESPANOL, now, tz))
        assertEquals("18 de mayo de 2025", ChatDateTimelineFormatter.formatDateLabel(priorYearTs, AppLanguage.ESPANOL, now, tz))
    }

    @Test
    fun formatDateLabel_handlesMidnightLeapYearYearRolloverAndDstTransitions() {
        val nyTz = TimeZone.getTimeZone("America/New_York")

        // Leap year: Feb 29, 2024 vs Mar 1, 2024
        val mar1Leap = epochMillis(2024, 3, 1, 0, 5, 0, nyTz)
        val feb29Leap = epochMillis(2024, 2, 29, 23, 55, 0, nyTz)
        assertEquals("Yè", ChatDateTimelineFormatter.formatDateLabel(feb29Leap, AppLanguage.KREYOL, mar1Leap, nyTz))

        // Year rollover: Dec 31, 2025 vs Jan 1, 2026
        val jan1 = epochMillis(2026, 1, 1, 0, 1, 0, nyTz)
        val dec31 = epochMillis(2025, 12, 31, 23, 59, 0, nyTz)
        assertEquals("Yè", ChatDateTimelineFormatter.formatDateLabel(dec31, AppLanguage.KREYOL, jan1, nyTz))

        // DST Spring Forward in New York: Mar 8, 2026 (23-hour day) -> Mar 9, 2026
        val afterSpringDst = epochMillis(2026, 3, 9, 8, 0, 0, nyTz)
        val onSpringDst = epochMillis(2026, 3, 8, 0, 30, 0, nyTz)
        assertEquals("Yè", ChatDateTimelineFormatter.formatDateLabel(onSpringDst, AppLanguage.KREYOL, afterSpringDst, nyTz))

        // DST Fall Back in New York: Nov 1, 2026 (25-hour day) -> Nov 2, 2026
        val afterFallDst = epochMillis(2026, 11, 2, 8, 0, 0, nyTz)
        val onFallDst = epochMillis(2026, 11, 1, 0, 30, 0, nyTz)
        assertEquals("Yè", ChatDateTimelineFormatter.formatDateLabel(onFallDst, AppLanguage.KREYOL, afterFallDst, nyTz))
    }

    @Test
    fun formatDateLabel_handlesLegacyZeroOrNegativeTimestampsGracefully() {
        val tz = TimeZone.getTimeZone("UTC")
        val now = epochMillis(2026, 12, 17, 12, 0, 0, tz)

        assertEquals("Jodi a", ChatDateTimelineFormatter.formatDateLabel(0L, AppLanguage.KREYOL, now, tz))
        assertEquals("Jodi a", ChatDateTimelineFormatter.formatDateLabel(-5000L, AppLanguage.KREYOL, now, tz))
    }

    @Test
    fun buildTimelineSnapshot_groupsDaysAndMapsEveryIndexAccurately() {
        val tz = TimeZone.getTimeZone("America/Port-au-Prince")
        val now = epochMillis(2026, 12, 17, 16, 0, 0, tz)

        val emptySnapshot = ChatDateTimelineFormatter.buildTimelineSnapshot(emptyList(), AppLanguage.KREYOL, now, tz)
        assertEquals(ChatTimelineSnapshot.Empty, emptySnapshot)

        val messages = listOf(
            msg("m0", epochMillis(2025, 12, 25, 10, 0, 0, tz)), // Prior year
            msg("m1", epochMillis(2026, 12, 16, 9, 0, 0, tz)),  // Yesterday #1
            msg("m2", epochMillis(2026, 12, 16, 22, 30, 0, tz)), // Yesterday #2 (same separator)
            msg("m3", epochMillis(2026, 12, 17, 8, 0, 0, tz)),  // Today #1
            msg("m4", epochMillis(2026, 12, 17, 15, 45, 0, tz)) // Today #2 (same separator)
        )

        val snapshot = ChatDateTimelineFormatter.buildTimelineSnapshot(messages, AppLanguage.KREYOL, now, tz)

        // Expected items:
        // 0: DateSeparator("25 Desanm 2025")
        // 1: MessageEntry(m0)
        // 2: DateSeparator("Yè")
        // 3: MessageEntry(m1)
        // 4: MessageEntry(m2)
        // 5: DateSeparator("Jodi a")
        // 6: MessageEntry(m3)
        // 7: MessageEntry(m4)
        assertEquals(8, snapshot.items.size)

        val sep0 = snapshot.items[0] as ChatTimelineItem.DateSeparator
        assertEquals("25 Desanm 2025", sep0.dateLabel)
        assertEquals(20251225L, sep0.dayKey)

        val sep1 = snapshot.items[2] as ChatTimelineItem.DateSeparator
        assertEquals("Yè", sep1.dateLabel)
        assertEquals(20261216L, sep1.dayKey)

        val sep2 = snapshot.items[5] as ChatTimelineItem.DateSeparator
        assertEquals("Jodi a", sep2.dateLabel)
        assertEquals(20261217L, sep2.dayKey)

        // Verify exact messageId -> LazyColumn index mapping
        assertEquals(1, snapshot.listIndexForMessageId("m0"))
        assertEquals(3, snapshot.listIndexForMessageId("m1"))
        assertEquals(4, snapshot.listIndexForMessageId("m2"))
        assertEquals(6, snapshot.listIndexForMessageId("m3"))
        assertEquals(7, snapshot.listIndexForMessageId("m4"))
        assertEquals(-1, snapshot.listIndexForMessageId("missing"))

        // Verify exact visibleMessageIndex -> LazyColumn index mapping
        assertEquals(1, snapshot.listIndexForVisibleMessageIndex(0))
        assertEquals(3, snapshot.listIndexForVisibleMessageIndex(1))
        assertEquals(4, snapshot.listIndexForVisibleMessageIndex(2))
        assertEquals(6, snapshot.listIndexForVisibleMessageIndex(3))
        assertEquals(7, snapshot.listIndexForVisibleMessageIndex(4))
        assertEquals(-1, snapshot.listIndexForVisibleMessageIndex(99))

        // Verify all stable keys are distinct
        val uniqueKeys = snapshot.items.map { it.stableKey }.toSet()
        assertEquals(snapshot.items.size, uniqueKeys.size)
        assertTrue(snapshot.items[6] is ChatTimelineItem.MessageEntry)
    }

    @Test
    fun millisUntilNextLocalMidnight_returnsAccuratePositiveDuration() {
        val tz = TimeZone.getTimeZone("UTC")
        val almostMidnight = epochMillis(2026, 12, 17, 23, 59, 50, tz)
        val remaining = ChatDateTimelineFormatter.millisUntilNextLocalMidnight(almostMidnight, tz)
        assertEquals(10_000L, remaining)
    }
}
