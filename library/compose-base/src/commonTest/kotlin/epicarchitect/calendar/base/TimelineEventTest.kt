package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TimelineEventTest {

    private val date = LocalDate(2026, 3, 10)

    private fun dateTime(
        hour: Int,
        minute: Int,
    ): LocalDateTime = LocalDateTime(
        date = date,
        time = LocalTime(hour = hour, minute = minute),
    )

    @Test
    fun validTimedEventIsCreated() {
        val event = TimelineEvent(
            id = "event-1",
            start = dateTime(hour = 9, minute = 30),
            endExclusive = dateTime(hour = 10, minute = 15),
            isAllDay = false,
            data = Unit,
        )

        assertEquals(expected = "event-1", actual = event.id)
        assertEquals(expected = Unit, actual = event.data)
        assertTrue(event.endExclusive > event.start)
    }

    @Test
    fun endExclusiveEqualToStartIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                id = "event-1",
                start = dateTime(hour = 9, minute = 0),
                endExclusive = dateTime(hour = 9, minute = 0),
                isAllDay = false,
                data = Unit,
            )
        }
    }

    @Test
    fun endExclusiveBeforeStartIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                id = "event-1",
                start = dateTime(hour = 10, minute = 0),
                endExclusive = dateTime(hour = 9, minute = 0),
                isAllDay = false,
                data = Unit,
            )
        }
    }

    @Test
    fun blankIdIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                id = "",
                start = dateTime(hour = 9, minute = 0),
                endExclusive = dateTime(hour = 10, minute = 0),
                isAllDay = false,
                data = Unit,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                id = "   ",
                start = dateTime(hour = 9, minute = 0),
                endExclusive = dateTime(hour = 10, minute = 0),
                isAllDay = false,
                data = Unit,
            )
        }
    }

    @Test
    fun allDayEventStartingNotAtMidnightIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                id = "all-day",
                start = dateTime(hour = 0, minute = 1),
                endExclusive = dateTime(hour = 0, minute = 0),
                isAllDay = true,
                data = Unit,
            )
        }
    }

    @Test
    fun allDayEventEndingNotAtMidnightIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                id = "all-day",
                start = dateTime(hour = 0, minute = 0),
                endExclusive = dateTime(hour = 12, minute = 0),
                isAllDay = true,
                data = Unit,
            )
        }
    }

    @Test
    fun allDayEventWithMidnightBoundsIsCreated() {
        val event = TimelineEvent(
            id = "all-day",
            start = dateTime(hour = 0, minute = 0),
            endExclusive = LocalDateTime(
                date = LocalDate(2026, 3, 11),
                time = LocalTime(hour = 0, minute = 0),
            ),
            isAllDay = true,
            data = Unit,
        )

        assertTrue(event.isAllDay)
        assertEquals(expected = LocalTime(0, 0), actual = event.start.time)
        assertEquals(expected = LocalTime(0, 0), actual = event.endExclusive.time)
    }
}
