package epicarchitect.calendar.base.compose.calendar

import epicarchitect.calendar.base.EpicCalendarMode
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class BaseCalendarStateTest {

    @Test
    fun focusedDateIsMutable() {
        val state = BaseCalendarState(
            initialFocusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertEquals(LocalDate(2026, 10, 15), state.focusedDate)

        state.focusedDate = LocalDate(2026, 11, 2)

        assertEquals(LocalDate(2026, 11, 2), state.focusedDate)
    }

    @Test
    fun firstDayOfWeekIsMutable() {
        val state = BaseCalendarState(
            initialFocusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertEquals(DayOfWeek.MONDAY, state.firstDayOfWeek)

        state.firstDayOfWeek = DayOfWeek.SUNDAY

        assertEquals(DayOfWeek.SUNDAY, state.firstDayOfWeek)
    }

    @Test
    fun modeStartsFromInitialModeAndIsMutable() {
        val state = BaseCalendarState(
            initialFocusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Weeks(2),
        )

        assertEquals(EpicCalendarMode.Weeks(2), state.mode)

        state.mode = EpicCalendarMode.Month

        assertEquals(EpicCalendarMode.Month, state.mode)
    }
}
