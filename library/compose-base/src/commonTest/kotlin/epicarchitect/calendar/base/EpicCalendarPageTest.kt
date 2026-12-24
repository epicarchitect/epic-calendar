package epicarchitect.calendar.base

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EpicCalendarPageTest {

    @Test
    fun fixedMonthPageHasSixRowsAndAllDaysForAnyFirstDayOfWeek() {
        val monthStart = LocalDate(2024, 2, 1)
        val monthEnd = LocalDate(2024, 2, 29)
        val monthDates = dates(monthStart, 29)

        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val page = calculateEpicCalendarPage(
                pageDate = LocalDate(2024, 2, 15),
                mode = EpicCalendarMode.Month,
                firstDayOfWeek = firstDayOfWeek,
                fixedSixWeekGrid = true,
            )

            assertEquals(6, page.rows.size)
            assertTrue(page.rows.all { it.size == 7 })
            assertEquals(7, page.columnCount)
            val pageDates = page.rows.flatten()
            assertEquals(42, pageDates.size)
            assertEquals(firstDayOfWeek, pageDates.first().dayOfWeek)
            assertEquals(pageDates.first(), page.firstDate)
            assertEquals(pageDates.last(), page.lastDate)
            assertEquals(monthStart, page.currentRange.start)
            assertEquals(monthEnd, page.currentRange.endInclusive)
            assertConsecutive(pageDates)
            assertTrue(monthDates.all { it in pageDates })
        }
    }

    @Test
    fun variableMonthPageHasCompleteWeeksForAnyFirstDayOfWeek() {
        val monthStart = LocalDate(2024, 2, 1)
        val monthEnd = LocalDate(2024, 2, 29)
        val monthDates = dates(monthStart, 29)

        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val page = calculateEpicCalendarPage(
                pageDate = LocalDate(2024, 2, 15),
                mode = EpicCalendarMode.Month,
                firstDayOfWeek = firstDayOfWeek,
                fixedSixWeekGrid = false,
            )

            assertTrue(page.rows.all { it.size == 7 })
            assertEquals(7, page.columnCount)
            val pageDates = page.rows.flatten()
            assertEquals(0, pageDates.size % 7)
            assertEquals(firstDayOfWeek, pageDates.first().dayOfWeek)
            assertEquals(monthStart, page.currentRange.start)
            assertEquals(monthEnd, page.currentRange.endInclusive)
            assertConsecutive(pageDates)
            assertTrue(monthDates.all { it in pageDates })
        }
    }

    @Test
    fun variableMonthPageRowCountDependsOnFirstDayOfWeek() {
        val pageDate = LocalDate(2021, 2, 15)

        val mondayFirstVariablePage = calculateEpicCalendarPage(
            pageDate = pageDate,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        val sundayFirstVariablePage = calculateEpicCalendarPage(
            pageDate = pageDate,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.SUNDAY,
            fixedSixWeekGrid = false,
        )
        val mondayFirstFixedPage = calculateEpicCalendarPage(
            pageDate = pageDate,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = true,
        )

        assertEquals(4, mondayFirstVariablePage.rows.size)
        assertEquals(5, sundayFirstVariablePage.rows.size)
        assertEquals(6, mondayFirstFixedPage.rows.size)
    }

    @Test
    fun monthPageUsesFixedSixWeekGridFromVisualConfig() {
        val pageDate = LocalDate(2025, 3, 15)
        val config = testCalendarConfig()

        val fixedPage = calculateEpicCalendarPage(
            pageDate = pageDate,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.SATURDAY,
            fixedSixWeekGrid = config.fixedSixWeekGrid,
        )
        val variablePage = calculateEpicCalendarPage(
            pageDate = pageDate,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.SATURDAY,
            fixedSixWeekGrid = config.copy(fixedSixWeekGrid = false).fixedSixWeekGrid,
        )

        assertEquals(6, fixedPage.rows.size)
        assertEquals(LocalDate(2025, 3, 1), fixedPage.firstDate)
        assertEquals(5, variablePage.rows.size)
    }

    @Test
    fun weeksOnePageHasExactWeekRowAlignedToFirstDayOfWeek() {
        val page = calculateEpicCalendarPage(
            pageDate = LocalDate(2024, 2, 7),
            mode = EpicCalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        val expectedStart = LocalDate(2024, 2, 5)
        val expectedDates = dates(expectedStart, 7)

        assertEquals(1, page.rows.size)
        assertEquals(7, page.columnCount)
        assertEquals(listOf(expectedDates), page.rows)
        assertEquals(expectedStart, page.firstDate)
        assertEquals(LocalDate(2024, 2, 11), page.lastDate)
        assertEquals(expectedStart, page.currentRange.start)
        assertEquals(LocalDate(2024, 2, 11), page.currentRange.endInclusive)
        assertEquals(DayOfWeek.MONDAY, page.firstDate.dayOfWeek)
        assertConsecutive(expectedDates)
    }

    @Test
    fun weeksTwoPageHasExactTwoRowsAlignedToFirstDayOfWeek() {
        val page = calculateEpicCalendarPage(
            pageDate = LocalDate(2024, 2, 7),
            mode = EpicCalendarMode.Weeks(2),
            firstDayOfWeek = DayOfWeek.SUNDAY,
            fixedSixWeekGrid = false,
        )
        val expectedStart = LocalDate(2024, 2, 4)
        val expectedDates = dates(expectedStart, 14)

        assertEquals(2, page.rows.size)
        assertEquals(7, page.columnCount)
        assertEquals(expectedDates.chunked(7), page.rows)
        assertEquals(expectedStart, page.firstDate)
        assertEquals(LocalDate(2024, 2, 17), page.lastDate)
        assertEquals(expectedStart, page.currentRange.start)
        assertEquals(LocalDate(2024, 2, 17), page.currentRange.endInclusive)
        assertEquals(DayOfWeek.SUNDAY, page.firstDate.dayOfWeek)
        assertConsecutive(expectedDates)
    }

    @Test
    fun daysThreePageHasOneRowOfThreeConsecutiveDates() {
        val page = calculateEpicCalendarPage(
            pageDate = LocalDate(2024, 2, 7),
            mode = EpicCalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        val expectedStart = LocalDate(2024, 2, 7)
        val expectedDates = dates(expectedStart, 3)

        assertEquals(1, page.rows.size)
        assertEquals(3, page.columnCount)
        assertEquals(listOf(expectedDates), page.rows)
        assertEquals(expectedStart, page.firstDate)
        assertEquals(LocalDate(2024, 2, 9), page.lastDate)
        assertEquals(expectedStart, page.currentRange.start)
        assertEquals(LocalDate(2024, 2, 9), page.currentRange.endInclusive)
        assertConsecutive(expectedDates)
    }

    @Test
    fun saturdayFirstDayOfWeekRegression() {
        val firstDayOfWeek = DayOfWeek.SATURDAY
        val page = calculateEpicCalendarPage(
            pageDate = LocalDate(2025, 3, 15),
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = firstDayOfWeek,
            fixedSixWeekGrid = true,
        )

        assertEquals(firstDayOfWeek, page.firstDate.dayOfWeek)
        assertEquals(42, page.rows.flatten().size)
        assertEquals(LocalDate(2025, 3, 1), page.firstDate)
    }

    private fun dates(
        start: LocalDate,
        count: Int,
    ): List<LocalDate> = List(count) { start.plus(it, DateTimeUnit.DAY) }

    private fun assertConsecutive(dates: List<LocalDate>) {
        dates.zipWithNext().forEach { (previous, next) ->
            assertEquals(previous.plus(1, DateTimeUnit.DAY), next)
        }
    }
}

private fun testCalendarConfig(): BaseCalendarConfig = BaseCalendarConfig(
    rowsSpacerHeight = 4.dp,
    dayOfWeekViewHeight = 40.dp,
    dayViewHeight = 40.dp,
    dayOfWeekShape = RectangleShape,
    dayShape = RectangleShape,
    contentPadding = PaddingValues(0.dp),
    displayOutsideDays = true,
    fixedSixWeekGrid = true,
    displayDaysOfWeek = true,
)
