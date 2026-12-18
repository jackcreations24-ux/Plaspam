package com.zoutiw.plaspam.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.model.AppLanguage
import com.zoutiw.plaspam.data.model.Message
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

/**
 * Sealed representation of items rendered in the private chat timeline.
 * Separates date dividers from message bubbles with stable keys and content types.
 */
sealed class ChatTimelineItem {
    abstract val stableKey: String
    abstract val dayKey: Long
    abstract val dateLabel: String

    data class DateSeparator(
        override val dayKey: Long,
        override val dateLabel: String,
        val epochMillis: Long
    ) : ChatTimelineItem() {
        override val stableKey: String = "chat_date_sep_$dayKey"
    }

    data class MessageEntry(
        val message: Message,
        override val dayKey: Long,
        override val dateLabel: String
    ) : ChatTimelineItem() {
        override val stableKey: String = message.id
    }
}

/**
 * Immutable snapshot of grouped chat timeline entries along with exact LazyColumn
 * index lookup tables so search navigation, reply jumps, and deep links always land
 * on the exact message index even when date headers are interspersed.
 */
data class ChatTimelineSnapshot(
    val items: List<ChatTimelineItem>,
    val messageIdToListIndex: Map<String, Int>,
    val visibleMessageIndexToListIndex: Map<Int, Int>
) {
    fun listIndexForMessageId(messageId: String): Int = messageIdToListIndex[messageId] ?: -1

    fun listIndexForVisibleMessageIndex(visibleIndex: Int): Int =
        visibleMessageIndexToListIndex[visibleIndex] ?: -1

    companion object {
        val Empty = ChatTimelineSnapshot(
            items = emptyList(),
            messageIdToListIndex = emptyMap(),
            visibleMessageIndexToListIndex = emptyMap()
        )
    }
}

/**
 * Production-grade date grouping & localization engine for Plaspam private chat.
 * Uses local calendar day arithmetic (Gregorian Julian Day Number) to remain 100% accurate
 * across DST transitions, midnight boundaries, leap years, and timezone changes.
 */
object ChatDateTimelineFormatter {

