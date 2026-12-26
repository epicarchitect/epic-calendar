package io.github.epicarchitect.calendar.compose.material3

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
            start = dateTime(hour = 9, minute = 30),
            endExclusive = dateTime(hour = 10, minute = 15),
        )

        assertEquals(expected = dateTime(hour = 9, minute = 30), actual = event.start)
        assertTrue(event.endExclusive > event.start)
    }

    @Test
    fun endExclusiveEqualToStartIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                start = dateTime(hour = 9, minute = 0),
                endExclusive = dateTime(hour = 9, minute = 0),
            )
        }
    }

    @Test
    fun endExclusiveBeforeStartIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            TimelineEvent(
                start = dateTime(hour = 10, minute = 0),
                endExclusive = dateTime(hour = 9, minute = 0),
            )
        }
    }
}
