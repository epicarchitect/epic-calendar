package epicarchitect.sample

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.defaultBaseMonthCalendarConfig

/**
 * Example of an observable [BaseMonthCalendarConfig] implementation: every property is backed by
 * Compose snapshot state, so the calendar reacts to changes without recreating the config.
 */
@Stable
class MutableMonthCalendarConfig(
    base: BaseMonthCalendarConfig = defaultBaseMonthCalendarConfig()
) : BaseMonthCalendarConfig {
    override var rowsSpacerHeight by mutableStateOf(base.rowsSpacerHeight)
    override var dayOfWeekViewHeight by mutableStateOf(base.dayOfWeekViewHeight)
    override var dayOfMonthViewHeight by mutableStateOf(base.dayOfMonthViewHeight)
    override var columnWidth by mutableStateOf(base.columnWidth)
    override var dayOfWeekShape by mutableStateOf(base.dayOfWeekShape)
    override var dayOfMonthShape by mutableStateOf(base.dayOfMonthShape)
    override var contentPadding by mutableStateOf(base.contentPadding)
    override var displayDaysOfAdjacentMonths by mutableStateOf(base.displayDaysOfAdjacentMonths)
    override var displayDaysOfWeek by mutableStateOf(base.displayDaysOfWeek)
    override var daysOfWeek by mutableStateOf(base.daysOfWeek)
}

@Composable
fun rememberMutableMonthCalendarConfig(
    base: BaseMonthCalendarConfig = remember { defaultBaseMonthCalendarConfig() }
): MutableMonthCalendarConfig = remember(base) {
    MutableMonthCalendarConfig(base = base)
}
