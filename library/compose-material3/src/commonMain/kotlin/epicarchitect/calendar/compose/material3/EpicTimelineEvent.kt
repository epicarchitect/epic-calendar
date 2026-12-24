package epicarchitect.calendar.compose.material3

import epicarchitect.calendar.base.TimelineEvent

data class EpicTimelineEvent(
    val event: TimelineEvent,
    val key: Any,
    val title: String,
    val subtitle: String? = null,
)
