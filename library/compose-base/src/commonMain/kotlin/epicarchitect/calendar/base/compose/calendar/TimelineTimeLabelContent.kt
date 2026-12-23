package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalTime

typealias TimelineTimeLabelContent = @Composable BoxScope.(LocalTime) -> Unit
