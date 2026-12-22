package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.firstDayOfWeekBySystem
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Stable
class BaseCalendarState(
    initialFocusedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    initialMode: EpicCalendarMode,
) {
    var focusedDate by mutableStateOf(initialFocusedDate)

    var firstDayOfWeek by mutableStateOf(firstDayOfWeek)

    var mode by mutableStateOf(initialMode)
}

@Composable
fun rememberBaseCalendarState(
    initialFocusedDate: LocalDate = remember { todayBySystem() },
    firstDayOfWeek: DayOfWeek = remember { firstDayOfWeekBySystem() },
    initialMode: EpicCalendarMode = EpicCalendarMode.Month,
): BaseCalendarState = remember {
    BaseCalendarState(
        initialFocusedDate = initialFocusedDate,
        firstDayOfWeek = firstDayOfWeek,
        initialMode = initialMode,
    )
}
