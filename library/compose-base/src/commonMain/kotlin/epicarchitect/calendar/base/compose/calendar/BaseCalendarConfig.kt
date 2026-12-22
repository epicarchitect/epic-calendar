package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp

data class BaseCalendarConfig(
    val rowsSpacerHeight: Dp,
    val dayOfWeekViewHeight: Dp,
    val dayViewHeight: Dp,
    val dayOfWeekShape: Shape,
    val dayShape: Shape,
    val contentPadding: PaddingValues,
    val displayOutsideDays: Boolean,
    val fixedSixWeekGrid: Boolean,
    val displayDaysOfWeek: Boolean,
)

@Composable
fun rememberBaseCalendarConfig(
    base: BaseCalendarConfig = remember { defaultBaseCalendarConfig() },
    configure: BaseCalendarConfig.() -> BaseCalendarConfig = { this },
): BaseCalendarConfig = remember(base, configure) {
    base.configure()
}
