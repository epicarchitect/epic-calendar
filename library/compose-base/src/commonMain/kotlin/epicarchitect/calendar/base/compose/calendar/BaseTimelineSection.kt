package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
