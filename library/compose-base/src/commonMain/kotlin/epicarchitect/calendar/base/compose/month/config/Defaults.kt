package epicarchitect.calendar.base.compose.month.config

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.daysOfWeekSortedBy
import epicarchitect.calendar.base.firstDayOfWeekBySystem

fun defaultBaseMonthCalendarConfig() = BaseMonthCalendarConfig(
    rowsSpacerHeight = 4.dp,
    dayOfWeekViewHeight = 40.dp,
    dayOfMonthViewHeight = 40.dp,
    dayOfWeekShape = RoundedCornerShape(16.dp),
    dayOfMonthShape = RoundedCornerShape(16.dp),
    contentPadding = PaddingValues(0.dp),
    displayDaysOfAdjacentMonths = true,
    fixedSixWeekGrid = true,
    displayDaysOfWeek = true,
    daysOfWeek = daysOfWeekSortedBy(firstDayOfWeekBySystem()),
)
