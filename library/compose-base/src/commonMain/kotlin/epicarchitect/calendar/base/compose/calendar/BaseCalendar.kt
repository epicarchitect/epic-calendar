package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.calculateEpicCalendarPage
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate

@Composable
fun BaseCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    state: BaseCalendarState = rememberBaseCalendarState(),
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    today: LocalDate? = null,
    ranges: BaseCalendarRanges? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
) {
    val resolvedToday = today ?: remember { todayBySystem() }
    val focusedDate = state.focusedDate
    val firstDayOfWeek = state.firstDayOfWeek
    val mode = state.mode
    val page = remember(
        focusedDate,
        firstDayOfWeek,
        mode,
        config.fixedSixWeekGrid,
    ) {
        calculateEpicCalendarPage(
            pageDate = focusedDate,
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
            fixedSixWeekGrid = config.fixedSixWeekGrid,
        )
    }

    BaseCalendarPageLayout(
        page = page,
        config = config,
        today = resolvedToday,
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        modifier = modifier,
        ranges = ranges,
        onDayClick = onDayClick,
    )
}
