package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.BaseTimelinePager
import epicarchitect.calendar.base.compose.calendar.BaseTimelineState
import epicarchitect.calendar.base.compose.calendar.TimelineDayHeaderContent
import epicarchitect.calendar.base.compose.calendar.TimelineTimeLabelContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineState
import epicarchitect.calendar.base.localDateTimeBySystem
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext

@Composable
fun EpicTimelinePager(
    modifier: Modifier = Modifier,
    now: LocalDateTime = remember {
        localDateTimeBySystem(TimeZoneContext.System.currentTimeZone())
    },
    state: BaseTimelineState = rememberBaseTimelineState(
        dateRange = remember(now.date) { defaultEpicCalendarPagerDateRange(now.date) },
        initialFocusedDate = now.date,
    ),
    events: List<EpicTimelineEvent> = emptyList(),
    eventKey: (TimelineEvent) -> Any = { it },
    config: BaseTimelineConfig = rememberBaseTimelineConfig(),
    eventContent: @Composable BoxScope.(TimelineEventSegment, EpicTimelineItem) -> Unit = { segment, item ->
        EpicTimelineDefaults.EventContent(
            segment = segment,
            item = item,
        )
    },
    dayHeaderContent: TimelineDayHeaderContent = { date ->
        EpicTimelineDefaults.DayHeaderContent(date)
    },
    timeLabelContent: TimelineTimeLabelContent = { time ->
        EpicTimelineDefaults.TimeLabelContent(time)
    },
) {
    val timelineEvents = remember(events) {
        events.map { it.event }
    }
    val itemsByKey = remember(events, eventKey) {
        events.associate { eventKey(it.event) to it.item }
    }
    BaseTimelinePager(
        state = state,
        events = timelineEvents,
        eventKey = eventKey,
        eventContent = { segment ->
            eventContent(segment, itemsByKey.getValue(eventKey(segment.event)))
        },
        dayHeaderContent = dayHeaderContent,
        timeLabelContent = timeLabelContent,
        modifier = modifier,
        config = config,
        now = now,
    )
}
