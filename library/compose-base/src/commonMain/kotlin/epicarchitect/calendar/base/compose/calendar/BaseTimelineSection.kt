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
) {
    val eventsStart = maxOf(a = dates.first(), b = dateRange.start)
    val eventsEnd = minOf(a = dates.last(), b = dateRange.endInclusive)
    val events = timeline.events(eventsStart..eventsEnd)
    require(events.map { it.key }.toSet().size == events.size) {
        "timeline event keys must be unique within the page"
    }

    BaseTimelinePageLayout(
        scrollState = timeline.timeScrollState,
        dates = dates,
        dateRange = dateRange,
        events = events,
        timeline = timeline,
        now = now,
        modifier = modifier,
    )
}
