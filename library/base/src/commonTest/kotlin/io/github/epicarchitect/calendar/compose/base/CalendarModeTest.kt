package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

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
            dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 1, 7),
            mode = CalendarMode.Days(CalendarConstants.DayOfWeekAmount),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        assertEquals(1, daysPage.rows.size)
        assertEquals(CalendarConstants.DayOfWeekAmount, daysPage.columnCount)
        assertEquals(CalendarConstants.DayOfWeekAmount, daysPage.rows.single().size)

        val weeksPage = calculateCalendarPage(
            dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 1, 7),
            mode = CalendarMode.Weeks(
                CalendarConstants.MaxPageCellAmount / CalendarConstants.DayOfWeekAmount,
            ),
            firstDayOfWeek = DayOfWeek.MONDAY,
            index = 0,
            fixedSixWeekGrid = false,
        )
        assertEquals(CalendarConstants.FixedMonthRowAmount, weeksPage.rows.size)
        assertEquals(CalendarConstants.MaxPageCellAmount, weeksPage.rows.sumOf { it.size })
    }

    @Test
    fun pageCountMatchesFullAndPartialDateRanges() {
        assertEquals(
            12,
            pageCount(CalendarMode.Month, LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31), DayOfWeek.MONDAY),
        )
        assertEquals(
            3,
            pageCount(CalendarMode.Month, LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10), DayOfWeek.MONDAY),
        )
        assertEquals(
            2,
            pageCount(CalendarMode.Weeks(1), LocalDate(2024, 2, 5)..LocalDate(2024, 2, 18), DayOfWeek.MONDAY),
        )
        assertEquals(
            2,
            pageCount(CalendarMode.Weeks(1), LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13), DayOfWeek.MONDAY),
        )
        assertEquals(
            2,
            pageCount(CalendarMode.Weeks(2), LocalDate(2024, 2, 7)..LocalDate(2024, 3, 1), DayOfWeek.MONDAY),
        )
        assertEquals(
            3,
            pageCount(CalendarMode.Days(3), LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13), DayOfWeek.MONDAY),
        )
    }

    @Test
    fun pageIndexOfUsesModeBoundariesForPartialDateRanges() {
        val monthRange = LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10)
        assertEquals(0, pageIndexOf(CalendarMode.Month, LocalDate(2024, 2, 15), monthRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Month, LocalDate(2024, 3, 15), monthRange, DayOfWeek.MONDAY))
        assertEquals(2, pageIndexOf(CalendarMode.Month, LocalDate(2024, 4, 10), monthRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Month, LocalDate(2024, 2, 14), monthRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Month, LocalDate(2024, 4, 11), monthRange, DayOfWeek.MONDAY))

        val weeksRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        assertEquals(0, pageIndexOf(CalendarMode.Weeks(1), LocalDate(2024, 2, 7), weeksRange, DayOfWeek.MONDAY))
        assertEquals(0, pageIndexOf(CalendarMode.Weeks(1), LocalDate(2024, 2, 11), weeksRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Weeks(1), LocalDate(2024, 2, 12), weeksRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Weeks(1), LocalDate(2024, 2, 13), weeksRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Weeks(1), LocalDate(2024, 2, 5), weeksRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Weeks(1), LocalDate(2024, 2, 18), weeksRange, DayOfWeek.MONDAY))

        val weeksTwoRange = LocalDate(2024, 2, 7)..LocalDate(2024, 3, 1)
        assertEquals(0, pageIndexOf(CalendarMode.Weeks(2), LocalDate(2024, 2, 7), weeksTwoRange, DayOfWeek.MONDAY))
        assertEquals(0, pageIndexOf(CalendarMode.Weeks(2), LocalDate(2024, 2, 18), weeksTwoRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Weeks(2), LocalDate(2024, 2, 19), weeksTwoRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Weeks(2), LocalDate(2024, 3, 1), weeksTwoRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Weeks(2), LocalDate(2024, 2, 5), weeksTwoRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Weeks(2), LocalDate(2024, 3, 2), weeksTwoRange, DayOfWeek.MONDAY))

        val daysRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        assertEquals(0, pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 7), daysRange, DayOfWeek.MONDAY))
        assertEquals(0, pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 9), daysRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 10), daysRange, DayOfWeek.MONDAY))
        assertEquals(1, pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 12), daysRange, DayOfWeek.MONDAY))
        assertEquals(2, pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 13), daysRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 6), daysRange, DayOfWeek.MONDAY))
        assertNull(pageIndexOf(CalendarMode.Days(3), LocalDate(2024, 2, 14), daysRange, DayOfWeek.MONDAY))
    }

    @Test
    fun pageRangeMatchesPageIndexForAllModesAndPartialRanges() {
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
                    val pageRange = calculateCalendarPageRange(
                        dateRange = dateRange,
                        mode = mode,
                        firstDayOfWeek = DayOfWeek.MONDAY,
                        index = index,
                    )
                    assertEquals(
                        index,
                        pageIndexOf(mode, pageRange.start, dateRange, DayOfWeek.MONDAY),
                        "dateRange=$dateRange mode=$mode index=$index",
                    )
                    assertEquals(
                        index,
                        pageIndexOf(mode, pageRange.endInclusive, dateRange, DayOfWeek.MONDAY),
                        "dateRange=$dateRange mode=$mode index=$index",
                    )
                }
            }
        }
    }
}
