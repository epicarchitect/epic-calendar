package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.Density
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.firstDayOfWeek
import epicarchitect.calendar.base.isSupportedTimelineMode
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

@Stable
class BaseTimelineState internal constructor(
    val calendarState: BaseCalendarState,
    val pagerState: BaseCalendarPagerState,
    val timeScrollState: ScrollState,
    internal val initialScrollTime: LocalTime,
) {
    init {
        require(isSupportedTimelineMode(calendarState.mode)) {
            "Timeline supports Days(1..7) and Weeks(1) modes"
        }
    }

    suspend fun scrollToTime(
        time: LocalTime,
        config: BaseTimelineConfig,
        density: Density,
    ) {
        val timeMinute = time.hour * MinutesPerHour + time.minute
        val targetMinute = timeMinute
            .coerceIn(config.startMinute..config.endMinute) - config.startMinute
        val hourHeightPx = with(density) { config.hourHeight.toPx() }
        val offsetPx = (hourHeightPx * targetMinute / MinutesPerHour).toInt()

        timeScrollState.scrollTo(offsetPx)
    }
}

@Composable
fun rememberBaseTimelineState(
    dateRange: ClosedRange<LocalDate>,
    timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    initialFocusedDate: LocalDate = remember(timeZone) { todayBySystem(timeZone) },
    locale: Locale = LocalLocale.current,
    firstDayOfWeek: DayOfWeek = remember(locale) { firstDayOfWeek(locale) },
    initialMode: EpicCalendarMode = EpicCalendarMode.Days(1),
    initialScrollTime: LocalTime = remember {
        LocalTime(
            hour = DefaultInitialHour,
            minute = 0,
        )
    },
): BaseTimelineState {
    val calendarState = rememberBaseCalendarState(
        timeZone = timeZone,
        initialFocusedDate = initialFocusedDate,
        locale = locale,
        firstDayOfWeek = firstDayOfWeek,
        initialMode = initialMode,
    )
    val pagerState = rememberBaseCalendarPagerState(
        dateRange = dateRange,
        calendarState = calendarState,
    )
    val timeScrollState = rememberScrollState()

    return remember(calendarState, pagerState, timeScrollState) {
        BaseTimelineState(
            calendarState = calendarState,
            pagerState = pagerState,
            timeScrollState = timeScrollState,
            initialScrollTime = initialScrollTime,
        )
    }
}

private const val MinutesPerHour = 60
private const val DefaultInitialHour = 8
