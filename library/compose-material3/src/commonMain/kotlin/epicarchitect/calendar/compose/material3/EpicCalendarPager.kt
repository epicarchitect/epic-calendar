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
import epicarchitect.calendar.base.compose.pager.BaseCalendarPager
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private const val DefaultPagerRangeYears = 100

fun defaultEpicCalendarPagerDateRange(today: LocalDate): ClosedRange<LocalDate> {
    val rangeStart = today.minus(
        value = DefaultPagerRangeYears,
        unit = DateTimeUnit.YEAR,
    )
    val rangeEnd = today.plus(
        value = DefaultPagerRangeYears,
        unit = DateTimeUnit.YEAR,
    )
    return rangeStart..rangeEnd
}

@Composable
fun EpicCalendarPager(
    modifier: Modifier = Modifier,
    today: LocalDate = remember {
        todayBySystem(TimeZoneContext.System.currentTimeZone())
    },
    state: BaseCalendarPagerState = rememberBaseCalendarPagerState(
        dateRange = remember(today) { defaultEpicCalendarPagerDateRange(today) },
        calendarState = rememberBaseCalendarState(initialFocusedDate = today),
    ),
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
    BaseCalendarPager(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        state = state,
        modifier = modifier,
        config = config,
        today = today,
        ranges = ranges,
        onDayClick = onDayClick,
    )
}
