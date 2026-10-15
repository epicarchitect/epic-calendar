package epicarchitect.calendar.compose.month.config

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import kotlinx.datetime.DayOfWeek

@Immutable
data class ImmutableBaseMonthCalendarConfig(
    override val rowsSpacerHeight: Dp,
    override val dayOfWeekViewHeight: Dp,
    override val dayOfMonthViewHeight: Dp,
    override val columnWidth: Dp,
    override val dayOfWeekShape: Shape,
    override val dayOfMonthShape: Shape,
    override val contentPadding: PaddingValues,
    override val displayDaysOfAdjacentMonths: Boolean,
    override val displayDaysOfWeek: Boolean,
    override val daysOfWeek: List<DayOfWeek>
) : BaseMonthCalendarConfig

@Composable
fun rememberBaseMonthCalendarConfig(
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
): BaseMonthCalendarConfig = remember(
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
    ImmutableBaseMonthCalendarConfig(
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
