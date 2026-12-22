package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class TimelineDayLayoutOverlapTest {

    private val day = LocalDate(2026, 3, 10)

    private fun at(
        hour: Int,
        minute: Int,
    ): LocalDateTime = LocalDateTime(
        date = day,
        time = LocalTime(hour = hour, minute = minute),
    )

    private fun timedEvent(
        start: LocalDateTime,
        endExclusive: LocalDateTime,
    ): TimelineEvent = TimelineEvent(
        start = start,
        endExclusive = endExclusive,
        isAllDay = false,
    )

    @Test
    fun overlappingEventsGetDistinctColumnsAndSameColumnCount() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 30),
                    endExclusive = at(hour = 11, minute = 30),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = 2, actual = segments.size)
        assertEquals(expected = 600, actual = segments[0].startMinute)
        assertEquals(expected = 0, actual = segments[0].column)
        assertEquals(expected = 2, actual = segments[0].columnCount)
        assertEquals(expected = 630, actual = segments[1].startMinute)
        assertEquals(expected = 1, actual = segments[1].column)
        assertEquals(expected = 2, actual = segments[1].columnCount)
    }

    @Test
    fun nonOverlappingClustersBothHaveSingleColumn() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 9, minute = 0),
                    endExclusive = at(hour = 10, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 11, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = 2, actual = segments.size)
        segments.forEach { segment ->
            assertEquals(expected = 0, actual = segment.column)
            assertEquals(expected = 1, actual = segment.columnCount)
        }
    }

    @Test
    fun chainOverlappingEventsReuseFreedColumnsDeterministically() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 11, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 30),
                    endExclusive = at(hour = 11, minute = 30),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(
            expected = listOf(600, 630, 660),
            actual = segments.map { it.startMinute },
        )
        assertEquals(expected = listOf(0, 1, 0), actual = segments.map { it.column })
        assertEquals(expected = listOf(2, 2, 2), actual = segments.map { it.columnCount })
    }

    @Test
    fun segmentEventIndexFollowsSourceAfterSortingAndForEqualEvents() {
        val late = timedEvent(
            start = at(hour = 11, minute = 0),
            endExclusive = at(hour = 12, minute = 0),
        )
        val early = timedEvent(
            start = at(hour = 10, minute = 0),
            endExclusive = at(hour = 11, minute = 0),
        )
        val earlyTwin = timedEvent(
            start = at(hour = 10, minute = 0),
            endExclusive = at(hour = 11, minute = 0),
        )

        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(late, early, earlyTwin),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(
            expected = listOf(1, 2, 0),
            actual = segments.map { it.eventIndex },
        )
    }

    @Test
    fun identicalIntervalsKeepInputOrderForColumnAssignment() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = listOf(0, 1), actual = segments.map { it.column })
        assertEquals(expected = listOf(2, 2), actual = segments.map { it.columnCount })
    }

    @Test
    fun sameStartEventsAreOrderedByEndMinute() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(
            expected = listOf(660, 720),
            actual = segments.map { it.endMinute },
        )
        assertEquals(expected = listOf(0, 1), actual = segments.map { it.column })
        assertEquals(expected = listOf(2, 2), actual = segments.map { it.columnCount })
    }

    @Test
    fun touchingIntervalsFormSeparateClusters() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 11, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = 2, actual = segments.size)
        assertEquals(expected = 600, actual = segments[0].startMinute)
        assertEquals(expected = 0, actual = segments[0].column)
        assertEquals(expected = 1, actual = segments[0].columnCount)
        assertEquals(expected = 660, actual = segments[1].startMinute)
        assertEquals(expected = 0, actual = segments[1].column)
        assertEquals(expected = 1, actual = segments[1].columnCount)
    }

    @Test
    fun threeFullyOverlappingEventsGetThreeColumns() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = listOf(0, 1, 2), actual = segments.map { it.column })
        assertEquals(expected = listOf(3, 3, 3), actual = segments.map { it.columnCount })
    }
}
