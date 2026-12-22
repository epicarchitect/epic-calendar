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
    fun overlappingEventsGetDistinctColumnsAndSameColumnCount() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    id = "a",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    id = "b",
                    start = at(hour = 10, minute = 30),
                    endExclusive = at(hour = 11, minute = 30),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = 2, actual = segments.size)
        assertEquals(expected = "a", actual = segments[0].event.id)
        assertEquals(expected = 0, actual = segments[0].column)
        assertEquals(expected = 2, actual = segments[0].columnCount)
        assertEquals(expected = "b", actual = segments[1].event.id)
        assertEquals(expected = 1, actual = segments[1].column)
        assertEquals(expected = 2, actual = segments[1].columnCount)
    }

    @Test
    fun nonOverlappingClustersBothHaveSingleColumn() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    id = "morning",
                    start = at(hour = 9, minute = 0),
                    endExclusive = at(hour = 10, minute = 0),
                ),
                timedEvent(
                    id = "noon",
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
                    id = "c",
                    start = at(hour = 11, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    id = "a",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    id = "b",
                    start = at(hour = 10, minute = 30),
                    endExclusive = at(hour = 11, minute = 30),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(
            expected = listOf("a", "b", "c"),
            actual = segments.map { it.event.id },
        )
        assertEquals(expected = listOf(0, 1, 0), actual = segments.map { it.column })
        assertEquals(expected = listOf(2, 2, 2), actual = segments.map { it.columnCount })
    }

    @Test
    fun identicalIntervalsAreOrderedByIdForColumnAssignment() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    id = "b",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    id = "a",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(
            expected = listOf("a", "b"),
            actual = segments.map { it.event.id },
        )
        assertEquals(expected = listOf(0, 1), actual = segments.map { it.column })
        assertEquals(expected = listOf(2, 2), actual = segments.map { it.columnCount })
    }

    @Test
    fun sameStartEventsAreOrderedByEndMinute() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    id = "long",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    id = "short",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(
            expected = listOf("short", "long"),
            actual = segments.map { it.event.id },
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
                    id = "first",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 11, minute = 0),
                ),
                timedEvent(
                    id = "second",
                    start = at(hour = 11, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
            ),
            startMinute = 0,
            endMinute = 1440,
        ).timedSegments

        assertEquals(expected = 2, actual = segments.size)
        assertEquals(expected = "first", actual = segments[0].event.id)
        assertEquals(expected = 0, actual = segments[0].column)
        assertEquals(expected = 1, actual = segments[0].columnCount)
        assertEquals(expected = "second", actual = segments[1].event.id)
        assertEquals(expected = 0, actual = segments[1].column)
        assertEquals(expected = 1, actual = segments[1].columnCount)
    }

    @Test
    fun threeFullyOverlappingEventsGetThreeColumns() {
        val segments = calculateTimelineDayLayout(
            date = day,
            events = listOf(
                timedEvent(
                    id = "a",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    id = "b",
                    start = at(hour = 10, minute = 0),
                    endExclusive = at(hour = 12, minute = 0),
                ),
                timedEvent(
                    id = "c",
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
