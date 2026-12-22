package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimelineDayLayoutAllDayTest {

    private val day = LocalDate(2026, 3, 10)
    private val nextDay = LocalDate(2026, 3, 11)
    private val dayAfterNext = LocalDate(2026, 3, 12)
    private val thirdDay = LocalDate(2026, 3, 13)

    private fun allDayEvent(
        id: String,
        startDate: LocalDate,
        endDateExclusive: LocalDate,
    ): TimelineEvent<Unit> = TimelineEvent(
        id = id,
        start = LocalDateTime(date = startDate, time = LocalTime(0, 0)),
        endExclusive = LocalDateTime(date = endDateExclusive, time = LocalTime(0, 0)),
        isAllDay = true,
        data = Unit,
    )

    @Test
    fun singleDayAllDayEventAppearsOnStartDateAndExcludesEndDate() {
        val event = allDayEvent(
            id = "holiday",
            startDate = day,
            endDateExclusive = nextDay,
        )

        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).allDaySegments
        assertEquals(expected = 1, actual = segments.size)
        assertEquals(expected = day, actual = segments.single().date)
        assertEquals(expected = 0, actual = segments.single().startMinute)
        assertEquals(expected = 1440, actual = segments.single().endMinute)
        assertEquals(expected = 0, actual = segments.single().column)
        assertEquals(expected = 1, actual = segments.single().columnCount)
        assertFalse(segments.single().continuesBefore)
        assertFalse(segments.single().continuesAfter)

        val nextDayLayout = calculateTimelineDayLayout(
            date = nextDay,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        )
        assertTrue(nextDayLayout.allDaySegments.isEmpty())
    }

    @Test
    fun multiDayAllDayEventAppearsOnEachCoveredDate() {
        val event = allDayEvent(
            id = "conference",
            startDate = day,
            endDateExclusive = thirdDay,
        )

        val coveredDates = listOf(day, nextDay, dayAfterNext).map { date ->
            val segments = calculateTimelineDayLayout(
                date = date,
                events = listOf(event),
                startMinute = 0,
                endMinute = 1440,
            ).allDaySegments
            assertEquals(expected = 1, actual = segments.size)
            segments.single().date
        }

        assertEquals(
            expected = listOf(day, nextDay, dayAfterNext),
            actual = coveredDates,
        )

        val dayBeforeLayout = calculateTimelineDayLayout(
            date = LocalDate(2026, 3, 9),
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        )
        assertTrue(dayBeforeLayout.allDaySegments.isEmpty())

        val afterLayout = calculateTimelineDayLayout(
            date = thirdDay,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        )
        assertTrue(afterLayout.allDaySegments.isEmpty())
    }

    @Test
    fun allDaySegmentsAreSeparatedFromTimedSegments() {
        val allDay = allDayEvent(
            id = "holiday",
            startDate = day,
            endDateExclusive = nextDay,
        )
        val timed = TimelineEvent(
            id = "meeting",
            start = LocalDateTime(date = day, time = LocalTime(9, 0)),
            endExclusive = LocalDateTime(date = day, time = LocalTime(10, 0)),
            isAllDay = false,
            data = Unit,
        )

        val dayLayout = calculateTimelineDayLayout(
            date = day,
            events = listOf(allDay, timed),
            startMinute = 0,
            endMinute = 1440,
        )

        assertEquals(
            expected = listOf("holiday"),
            actual = dayLayout.allDaySegments.map { it.event.id },
        )
        assertEquals(
            expected = listOf("meeting"),
            actual = dayLayout.timedSegments.map { it.event.id },
        )
    }

    @Test
    fun allDaySegmentSpansFullDayEvenWhenVisibleWindowIsNarrower() {
        val event = allDayEvent(
            id = "holiday",
            startDate = day,
            endDateExclusive = nextDay,
        )

        val segment = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 480,
            endMinute = 1200,
        ).allDaySegments.single()

        assertEquals(expected = 0, actual = segment.startMinute)
        assertEquals(expected = 1440, actual = segment.endMinute)
    }
}
