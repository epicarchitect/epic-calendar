package epicarchitect.calendar.base.compose.month.config

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import kotlinx.datetime.DayOfWeek

data class BaseMonthCalendarConfig(
    val rowsSpacerHeight: Dp,
    val dayOfWeekViewHeight: Dp,
    val dayOfMonthViewHeight: Dp,
    val dayOfWeekShape: Shape,
    val dayOfMonthShape: Shape,
    val contentPadding: PaddingValues,
    val displayDaysOfAdjacentMonths: Boolean,
    val fixedSixWeekGrid: Boolean,
    val displayDaysOfWeek: Boolean,
    val daysOfWeek: List<DayOfWeek>,
)

@Composable
fun rememberBaseMonthCalendarConfig(
    base: BaseMonthCalendarConfig = remember { defaultBaseMonthCalendarConfig() },
    configure: BaseMonthCalendarConfig.() -> BaseMonthCalendarConfig = { this },
): BaseMonthCalendarConfig = remember(base, configure) {
    base.configure()
}
