package epicarchitect.calendar.compose.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.BaseTimelinePager
import epicarchitect.calendar.base.compose.calendar.BaseTimelineState
import epicarchitect.calendar.base.compose.calendar.TimelineDayHeaderContent
import epicarchitect.calendar.base.compose.calendar.TimelineEventContent
import epicarchitect.calendar.base.compose.calendar.TimelineTimeLabelContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineState
import kotlinx.datetime.LocalDateTime

@Composable
fun EpicTimelinePager(
    modifier: Modifier = Modifier,
    state: BaseTimelineState = rememberBaseTimelineState(
        dateRange = remember { defaultEpicCalendarPagerDateRange() },
    ),
    events: List<TimelineEvent<EpicTimelineItem>> = emptyList(),
    config: BaseTimelineConfig = rememberBaseTimelineConfig(),
    now: LocalDateTime? = null,
    eventContent: TimelineEventContent<EpicTimelineItem> = { segment ->
        EpicTimelineDefaults.EventContent(segment)
    },
    dayHeaderContent: TimelineDayHeaderContent = { date ->
        EpicTimelineDefaults.DayHeaderContent(date)
    },
    timeLabelContent: TimelineTimeLabelContent = { time ->
        EpicTimelineDefaults.TimeLabelContent(time)
    },
) {
    BaseTimelinePager(
        state = state,
        events = events,
        eventContent = eventContent,
        dayHeaderContent = dayHeaderContent,
        timeLabelContent = timeLabelContent,
        modifier = modifier,
        config = config,
        now = now,
    )
}
