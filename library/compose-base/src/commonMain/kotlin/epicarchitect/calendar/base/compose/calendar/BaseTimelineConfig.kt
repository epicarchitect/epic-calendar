package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class BaseTimelineConfig(
    val hourHeight: Dp,
    val timeAxisWidth: Dp,
    val dayHeaderHeight: Dp,
    val allDayEventHeight: Dp,
    val eventGap: Dp,
    val eventShape: Shape,
    val allDayShape: Shape,
    val gridLineColor: Color,
    val currentTimeColor: Color,
    val startHour: Int,
    val endHour: Int,
    val showAllDayEvents: Boolean,
    val showCurrentTime: Boolean,
) {
    init {
        require(hourHeight > 0.dp) { "hourHeight must be > 0.dp" }
        require(timeAxisWidth >= 0.dp) { "timeAxisWidth must be >= 0.dp" }
        require(dayHeaderHeight >= 0.dp) { "dayHeaderHeight must be >= 0.dp" }
        require(allDayEventHeight > 0.dp) { "allDayEventHeight must be > 0.dp" }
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

fun defaultBaseTimelineConfig(): BaseTimelineConfig = BaseTimelineConfig(
    hourHeight = 64.dp,
    timeAxisWidth = 52.dp,
    dayHeaderHeight = 58.dp,
    allDayEventHeight = 30.dp,
    eventGap = 2.dp,
    eventShape = RoundedCornerShape(8.dp),
    allDayShape = RoundedCornerShape(7.dp),
    gridLineColor = DefaultGridLineColor,
    currentTimeColor = DefaultCurrentTimeColor,
    startHour = 0,
    endHour = 24,
    showAllDayEvents = true,
    showCurrentTime = true,
)

@Composable
fun rememberBaseTimelineConfig(
    base: BaseTimelineConfig = remember { defaultBaseTimelineConfig() },
    configure: BaseTimelineConfig.() -> BaseTimelineConfig = { this },
): BaseTimelineConfig = remember(base, configure) {
    base.configure()
}

private const val MinutesPerHour = 60
private const val MinHour = 0
private const val MaxStartHour = 23
private const val MinEndHour = 1
private const val MaxEndHour = 24
private val DefaultGridLineColor = Color(0x18FFFFFF)
private val DefaultCurrentTimeColor = Color(0xFFFF5A5F)
