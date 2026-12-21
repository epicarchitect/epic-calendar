package epicarchitect.calendar.compose.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.calendar.base.compose.month.BaseDayContent
import epicarchitect.calendar.base.compose.month.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.pager.BaseCalendarPager

@Composable
fun EpicDatePicker(
    modifier: Modifier = Modifier,
    state: BaseDatePickerState = rememberBaseDatePickerState(
        monthRange = remember { defaultEpicCalendarPagerMonthRange() },
    ),
    selectionColors: EpicSelectionColors = EpicDatePickerDefaults.colors(),
    dayContent: BaseDayContent = { cell ->
        EpicDatePickerDefaults.DayContent(
            cell = cell,
            state = state,
            selectionColors = selectionColors,
        )
    },
    dayOfWeekContent: BaseDayOfWeekContent = { dayOfWeek ->
        EpicMonthCalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
) {
    val onDayClick = remember(state) { state::toggleDateSelection }

    BaseCalendarPager(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        modifier = modifier,
        state = state.pagerState,
        ranges = state.selectionRanges,
        rangeColor = selectionColors.containerColor,
        onDayClick = onDayClick,
    )
}
