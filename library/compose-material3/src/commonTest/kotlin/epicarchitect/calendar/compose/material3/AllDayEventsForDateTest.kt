package epicarchitect.calendar.compose.material3

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AllDayEventsForDateTest {

    private val day = LocalDate(2026, 3, 10)
    private val nextDay = LocalDate(2026, 3, 11)
    private val dayAfterNext = LocalDate(2026, 3, 12)
    private val thirdDay = LocalDate(2026, 3, 13)

    private fun allDayEvent(
        startDate: LocalDate,
        endDateExclusive: LocalDate,
        key: Any = startDate,
    ): EpicAllDayEvent = EpicAllDayEvent(
        startDate = startDate,
        endDateExclusive = endDateExclusive,
        key = key,
        title = "All day",
    )

    @Test
    fun singleDayAllDayEventAppearsOnStartDateAndExcludesEndDate() {
        val event = allDayEvent(
            startDate = day,
            endDateExclusive = nextDay,
        )

        val eventsForDay = allDayEventsForDate(
            date = day,
            events = listOf(event),
        )
        assertEquals(expected = listOf(event), actual = eventsForDay)

        assertTrue(
            allDayEventsForDate(
                date = nextDay,
                events = listOf(event),
            ).isEmpty(),
        )
    }

    @Test
    fun multiDayAllDayEventAppearsOnEachCoveredDate() {
        val event = allDayEvent(
            startDate = day,
            endDateExclusive = thirdDay,
        )

        val covered = listOf(day, nextDay, dayAfterNext).map { date ->
            allDayEventsForDate(
                date = date,
                events = listOf(event),
            )
        }

        covered.forEach { eventsForDate ->
            assertEquals(expected = listOf(event), actual = eventsForDate)
        }
        assertTrue(
            allDayEventsForDate(
                date = LocalDate(2026, 3, 9),
                events = listOf(event),
            ).isEmpty(),
        )
        assertTrue(
            allDayEventsForDate(
                date = thirdDay,
                events = listOf(event),
            ).isEmpty(),
        )
    }

    @Test
    fun allDayEventsAreSortedByStartDate() {
        val later = allDayEvent(
            startDate = day,
            endDateExclusive = dayAfterNext,
            key = "later",
        )
        val earlier = allDayEvent(
            startDate = LocalDate(2026, 3, 9),
            endDateExclusive = thirdDay,
            key = "earlier",
        )

        val events = allDayEventsForDate(
            date = day,
            events = listOf(later, earlier),
        )

        assertEquals(
            expected = listOf(earlier, later),
            actual = events,
        )
    }

    @Test
    fun allDayEventsWithSameStartDateKeepInputOrder() {
        val first = allDayEvent(
            startDate = day,
            endDateExclusive = nextDay,
            key = "first",
        )
        val second = allDayEvent(
            startDate = day,
            endDateExclusive = dayAfterNext,
            key = "second",
        )
        val third = allDayEvent(
            startDate = day,
            endDateExclusive = nextDay,
            key = "third",
        )

        val events: List<EpicAllDayEvent> = allDayEventsForDate(
            date = day,
            events = listOf(first, second, third),
        )

        assertEquals(
            expected = listOf(first, second, third),
            actual = events,
        )
    }
}
