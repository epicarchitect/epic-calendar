package epicarchitect.calendar.compose.month.config

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import kotlinx.datetime.DayOfWeek

interface BaseMonthCalendarConfig {
    val rowsSpacerHeight: Dp
    val dayOfWeekViewHeight: Dp
    val dayOfMonthViewHeight: Dp
    val columnWidth: Dp
    val dayOfWeekShape: Shape
    val dayOfMonthShape: Shape
    val contentPadding: PaddingValues
    val displayDaysOfAdjacentMonths: Boolean
    val displayDaysOfWeek: Boolean
    val daysOfWeek: List<DayOfWeek>
}
