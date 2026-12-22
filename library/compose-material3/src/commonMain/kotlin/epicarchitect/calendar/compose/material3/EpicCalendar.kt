package epicarchitect.calendar.compose.material3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import kotlinx.datetime.LocalDate

@Composable
fun EpicCalendar(
    modifier: Modifier = Modifier,
    state: BaseCalendarState = rememberBaseCalendarState(),
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    today: LocalDate? = null,
    ranges: BaseCalendarRanges? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
    dayContent: BaseDayContent = { cell ->
        EpicCalendarDefaults.DayContent(cell)
    },
    dayOfWeekContent: BaseDayOfWeekContent = { dayOfWeek ->
        EpicCalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
) {
    BaseCalendar(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        modifier = modifier,
        state = state,
        config = config,
        today = today,
        ranges = ranges,
        onDayClick = onDayClick,
    )
}
