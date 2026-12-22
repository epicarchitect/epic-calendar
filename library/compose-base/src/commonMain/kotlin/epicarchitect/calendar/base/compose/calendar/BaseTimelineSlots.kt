package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import epicarchitect.calendar.base.TimelineEventSegment
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

typealias TimelineEventContent<T> = @Composable BoxScope.(TimelineEventSegment<T>) -> Unit

typealias TimelineDayHeaderContent = @Composable BoxScope.(LocalDate) -> Unit

typealias TimelineTimeLabelContent = @Composable BoxScope.(LocalTime) -> Unit