    private val kreyolWeekdays = arrayOf(
        "Dimanch", "Lendi", "Madi", "Mèkredi", "Jedi", "Vandredi", "Samdi"
    )
    private val frenchWeekdays = arrayOf(
        "Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"
    )
    private val englishWeekdays = arrayOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    )
    private val spanishWeekdays = arrayOf(
        "Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado"
    )

    private val kreyolMonths = arrayOf(
        "Janvye", "Fevriye", "Mas", "Avril", "Me", "Jen",
        "Jiyè", "Out", "Septanm", "Oktòb", "Novanm", "Desanm"
    )
    private val frenchMonths = arrayOf(
        "janvier", "février", "mars", "avril", "mai", "juin",
        "juillet", "août", "septembre", "octobre", "novembre", "décembre"
    )
    private val englishMonths = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    private val spanishMonths = arrayOf(
        "enero", "febrero", "marzo", "abril", "mayo", "junio",
        "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
    )

    fun buildTimelineSnapshot(
        messages: List<Message>,
        language: AppLanguage = AppLanguage.KREYOL,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): ChatTimelineSnapshot {
        if (messages.isEmpty()) return ChatTimelineSnapshot.Empty

        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val nowYear = nowCal.get(Calendar.YEAR)
        val nowMonth = nowCal.get(Calendar.MONTH)
        val nowDay = nowCal.get(Calendar.DAY_OF_MONTH)
        val nowJdn = toJulianDayNumber(nowYear, nowMonth + 1, nowDay)

        val msgCal = Calendar.getInstance(timeZone)
        val items = ArrayList<ChatTimelineItem>(messages.size + 8)
        val idToIndex = HashMap<String, Int>(messages.size)
        val visibleIdxToIndex = HashMap<Int, Int>(messages.size)
        val labelCache = HashMap<Long, String>()

        var lastDayKey: Long? = null

        messages.forEachIndexed { visibleIdx, message ->
            val safeTimestamp = if (message.timestamp > 0L) message.timestamp else nowMillis
            msgCal.timeInMillis = safeTimestamp

            val year = msgCal.get(Calendar.YEAR)
            val month = msgCal.get(Calendar.MONTH)
            val day = msgCal.get(Calendar.DAY_OF_MONTH)
            val dayOfWeek = msgCal.get(Calendar.DAY_OF_WEEK) // 1 = Sunday .. 7 = Saturday
            val dayKey = (year.toLong() * 10_000L) + ((month + 1).toLong() * 100L) + day.toLong()

            val dateLabel = labelCache.getOrPut(dayKey) {
                val msgJdn = toJulianDayNumber(year, month + 1, day)
                val dayDiff = nowJdn - msgJdn
                formatDateLabel(
                    dayDiff = dayDiff,
                    year = year,
                    monthZeroBased = month,
                    dayOfMonth = day,
                    dayOfWeek = dayOfWeek,
                    sameYear = year == nowYear,
                    language = language
                )
            }

            if (dayKey != lastDayKey) {
                items.add(
                    ChatTimelineItem.DateSeparator(
                        dayKey = dayKey,
                        dateLabel = dateLabel,
                        epochMillis = safeTimestamp
                    )
                )
                lastDayKey = dayKey
            }

            val listIndex = items.size
            items.add(
                ChatTimelineItem.MessageEntry(
                    message = message,
                    dayKey = dayKey,
                    dateLabel = dateLabel
                )
            )
            idToIndex[message.id] = listIndex
            visibleIdxToIndex[visibleIdx] = listIndex
        }

        return ChatTimelineSnapshot(
            items = items,
            messageIdToListIndex = idToIndex,
            visibleMessageIndexToListIndex = visibleIdxToIndex
        )
    }

    fun formatDateLabel(
        timestampMillis: Long,
        language: AppLanguage = AppLanguage.KREYOL,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val safeTimestamp = if (timestampMillis > 0L) timestampMillis else nowMillis
        val nowCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val msgCal = Calendar.getInstance(timeZone).apply { timeInMillis = safeTimestamp }

        val nowYear = nowCal.get(Calendar.YEAR)
        val nowJdn = toJulianDayNumber(
            nowYear,
            nowCal.get(Calendar.MONTH) + 1,
            nowCal.get(Calendar.DAY_OF_MONTH)
        )
        val msgYear = msgCal.get(Calendar.YEAR)
        val msgMonth = msgCal.get(Calendar.MONTH)
        val msgDay = msgCal.get(Calendar.DAY_OF_MONTH)
        val msgJdn = toJulianDayNumber(msgYear, msgMonth + 1, msgDay)

        return formatDateLabel(
            dayDiff = nowJdn - msgJdn,
            year = msgYear,
            monthZeroBased = msgMonth,
            dayOfMonth = msgDay,
            dayOfWeek = msgCal.get(Calendar.DAY_OF_WEEK),
            sameYear = msgYear == nowYear,
            language = language
        )
    }

    private fun formatDateLabel(
        dayDiff: Int,
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        dayOfWeek: Int,
        sameYear: Boolean,
        language: AppLanguage
    ): String {
        return when {
            dayDiff == 0 -> todayLabel(language)
            dayDiff == 1 -> yesterdayLabel(language)
            dayDiff in 2..6 -> weekdayLabel(dayOfWeek, language)
            sameYear -> monthDayLabel(monthZeroBased, dayOfMonth, language)
            else -> fullDateLabel(year, monthZeroBased, dayOfMonth, language)
        }
    }

    private fun todayLabel(language: AppLanguage): String = when (language) {
        AppLanguage.KREYOL -> "Jodi a"
        AppLanguage.FRANCAIS -> "Aujourd'hui"
        AppLanguage.ENGLISH -> "Today"
        AppLanguage.ESPANOL -> "Hoy"
    }

    private fun yesterdayLabel(language: AppLanguage): String = when (language) {
        AppLanguage.KREYOL -> "Yè"
        AppLanguage.FRANCAIS -> "Hier"
        AppLanguage.ENGLISH -> "Yesterday"
        AppLanguage.ESPANOL -> "Ayer"
    }

    private fun weekdayLabel(calendarDayOfWeek: Int, language: AppLanguage): String {
        val idx = (calendarDayOfWeek - Calendar.SUNDAY).coerceIn(0, 6)
        return when (language) {
            AppLanguage.KREYOL -> kreyolWeekdays[idx]
            AppLanguage.FRANCAIS -> frenchWeekdays[idx]
            AppLanguage.ENGLISH -> englishWeekdays[idx]
            AppLanguage.ESPANOL -> spanishWeekdays[idx]
        }
    }

    private fun monthDayLabel(monthZeroBased: Int, dayOfMonth: Int, language: AppLanguage): String {
        val idx = monthZeroBased.coerceIn(0, 11)
        return when (language) {
            AppLanguage.KREYOL -> "$dayOfMonth ${kreyolMonths[idx]}"
            AppLanguage.FRANCAIS -> "$dayOfMonth ${frenchMonths[idx]}"
            AppLanguage.ENGLISH -> "${englishMonths[idx]} $dayOfMonth"
            AppLanguage.ESPANOL -> "$dayOfMonth de ${spanishMonths[idx]}"
        }
    }

    private fun fullDateLabel(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        language: AppLanguage
    ): String {
        val idx = monthZeroBased.coerceIn(0, 11)
        return when (language) {
            AppLanguage.KREYOL -> "$dayOfMonth ${kreyolMonths[idx]} $year"
            AppLanguage.FRANCAIS -> "$dayOfMonth ${frenchMonths[idx]} $year"
            AppLanguage.ENGLISH -> "${englishMonths[idx]} $dayOfMonth, $year"
            AppLanguage.ESPANOL -> "$dayOfMonth de ${spanishMonths[idx]} de $year"
        }
    }

    /**
     * Pure integer proleptic Gregorian Julian Day Number.
     * Immune to DST 23h/25h days and timezone offset transitions.
     */
    internal fun toJulianDayNumber(year: Int, monthOneBased: Int, day: Int): Int {
        val a = (14 - monthOneBased) / 12
        val y = year + 4800 - a
        val m = monthOneBased + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    internal fun currentLocalDayKey(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR).toLong()
        val month = (cal.get(Calendar.MONTH) + 1).toLong()
        val day = cal.get(Calendar.DAY_OF_MONTH).toLong()
        return year * 10_000L + month * 100L + day
    }

    internal fun millisUntilNextLocalMidnight(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val nextMidnight = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextMidnight.timeInMillis - nowMillis).coerceAtLeast(1_000L)
    }
}

/**
 * Observes local midnight rollover as well as device date/time/timezone changes so
 * "Jodi a" automatically becomes "Yè" if the user keeps a private chat open past midnight.
 */
@Composable
internal fun rememberChatDayChangeTick(): Long {
    val context = LocalContext.current
    var dayTick by remember { mutableLongStateOf(ChatDateTimelineFormatter.currentLocalDayKey()) }

    LaunchedEffect(dayTick) {
        val waitMs = ChatDateTimelineFormatter.millisUntilNextLocalMidnight()
        delay(waitMs + 250L)
        dayTick = ChatDateTimelineFormatter.currentLocalDayKey()
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                dayTick = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    return dayTick
}
