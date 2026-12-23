package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

@Composable
internal fun BaseTimelineSection(
    timeline: BaseCalendarTimeline,
    dates: List<LocalDate>,
    dateRange: ClosedRange<LocalDate>,
    now: () -> LocalDateTime,
    modifier: Modifier = Modifier,
    showDayHeader: Boolean = true,
) {
    val eventsStart = maxOf(a = dates.first(), b = dateRange.start)
    val eventsEnd = minOf(a = dates.last(), b = dateRange.endInclusive)
    val events = timeline.events(eventsStart..eventsEnd)

    BaseTimelinePageLayout(
        scrollState = timeline.timeScrollState,
        dates = dates,
        dateRange = dateRange,
        events = events,
        timeline = timeline,
        now = now,
        showDayHeader = showDayHeader,
        modifier = modifier,
    )
}
