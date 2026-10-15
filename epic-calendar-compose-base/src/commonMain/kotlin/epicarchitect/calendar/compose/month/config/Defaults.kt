package epicarchitect.calendar.compose.month.config

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.daysOfWeekSortedBy
import epicarchitect.calendar.firstDayOfWeekBySystem

fun defaultBaseMonthCalendarConfig() = ImmutableBaseMonthCalendarConfig(
    rowsSpacerHeight = 4.dp,
    dayOfWeekViewHeight = 40.dp,
    dayOfMonthViewHeight = 40.dp,
    columnWidth = 40.dp,
    dayOfWeekShape = RoundedCornerShape(16.dp),
    dayOfMonthShape = RoundedCornerShape(16.dp),
    contentPadding = PaddingValues(0.dp),
    displayDaysOfAdjacentMonths = true,
    displayDaysOfWeek = true,
    daysOfWeek = daysOfWeekSortedBy(firstDayOfWeekBySystem())
)
