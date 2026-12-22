package epicarchitect.calendar.compose.material3

import epicarchitect.calendar.base.TimelineEvent

data class EpicTimelineEvent(
    val event: TimelineEvent,
    val item: EpicTimelineItem,
)
