package epicarchitect.calendar.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EpicCalendarGridInfoTest {

    @Test
    fun gridStartsFromConfiguredFirstDayOfWeekForAnyDay() {
        val month = YearMonth(2024, Month.FEBRUARY)
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val info = calculateEpicCalendarGridInfo(
                currentMonth = month,
                fixedSixWeekGrid = true,
                daysOfWeek = daysOfWeekSortedBy(firstDayOfWeek),
            )

            assertEquals(
                expected = firstDayOfWeek,
                actual = info.dateMatrix.first().first().dayOfWeek,
                message = "Grid must start from $firstDayOfWeek",
            )
        }
    }

    @Test
    fun adjacentMonthGridHas42ContiguousCells() {
        val month = YearMonth(2024, Month.FEBRUARY)
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val info = calculateEpicCalendarGridInfo(
                currentMonth = month,
                fixedSixWeekGrid = true,
                daysOfWeek = daysOfWeekSortedBy(firstDayOfWeek),
            )

            val flat = info.dateMatrix.flatten()

            assertTrue(info.dateMatrix.all { it.size == 7 })
            assertEquals(42, flat.size)
            flat.zipWithNext().forEach { (previous, next) ->
                assertEquals(previous.plus(1, DateTimeUnit.DAY), next)
            }
        }
    }

    @Test
    fun adjacentMonthGridContainsAllDaysOfCurrentMonth() {
        val month = YearMonth(2024, Month.FEBRUARY)
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val info = calculateEpicCalendarGridInfo(
                currentMonth = month,
                fixedSixWeekGrid = true,
                daysOfWeek = daysOfWeekSortedBy(firstDayOfWeek),
            )
            val flat = info.dateMatrix.flatten()

            (1..month.numberOfDays).forEach { day ->
                assertTrue(month.onDay(day) in flat)
            }
        }
    }

    @Test
    fun nonAdjacentMonthGridHasCompleteWeeks() {
        val month = YearMonth(2024, Month.FEBRUARY)
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val info = calculateEpicCalendarGridInfo(
                currentMonth = month,
                fixedSixWeekGrid = false,
                daysOfWeek = daysOfWeekSortedBy(firstDayOfWeek),
            )
            val flat = info.dateMatrix.flatten()

            assertTrue(info.dateMatrix.all { it.size == 7 })
            assertEquals(0, flat.size % 7)
            assertTrue(
                (1..month.numberOfDays).all { month.onDay(it) in flat },
                "Grid must contain all days of month",
            )
            flat.zipWithNext().forEach { (previous, next) ->
                assertEquals(previous.plus(1, DateTimeUnit.DAY), next)
            }
        }
    }

    @Test
    fun saturdayFirstDayOfWeekRegression() {
        val month = YearMonth(2025, Month.MARCH)
        val firstDayOfWeek = DayOfWeek.SATURDAY
        val info = calculateEpicCalendarGridInfo(
            currentMonth = month,
            fixedSixWeekGrid = true,
            daysOfWeek = daysOfWeekSortedBy(firstDayOfWeek),
        )

        assertEquals(firstDayOfWeek, info.dateMatrix.first().first().dayOfWeek)
        assertEquals(42, info.dateMatrix.flatten().size)
        assertEquals(LocalDate(2025, 3, 1), info.dateMatrix.first().first())
    }
}
