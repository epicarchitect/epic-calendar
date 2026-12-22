package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

fun defaultBaseCalendarConfig() = BaseCalendarConfig(
    rowsSpacerHeight = 4.dp,
    dayOfWeekViewHeight = 40.dp,
    dayViewHeight = 40.dp,
    dayOfWeekShape = RoundedCornerShape(16.dp),
    dayShape = RoundedCornerShape(16.dp),
    contentPadding = PaddingValues(0.dp),
    displayOutsideDays = true,
    fixedSixWeekGrid = true,
    displayDaysOfWeek = true,
)
