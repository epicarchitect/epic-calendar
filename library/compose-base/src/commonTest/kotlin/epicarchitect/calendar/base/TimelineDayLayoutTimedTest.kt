package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimelineDayLayoutTimedTest {

    private val day = LocalDate(2026, 3, 10)
    private val nextDay = LocalDate(2026, 3, 11)
    private val dayAfterNext = LocalDate(2026, 3, 12)

    private fun dateTime(
        date: LocalDate,
        hour: Int,
        minute: Int,
    ): LocalDateTime = LocalDateTime(
        date = date,
        time = LocalTime(hour = hour, minute = minute),
    )

    private fun timedEvent(
        id: String,
        start: LocalDateTime,
        endExclusive: LocalDateTime,
    ): TimelineEvent<Unit> = TimelineEvent(
        id = id,
        start = start,
        endExclusive = endExclusive,
        isAllDay = false,
        data = Unit,
    )

    @Test
    fun timedEventHasStartAndEndMinutesWithinDay() {
        val event = timedEvent(
            id = "meeting",
            start = dateTime(date = day, hour = 9, minute = 30),
            endExclusive = dateTime(date = day, hour = 11, minute = 15),
        )

        val segment = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()

        assertEquals(expected = day, actual = segment.date)
        assertEquals(expected = 570, actual = segment.startMinute)
        assertEquals(expected = 675, actual = segment.endMinute)
        assertEquals(expected = 0, actual = segment.column)
        assertEquals(expected = 1, actual = segment.columnCount)
        assertFalse(segment.continuesBefore)
        assertFalse(segment.continuesAfter)
    }

    @Test
    fun eventIsClippedToVisibleWindowAndSetsContinuationFlags() {
        val beforeWindow = timedEvent(
            id = "early",
            start = dateTime(date = day, hour = 7, minute = 0),
            endExclusive = dateTime(date = day, hour = 9, minute = 0),
        )
        val afterWindow = timedEvent(
            id = "late",
            start = dateTime(date = day, hour = 19, minute = 0),
            endExclusive = dateTime(date = day, hour = 22, minute = 0),
        )

        val earlySegment = calculateTimelineDayLayout(
            date = day,
            events = listOf(beforeWindow),
            startMinute = 480,
            endMinute = 1200,
        ).timedSegments.single()
        assertEquals(expected = 480, actual = earlySegment.startMinute)
        assertEquals(expected = 540, actual = earlySegment.endMinute)
        assertTrue(earlySegment.continuesBefore)
        assertFalse(earlySegment.continuesAfter)

        val lateSegment = calculateTimelineDayLayout(
            date = day,
            events = listOf(afterWindow),
            startMinute = 480,
            endMinute = 1200,
        ).timedSegments.single()
        assertEquals(expected = 1140, actual = lateSegment.startMinute)
        assertEquals(expected = 1200, actual = lateSegment.endMinute)
        assertFalse(lateSegment.continuesBefore)
        assertTrue(lateSegment.continuesAfter)
    }

    @Test
    fun eventsOutsideVisibleWindowAreExcluded() {
        val early = timedEvent(
            id = "early",
            start = dateTime(date = day, hour = 6, minute = 0),
            endExclusive = dateTime(date = day, hour = 8, minute = 0),
        )
        val late = timedEvent(
            id = "late",
            start = dateTime(date = day, hour = 20, minute = 0),
            endExclusive = dateTime(date = day, hour = 21, minute = 0),
        )

        val result = calculateTimelineDayLayout(
            date = day,
            events = listOf(early, late),
            startMinute = 480,
            endMinute = 1200,
        )

        assertTrue(result.timedSegments.isEmpty())
    }

    @Test
    fun eventEndingAtDayBoundaryAppearsOnlyOnItsDay() {
        val event = timedEvent(
            id = "evening",
            start = dateTime(date = day, hour = 22, minute = 0),
            endExclusive = dateTime(date = nextDay, hour = 0, minute = 0),
        )

        val segment = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()
        assertEquals(expected = 1320, actual = segment.startMinute)
        assertEquals(expected = 1440, actual = segment.endMinute)
        assertFalse(segment.continuesBefore)
        assertTrue(segment.continuesAfter)

        val nextDayLayout = calculateTimelineDayLayout(
            date = nextDay,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        )
        assertTrue(nextDayLayout.timedSegments.isEmpty())
    }

    @Test
    fun multiDayEventAppearsClippedOnEachCoveredDay() {
        val event = timedEvent(
            id = "long",
            start = dateTime(date = day, hour = 22, minute = 0),
            endExclusive = dateTime(date = dayAfterNext, hour = 6, minute = 0),
        )

        val firstDay = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()
        assertEquals(expected = 1320, actual = firstDay.startMinute)
        assertEquals(expected = 1440, actual = firstDay.endMinute)
        assertFalse(firstDay.continuesBefore)
        assertTrue(firstDay.continuesAfter)

        val middleDay = calculateTimelineDayLayout(
            date = nextDay,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()
        assertEquals(expected = 0, actual = middleDay.startMinute)
        assertEquals(expected = 1440, actual = middleDay.endMinute)
        assertTrue(middleDay.continuesBefore)
        assertTrue(middleDay.continuesAfter)

        val lastDay = calculateTimelineDayLayout(
            date = dayAfterNext,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()
        assertEquals(expected = 0, actual = lastDay.startMinute)
        assertEquals(expected = 360, actual = lastDay.endMinute)
        assertTrue(lastDay.continuesBefore)
        assertFalse(lastDay.continuesAfter)
    }

    @Test
    fun eventsOnOtherDatesAreNotIncluded() {
        val event = timedEvent(
            id = "other-day",
            start = dateTime(date = nextDay, hour = 9, minute = 0),
            endExclusive = dateTime(date = nextDay, hour = 10, minute = 0),
        )

        val result = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        )

        assertTrue(result.timedSegments.isEmpty())
    }

    @Test
    fun eventEndingAtDayStartIsNotIncludedOnThatDay() {
        val event = timedEvent(
            id = "overnight",
            start = dateTime(date = day, hour = 22, minute = 0),
            endExclusive = dateTime(date = nextDay, hour = 0, minute = 0),
        )

        val result = calculateTimelineDayLayout(
            date = nextDay,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        )

        assertTrue(result.timedSegments.isEmpty())
    }

    @Test
    fun eventStartingAtDayBoundaryIsIncluded() {
        val event = timedEvent(
            id = "midnight",
            start = dateTime(date = day, hour = 0, minute = 0),
            endExclusive = dateTime(date = day, hour = 1, minute = 0),
        )

        val segment = calculateTimelineDayLayout(
            date = day,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()
        assertEquals(expected = 0, actual = segment.startMinute)
        assertEquals(expected = 60, actual = segment.endMinute)
    }

    @Test
    fun eventStartingPreviousDayIsClippedToDayStart() {
        val event = timedEvent(
            id = "overnight",
            start = dateTime(date = day, hour = 22, minute = 0),
            endExclusive = dateTime(date = nextDay, hour = 2, minute = 0),
        )

        val segment = calculateTimelineDayLayout(
            date = nextDay,
            events = listOf(event),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments.single()
        assertEquals(expected = 0, actual = segment.startMinute)
        assertEquals(expected = 120, actual = segment.endMinute)
        assertTrue(segment.continuesBefore)
        assertFalse(segment.continuesAfter)
    }
}
