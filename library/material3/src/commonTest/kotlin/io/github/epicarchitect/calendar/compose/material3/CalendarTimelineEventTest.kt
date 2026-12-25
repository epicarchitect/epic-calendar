package io.github.epicarchitect.calendar.compose.material3

import io.github.epicarchitect.calendar.compose.base.TimelineEvent
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarTimelineEventTest {

    private val date = LocalDate(2026, 3, 10)

    @Test
    fun timedEventStoresEventKeyTitleAndSubtitle() {
        val event = TimelineEvent(
            start = LocalDateTime(date = date, time = LocalTime(hour = 9, minute = 30)),
            endExclusive = LocalDateTime(date = date, time = LocalTime(hour = 10, minute = 15)),
        )

        val item = CalendarTimelineEvent(
            event = event,
            key = "timed",
            title = "Timed",
            subtitle = "Details",
        )

        assertEquals(expected = event, actual = item.event)
        assertEquals(expected = "timed", actual = item.key)
        assertEquals(expected = "Timed", actual = item.title)
        assertEquals(expected = "Details", actual = item.subtitle)
    }

    @Test
    fun timedEventSubtitleDefaultsToNull() {
        val item = CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = date, time = LocalTime(hour = 9, minute = 30)),
                endExclusive = LocalDateTime(date = date, time = LocalTime(hour = 10, minute = 15)),
            ),
            key = "timed",
            title = "Timed",
        )

        assertNull(actual = item.subtitle)
    }
}
