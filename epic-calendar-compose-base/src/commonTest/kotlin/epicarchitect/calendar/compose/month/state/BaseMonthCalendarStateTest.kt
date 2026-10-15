package epicarchitect.calendar.compose.month.state

import epicarchitect.calendar.EpicMonth
import epicarchitect.calendar.compose.month.config.MutableBaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.defaultBaseMonthCalendarConfig
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class BaseMonthCalendarStateTest {

    private fun createConfig() = defaultBaseMonthCalendarConfig().let { default ->
        MutableBaseMonthCalendarConfig(
            rowsSpacerHeight = default.rowsSpacerHeight,
            dayOfWeekViewHeight = default.dayOfWeekViewHeight,
            dayOfMonthViewHeight = default.dayOfMonthViewHeight,
            columnWidth = default.columnWidth,
            dayOfWeekShape = default.dayOfWeekShape,
            dayOfMonthShape = default.dayOfMonthShape,
            contentPadding = default.contentPadding,
            displayDaysOfAdjacentMonths = default.displayDaysOfAdjacentMonths,
            displayDaysOfWeek = default.displayDaysOfWeek,
            daysOfWeek = default.daysOfWeek
        )
    }

    @Test
    fun dateGridInfoFollowsCurrentMonthChange() {
        val state = BaseMonthCalendarState(
            config = createConfig(),
            currentMonth = EpicMonth(2026, Month.OCTOBER),
            today = LocalDate(2026, 10, 15)
        )

        assertEquals(Month.OCTOBER, state.dateGridInfo.currentMonth.month)

        state.currentMonth = EpicMonth(2026, Month.NOVEMBER)

        assertEquals(Month.NOVEMBER, state.dateGridInfo.currentMonth.month)
    }

    @Test
    fun dateGridInfoFollowsConfigChanges() {
        val config = createConfig()
        val state = BaseMonthCalendarState(
            config = config,
            currentMonth = EpicMonth(2026, Month.OCTOBER),
            today = LocalDate(2026, 10, 15)
        )

        val fullGrid = state.dateGridInfo.dateMatrix.flatten()

        config.displayDaysOfAdjacentMonths = false

        val reducedGrid = state.dateGridInfo.dateMatrix.flatten()

        assertEquals(42, fullGrid.size)
        assertNotEquals(fullGrid.size, reducedGrid.size)
    }
}
