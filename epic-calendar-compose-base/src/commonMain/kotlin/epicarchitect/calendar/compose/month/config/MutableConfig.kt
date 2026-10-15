package epicarchitect.calendar.compose.month.config

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import kotlinx.datetime.DayOfWeek

@Stable
class MutableBaseMonthCalendarConfig(
    rowsSpacerHeight: Dp,
    dayOfWeekViewHeight: Dp,
    dayOfMonthViewHeight: Dp,
    columnWidth: Dp,
    dayOfWeekShape: Shape,
    dayOfMonthShape: Shape,
    contentPadding: PaddingValues,
    displayDaysOfAdjacentMonths: Boolean,
    displayDaysOfWeek: Boolean,
    daysOfWeek: List<DayOfWeek>
) : BaseMonthCalendarConfig {
    override var rowsSpacerHeight by mutableStateOf(rowsSpacerHeight)
    override var dayOfWeekViewHeight by mutableStateOf(dayOfWeekViewHeight)
    override var dayOfMonthViewHeight by mutableStateOf(dayOfMonthViewHeight)
    override var columnWidth by mutableStateOf(columnWidth)
    override var dayOfWeekShape by mutableStateOf(dayOfWeekShape)
    override var dayOfMonthShape by mutableStateOf(dayOfMonthShape)
    override var contentPadding by mutableStateOf(contentPadding)
    override var displayDaysOfAdjacentMonths by mutableStateOf(displayDaysOfAdjacentMonths)
    override var displayDaysOfWeek by mutableStateOf(displayDaysOfWeek)
    override var daysOfWeek by mutableStateOf(daysOfWeek)
}

@Composable
fun rememberMutableBaseMonthCalendarConfig(
    base: BaseMonthCalendarConfig = remember { defaultBaseMonthCalendarConfig() },
    rowsSpacerHeight: Dp = base.rowsSpacerHeight,
    dayOfWeekViewHeight: Dp = base.dayOfWeekViewHeight,
    dayOfMonthViewHeight: Dp = base.dayOfMonthViewHeight,
    columnWidth: Dp = base.columnWidth,
    dayOfWeekShape: Shape = base.dayOfWeekShape,
    dayOfMonthShape: Shape = base.dayOfMonthShape,
    contentPadding: PaddingValues = base.contentPadding,
    displayDaysOfAdjacentMonths: Boolean = base.displayDaysOfAdjacentMonths,
    displayDaysOfWeek: Boolean = base.displayDaysOfWeek,
    daysOfWeek: List<DayOfWeek> = base.daysOfWeek
): MutableBaseMonthCalendarConfig = remember(
    rowsSpacerHeight,
    dayOfWeekViewHeight,
    dayOfMonthViewHeight,
    columnWidth,
    dayOfWeekShape,
    dayOfMonthShape,
    contentPadding,
    displayDaysOfAdjacentMonths,
    displayDaysOfWeek,
    daysOfWeek
) {
    MutableBaseMonthCalendarConfig(
        rowsSpacerHeight = rowsSpacerHeight,
        dayOfWeekViewHeight = dayOfWeekViewHeight,
        dayOfMonthViewHeight = dayOfMonthViewHeight,
        columnWidth = columnWidth,
        dayOfWeekShape = dayOfWeekShape,
        dayOfMonthShape = dayOfMonthShape,
        contentPadding = contentPadding,
        displayDaysOfAdjacentMonths = displayDaysOfAdjacentMonths,
        displayDaysOfWeek = displayDaysOfWeek,
        daysOfWeek = daysOfWeek
    )
}
