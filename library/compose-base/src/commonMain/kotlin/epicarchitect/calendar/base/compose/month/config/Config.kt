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
    val daysOfWeek: List<DayOfWeek>
)

@Composable
fun rememberBaseMonthCalendarConfig(
    base: BaseMonthCalendarConfig = remember { defaultBaseMonthCalendarConfig() },
    rowsSpacerHeight: Dp = base.rowsSpacerHeight,
    dayOfWeekViewHeight: Dp = base.dayOfWeekViewHeight,
    dayOfMonthViewHeight: Dp = base.dayOfMonthViewHeight,
    dayOfWeekShape: Shape = base.dayOfWeekShape,
    dayOfMonthShape: Shape = base.dayOfMonthShape,
    contentPadding: PaddingValues = base.contentPadding,
    displayDaysOfAdjacentMonths: Boolean = base.displayDaysOfAdjacentMonths,
    fixedSixWeekGrid: Boolean = base.fixedSixWeekGrid,
    displayDaysOfWeek: Boolean = base.displayDaysOfWeek,
    daysOfWeek: List<DayOfWeek> = base.daysOfWeek
): BaseMonthCalendarConfig = remember(
    rowsSpacerHeight,
    dayOfWeekViewHeight,
    dayOfMonthViewHeight,
    dayOfWeekShape,
    dayOfMonthShape,
    contentPadding,
    displayDaysOfAdjacentMonths,
    fixedSixWeekGrid,
    displayDaysOfWeek,
    daysOfWeek
) {
    BaseMonthCalendarConfig(
        rowsSpacerHeight = rowsSpacerHeight,
        dayOfWeekViewHeight = dayOfWeekViewHeight,
        dayOfMonthViewHeight = dayOfMonthViewHeight,
        dayOfWeekShape = dayOfWeekShape,
        dayOfMonthShape = dayOfMonthShape,
        contentPadding = contentPadding,
        displayDaysOfAdjacentMonths = displayDaysOfAdjacentMonths,
        fixedSixWeekGrid = fixedSixWeekGrid,
        displayDaysOfWeek = displayDaysOfWeek,
        daysOfWeek = daysOfWeek
    )
}
