package epicarchitect.calendar.compose.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberSingleDatePickerState
import epicarchitect.calendar.base.compose.pager.BaseCalendarPager
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext

@Composable
fun EpicDatePicker(
    modifier: Modifier = Modifier,
    state: BaseDatePickerState = rememberSingleDatePickerState(),
    today: LocalDate = remember {
        todayBySystem(TimeZoneContext.System.currentTimeZone())
    },
    calendarState: BaseCalendarPagerState = rememberBaseCalendarPagerState(
        dateRange = remember(today) { defaultEpicCalendarPagerDateRange(today) },
        calendarState = rememberBaseCalendarState(initialFocusedDate = today),
    ),
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    selectionColors: EpicSelectionColors = EpicDatePickerDefaults.colors(),
    dayContent: BaseDayContent = { cell ->
        EpicDatePickerDefaults.DayContent(
            cell = cell,
            state = state,
            selectionColors = selectionColors,
        )
    },
    dayOfWeekContent: BaseDayOfWeekContent = { dayOfWeek ->
        EpicCalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
) {
    val onDayClick = remember(state) { state::toggleDateSelection }
    val selectionRanges = state.selectionRanges
    val ranges = remember(selectionRanges, selectionColors.containerColor) {
        BaseCalendarRanges(
            values = selectionRanges,
            color = selectionColors.containerColor,
        )
    }

    BaseCalendarPager(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        modifier = modifier,
        state = calendarState,
        config = config,
        today = today,
        ranges = ranges,
        onDayClick = onDayClick,
    )
}
