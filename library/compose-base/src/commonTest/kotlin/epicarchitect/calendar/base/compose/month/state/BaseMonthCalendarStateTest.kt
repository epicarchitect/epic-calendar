package epicarchitect.calendar.base.compose.month.state

import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class BaseMonthCalendarStateTest {

    @Test
    fun dateGridInfoFollowsCurrentMonthChange() {
        val state = BaseMonthCalendarState(
            config = defaultBaseMonthCalendarConfig(),
            currentMonth = YearMonth(2026, Month.OCTOBER),
            today = LocalDate(2026, 10, 15),
        )

        assertEquals(Month.OCTOBER, state.dateGridInfo.currentMonth.month)

        state.currentMonth = YearMonth(2026, Month.NOVEMBER)

        assertEquals(Month.NOVEMBER, state.dateGridInfo.currentMonth.month)
    }

    @Test
    fun dateGridInfoFollowsConfigChanges() {
        val config = defaultBaseMonthCalendarConfig()
        val state = BaseMonthCalendarState(
            config = config,
            currentMonth = YearMonth(2026, Month.OCTOBER),
            today = LocalDate(2026, 10, 15),
        )

        val fullGrid = state.dateGridInfo.dateMatrix.flatten()

        state.config = config.copy(fixedSixWeekGrid = false)

        val reducedGrid = state.dateGridInfo.dateMatrix.flatten()

        assertEquals(42, fullGrid.size)
        assertNotEquals(fullGrid.size, reducedGrid.size)
    }

    @Test
    fun hidingAdjacentDaysDoesNotChangeGridRows() {
        val config = defaultBaseMonthCalendarConfig()
        val state = BaseMonthCalendarState(
            config = config,
            currentMonth = YearMonth(2026, Month.OCTOBER),
            today = LocalDate(2026, 10, 15),
        )

        state.config = config.copy(displayDaysOfAdjacentMonths = false)

        assertEquals(42, state.dateGridInfo.dateMatrix.flatten().size)
    }
}
