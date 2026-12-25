package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import epicarchitect.calendar.base.TimelineEvent
import kotlinx.datetime.LocalDate

data class EpicTimelineEvent(
    val event: TimelineEvent,
    val key: Any,
    val title: String,
    val subtitle: String? = null,
)

typealias EpicTimelineEventContent = @Composable BoxScope.(EpicTimelineEvent, LocalDate) -> Unit
