package epicarchitect.calendar.compose.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext

@Composable
fun EpicCalendar(
    modifier: Modifier = Modifier,
    today: LocalDate = remember {
        todayBySystem(TimeZoneContext.System.currentTimeZone())
    },
    state: BaseCalendarState = rememberBaseCalendarState(initialFocusedDate = today),
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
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
