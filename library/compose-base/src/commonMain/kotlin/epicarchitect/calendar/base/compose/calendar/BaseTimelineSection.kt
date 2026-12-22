package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Composable
internal fun BaseTimelineSection(
    timeline: BaseCalendarTimeline,
    dates: List<LocalDate>,
    now: () -> LocalDateTime,
    modifier: Modifier = Modifier,
    showDayHeader: Boolean = true,
) {
    val density = LocalDensity.current
    val config = timeline.config

    LaunchedEffect(timeline.timeScrollState, timeline.initialScrollTime, config, density) {
        val time = timeline.initialScrollTime
        val timeMinute = time.hour * MinutesPerHour + time.minute
        val targetMinute = timeMinute
            .coerceIn(config.startMinute..config.endMinute) - config.startMinute
        val hourHeightPx = with(density) { config.hourHeight.toPx() }
        val offsetPx = (hourHeightPx * targetMinute / MinutesPerHour).toInt()
        timeline.timeScrollState.scrollTo(offsetPx)
    }

    val events = timeline.events(dates.first()..dates.last())

    BaseTimelinePageLayout(
        scrollState = timeline.timeScrollState,
        dates = dates,
        events = events,
        timeline = timeline,
        now = now,
        showDayHeader = showDayHeader,
        modifier = modifier,
    )
}

private const val MinutesPerHour = 60
