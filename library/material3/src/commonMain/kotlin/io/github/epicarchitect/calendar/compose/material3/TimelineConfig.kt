package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class TimelineConfig(
    val hourHeight: Dp,
    val timeAxisWidth: Dp,
    val eventGap: Dp,
    val eventShape: Shape,
    val startHour: Int,
    val endHour: Int,
) {
    init {
        require(hourHeight > 0.dp) { "hourHeight must be > 0.dp" }
        require(timeAxisWidth >= 0.dp) { "timeAxisWidth must be >= 0.dp" }
        require(eventGap >= 0.dp) { "eventGap must be >= 0.dp" }
        require(startHour in MinHour..MaxStartHour) {
            "startHour must be in $MinHour..$MaxStartHour"
        }
        require(endHour in MinEndHour..MaxEndHour) {
            "endHour must be in $MinEndHour..$MaxEndHour"
        }
        require(startHour < endHour) { "startHour must be < endHour" }
    }

    val startMinute: Int get() = startHour * MinutesPerHour

    val endMinute: Int get() = endHour * MinutesPerHour
}

private const val MinutesPerHour = 60
private const val MinHour = 0
private const val MaxStartHour = 23
private const val MinEndHour = 1
private const val MaxEndHour = 24
