package epicarchitect.calendar.compose.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.base.compose.month.BaseDayContent
import epicarchitect.calendar.base.compose.month.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.month.BaseMonthCalendar
import epicarchitect.calendar.base.compose.month.state.BaseMonthCalendarState
import epicarchitect.calendar.base.compose.month.state.rememberBaseMonthCalendarState
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Composable
fun EpicMonthCalendar(
    modifier: Modifier = Modifier,
    state: BaseMonthCalendarState = rememberBaseMonthCalendarState(),
    ranges: List<ClosedRange<LocalDate>> = emptyList(),
    rangeColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onDayClick: ((LocalDate) -> Unit)? = null,
    onDayOfWeekClick: ((DayOfWeek) -> Unit)? = null,
    dayContent: BaseDayContent = { cell ->
        EpicMonthCalendarDefaults.DayContent(cell)
    },
    dayOfWeekContent: BaseDayOfWeekContent = { dayOfWeek ->
        EpicMonthCalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
) {
    BaseMonthCalendar(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        modifier = modifier,
        state = state,
        ranges = ranges,
        rangeColor = rangeColor,
        onDayClick = onDayClick,
        onDayOfWeekClick = onDayOfWeekClick,
    )
}
