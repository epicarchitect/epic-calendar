package epicarchitect.calendar.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minusMonth
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EpicRangeInfoTest {

    private val month = YearMonth(2024, Month.FEBRUARY)
    private val firstDayOfWeek = DayOfWeek.MONDAY
    private val gridInfo = calculateEpicCalendarGridInfo(
        currentMonth = month,
        fixedSixWeekGrid = true,
        daysOfWeek = daysOfWeekSortedBy(firstDayOfWeek),
    )

    @Test
    fun rangeWithinMonthHasCorrectCoordinates() {
        // February 2024 starts on Thursday, so Monday-based grid has 3 leading days.
        val info = calculateEpicRangeInfo(
            displayDaysOfAdjacentMonths = true,
            gridInfo = gridInfo,
            startDate = month.onDay(5),
            endDate = month.onDay(10),
            firstDayOfWeek = firstDayOfWeek,
        )!!

        // day(5) = offset 3 + 5 - 1 = 7 -> (0, 1), day(10) = offset 12 -> (5, 1)
        assertEquals(EpicGridCoordinates(0, 1), info.startCoordinates)
        assertEquals(EpicGridCoordinates(5, 1), info.endCoordinates)
        assertTrue(info.isStartInGrid)
        assertTrue(info.isEndInGrid)
    }

    @Test
    fun rangeOutsideGridIsNull() {
        val info = calculateEpicRangeInfo(
            displayDaysOfAdjacentMonths = true,
            gridInfo = gridInfo,
            startDate = month.onDay(1).plus(-60, DateTimeUnit.DAY),
            endDate = month.onDay(1).plus(-50, DateTimeUnit.DAY),
            firstDayOfWeek = firstDayOfWeek,
        )

        assertNull(info)
    }

    @Test
    fun rangeClippedByGridKeepsFlags() {
        val info = calculateEpicRangeInfo(
            displayDaysOfAdjacentMonths = true,
            gridInfo = gridInfo,
            startDate = month.minusMonth().firstDay,
            endDate = month.onDay(10),
            firstDayOfWeek = firstDayOfWeek,
        )!!

        assertFalse(info.isStartInGrid)
        assertTrue(info.isEndInGrid)
    }
}
