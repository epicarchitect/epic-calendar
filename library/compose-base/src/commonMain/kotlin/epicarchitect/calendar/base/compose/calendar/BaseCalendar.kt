package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.CalendarZoomModes
import epicarchitect.calendar.base.calculateEpicCalendarPage
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext

@Composable
fun BaseCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    today: LocalDate = remember {
        todayBySystem(TimeZoneContext.System.currentTimeZone())
    },
    state: BaseCalendarState = rememberBaseCalendarState(initialFocusedDate = today),
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    ranges: BaseCalendarRanges? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
) {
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

    ModeZoomTransition(
        target = state.mode to page,
        modeOf = { it.first },
        zoomModes = CalendarZoomModes,
        onModeChange = { state.mode = it },
    ) { [_, targetPage] ->
        BaseCalendarPageLayout(
            page = targetPage,
            config = config,
            today = today,
            dayContent = dayContent,
            dayOfWeekContent = dayOfWeekContent,
            modifier = modifier,
            ranges = ranges,
            onDayClick = onDayClick,
        )
    }
}
