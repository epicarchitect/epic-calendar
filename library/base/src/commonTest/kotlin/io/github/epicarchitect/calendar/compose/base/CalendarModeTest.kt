package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalendarModeTest {

    @Test
    fun daysModeRejectsCountOutsidePageBudget() {
        assertFailsWith<IllegalArgumentException> {
            CalendarMode.Days(0)
        }
        assertFailsWith<IllegalArgumentException> {
            CalendarMode.Days(CalendarConstants.DayOfWeekAmount + 1)
        }
    }

    @Test
    fun weeksModeRejectsCountOutsidePageBudget() {
        assertFailsWith<IllegalArgumentException> {
            CalendarMode.Weeks(0)
        }
        assertFailsWith<IllegalArgumentException> {
            CalendarMode.Weeks(
                CalendarConstants.MaxPageCellAmount / CalendarConstants.DayOfWeekAmount + 1,
            )
        }
    }

    @Test
    fun maxPageModesProduceBoundedPages() {
        val daysPage = calculateCalendarPage(
            pageDate = LocalDate(2026, 1, 1),
            mode = CalendarMode.Days(CalendarConstants.DayOfWeekAmount),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        assertEquals(1, daysPage.rows.size)
        assertEquals(CalendarConstants.DayOfWeekAmount, daysPage.columnCount)
        assertEquals(CalendarConstants.DayOfWeekAmount, daysPage.rows.single().size)

        val weeksPage = calculateCalendarPage(
            pageDate = LocalDate(2026, 1, 1),
            mode = CalendarMode.Weeks(
                CalendarConstants.MaxPageCellAmount / CalendarConstants.DayOfWeekAmount,
            ),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        assertEquals(CalendarConstants.FixedMonthRowAmount, weeksPage.rows.size)
        assertEquals(CalendarConstants.MaxPageCellAmount, weeksPage.rows.sumOf { it.size })
    }
}
