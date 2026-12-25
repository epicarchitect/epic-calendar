package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalendarPageTest {

    @Test
    fun fixedMonthPageHasSixRowsAndAllDaysForAnyFirstDayOfWeek() {
        val monthStart = LocalDate(2024, 2, 1)
        val monthEnd = LocalDate(2024, 2, 29)
        val monthDates = dates(monthStart, 29)

        DayOfWeek.entries.forEach { firstDayOfWeek ->
            val page = calculateCalendarPage(
                dateRange = monthStart..monthEnd,
                mode = CalendarMode.Month,
                firstDayOfWeek = firstDayOfWeek,
                index = 0,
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
            val page = calculateCalendarPage(
                dateRange = monthStart..monthEnd,
                mode = CalendarMode.Month,
                firstDayOfWeek = firstDayOfWeek,
                index = 0,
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
        val dateRange = LocalDate(2021, 2, 1)..LocalDate(2021, 2, 28)

        val mondayFirstVariablePage = calculateCalendarPage(
            dateRange = dateRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        val sundayFirstVariablePage = calculateCalendarPage(
            dateRange = dateRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.SUNDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        val mondayFirstFixedPage = calculateCalendarPage(
            dateRange = dateRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = true,
        )

        assertEquals(4, mondayFirstVariablePage.rows.size)
        assertEquals(5, sundayFirstVariablePage.rows.size)
        assertEquals(6, mondayFirstFixedPage.rows.size)
    }

    @Test
    fun monthPageUsesFixedSixWeekGridFromVisualConfig() {
        val dateRange = LocalDate(2025, 3, 1)..LocalDate(2025, 3, 31)
        val config = testCalendarConfig()

        val fixedPage = calculateCalendarPage(
            dateRange = dateRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.SATURDAY,
            index = 0,
            fixedSixWeekGrid = config.fixedSixWeekGrid,
        )
        val variablePage = calculateCalendarPage(
            dateRange = dateRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.SATURDAY,
            index = 0,
            fixedSixWeekGrid = config.copy(fixedSixWeekGrid = false).fixedSixWeekGrid,
        )

        assertEquals(6, fixedPage.rows.size)
        assertEquals(LocalDate(2025, 3, 1), fixedPage.firstDate)
        assertEquals(5, variablePage.rows.size)
    }

    @Test
    fun weeksOnePageHasExactWeekRowAlignedToFirstDayOfWeek() {
        val page = calculateCalendarPage(
            dateRange = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 11),
            mode = CalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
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
        val page = calculateCalendarPage(
            dateRange = LocalDate(2024, 2, 4)..LocalDate(2024, 2, 17),
            mode = CalendarMode.Weeks(2),
            firstDayOfWeek = DayOfWeek.SUNDAY,
            index = 0,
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
        val page = calculateCalendarPage(
            dateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 9),
            mode = CalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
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
        val page = calculateCalendarPage(
            dateRange = LocalDate(2025, 3, 1)..LocalDate(2025, 3, 31),
            mode = CalendarMode.Month,
            firstDayOfWeek = firstDayOfWeek,
            index = 0,
            fixedSixWeekGrid = true,
        )

        assertEquals(firstDayOfWeek, page.firstDate.dayOfWeek)
        assertEquals(42, page.rows.flatten().size)
        assertEquals(LocalDate(2025, 3, 1), page.firstDate)
    }

    @Test
    fun pagesAreClippedToDateRangeForPartialRanges() {
        val monthRange = LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10)
        val firstMonthPage = calculateCalendarPage(
            dateRange = monthRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 15), firstMonthPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 29), firstMonthPage.currentRange.endInclusive)
        assertEquals(LocalDate(2024, 1, 29), firstMonthPage.firstDate)
        assertEquals(5, firstMonthPage.rows.size)

        val lastMonthPage = calculateCalendarPage(
            dateRange = monthRange,
            mode = CalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 2,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 4, 1), lastMonthPage.currentRange.start)
        assertEquals(LocalDate(2024, 4, 10), lastMonthPage.currentRange.endInclusive)

        val weeksRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val firstWeekPage = calculateCalendarPage(
            dateRange = weeksRange,
            mode = CalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 7), firstWeekPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 11), firstWeekPage.currentRange.endInclusive)
        assertEquals(LocalDate(2024, 2, 5), firstWeekPage.firstDate)

        val secondWeekPage = calculateCalendarPage(
            dateRange = weeksRange,
            mode = CalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 1,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 12), secondWeekPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 13), secondWeekPage.currentRange.endInclusive)

        val twoWeeksRange = LocalDate(2024, 2, 7)..LocalDate(2024, 3, 1)
        val firstTwoWeeksPage = calculateCalendarPage(
            dateRange = twoWeeksRange,
            mode = CalendarMode.Weeks(2),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 7), firstTwoWeeksPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 18), firstTwoWeeksPage.currentRange.endInclusive)

        val secondTwoWeeksPage = calculateCalendarPage(
            dateRange = twoWeeksRange,
            mode = CalendarMode.Weeks(2),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 1,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 19), secondTwoWeeksPage.currentRange.start)
        assertEquals(LocalDate(2024, 3, 1), secondTwoWeeksPage.currentRange.endInclusive)

        val daysRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val lastDaysPage = calculateCalendarPage(
            dateRange = daysRange,
            mode = CalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 2,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 13), lastDaysPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 13), lastDaysPage.currentRange.endInclusive)
        assertEquals(LocalDate(2024, 2, 15), lastDaysPage.lastDate)
    }

    @Test
    fun currentRangeMatchesPageForAllModesAndPartialRanges() {
        val dateRanges = listOf(
            LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10),
            LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13),
        )
        val modes = listOf(
            CalendarMode.Month,
            CalendarMode.Weeks(1),
            CalendarMode.Weeks(2),
            CalendarMode.Days(1),
            CalendarMode.Days(3),
            CalendarMode.Days(7),
        )
        dateRanges.forEach { dateRange ->
            modes.forEach { mode ->
                val pageCount = pageCount(mode, dateRange, DayOfWeek.MONDAY)
                (0 until pageCount).forEach { index ->
                    assertEquals(
                        expected = calculateCalendarPage(
                            dateRange = dateRange,
                            mode = mode,
                            firstDayOfWeek = DayOfWeek.MONDAY,
                            index = index,
                            fixedSixWeekGrid = false,
                        ).currentRange,
                        actual = calculateCalendarPageRange(
                            dateRange = dateRange,
                            mode = mode,
                            firstDayOfWeek = DayOfWeek.MONDAY,
                            index = index,
                        ),
                        message = "dateRange=$dateRange mode=$mode index=$index",
                    )
                }
            }
        }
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
    userScrollEnabled = true,
    zoom = null,
)
