package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import io.github.epicarchitect.calendar.compose.base.TimelineEvent
import kotlinx.datetime.LocalDate

data class CalendarTimelineEvent(
    val event: TimelineEvent,
    val key: Any,
    val title: String,
    val subtitle: String? = null,
)

typealias CalendarTimelineEventContent = @Composable BoxScope.(CalendarTimelineEvent, LocalDate) -> Unit
