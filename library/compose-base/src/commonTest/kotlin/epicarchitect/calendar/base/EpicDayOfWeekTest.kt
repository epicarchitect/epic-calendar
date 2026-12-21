package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import kotlin.test.Test
import kotlin.test.assertEquals

class EpicDayOfWeekTest {

    @Test
    fun indexMatchesIsoWeekOrderFromAnyFirstDayOfWeek() {
        isoWeek.forEachIndexed { firstDayIndex, firstDayOfWeek ->
            val expectedOrder = isoWeek.drop(firstDayIndex) + isoWeek.take(firstDayIndex)

            expectedOrder.forEachIndexed { expectedIndex, day ->
                assertEquals(
                    expected = expectedIndex,
                    actual = day.index(firstDayOfWeek),
                    message = "$day must be at index $expectedIndex when $firstDayOfWeek starts the week",
                )
            }
        }
    }

    @Test
    fun indexReturnsConcreteExpectedValues() {
        assertEquals(0, DayOfWeek.MONDAY.index(DayOfWeek.MONDAY))
        assertEquals(1, DayOfWeek.MONDAY.index(DayOfWeek.SUNDAY))
        assertEquals(6, DayOfWeek.SUNDAY.index(DayOfWeek.MONDAY))
        assertEquals(5, DayOfWeek.SATURDAY.index(DayOfWeek.MONDAY))
        assertEquals(6, DayOfWeek.FRIDAY.index(DayOfWeek.SATURDAY))
        assertEquals(1, DayOfWeek.THURSDAY.index(DayOfWeek.WEDNESDAY))
    }

    @Test
    fun indexOfFirstDayOfWeekIsZero() {
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            assertEquals(0, firstDayOfWeek.index(firstDayOfWeek))
        }
    }

    @Test
    fun daysOfWeekSortedByStartsWithFirstDay() {
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val sorted = daysOfWeekSortedBy(firstDayOfWeek)

            assertEquals(7, sorted.size)
            assertEquals(7, sorted.distinct().size)
            assertEquals(firstDayOfWeek, sorted.first())
            sorted.zipWithNext().forEach { (previous, next) ->
                assertEquals((previous.isoDayNumber % 7) + 1, next.isoDayNumber)
            }
        }
    }
}

private val isoWeek = listOf(
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY,
)
