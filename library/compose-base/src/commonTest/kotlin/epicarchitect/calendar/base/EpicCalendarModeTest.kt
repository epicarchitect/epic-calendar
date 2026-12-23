package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EpicCalendarModeTest {

    @Test
    fun daysModeRejectsCountOutsidePageBudget() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarMode.Days(0)
        }
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarMode.Days(EpicCalendarConstants.MaxPageCellAmount + 1)
        }
    }

    @Test
    fun weeksModeRejectsCountOutsidePageBudget() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarMode.Weeks(0)
        }
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarMode.Weeks(
                EpicCalendarConstants.MaxPageCellAmount / EpicCalendarConstants.DayOfWeekAmount + 1,
            )
        }
    }

    @Test
    fun maxPageModesProduceBoundedPages() {
        val daysPage = calculateEpicCalendarPage(
            pageDate = LocalDate(2026, 1, 1),
            mode = EpicCalendarMode.Days(EpicCalendarConstants.MaxPageCellAmount),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        assertEquals(1, daysPage.rows.size)
        assertEquals(EpicCalendarConstants.MaxPageCellAmount, daysPage.columnCount)
        assertEquals(EpicCalendarConstants.MaxPageCellAmount, daysPage.rows.single().size)

        val weeksPage = calculateEpicCalendarPage(
            pageDate = LocalDate(2026, 1, 1),
            mode = EpicCalendarMode.Weeks(
                EpicCalendarConstants.MaxPageCellAmount / EpicCalendarConstants.DayOfWeekAmount,
            ),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )
        assertEquals(EpicCalendarConstants.FixedMonthRowAmount, weeksPage.rows.size)
        assertEquals(EpicCalendarConstants.MaxPageCellAmount, weeksPage.rows.sumOf { it.size })
    }
}
