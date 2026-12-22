package epicarchitect.calendar.base.compose.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.intl.Locale
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.firstDayOfWeek
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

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
    timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    initialFocusedDate: LocalDate = remember(timeZone) { todayBySystem(timeZone) },
    locale: Locale = LocalLocale.current,
    firstDayOfWeek: DayOfWeek = remember(locale) { firstDayOfWeek(locale) },
    initialMode: EpicCalendarMode = EpicCalendarMode.Month,
): BaseCalendarState = remember {
    BaseCalendarState(
        initialFocusedDate = initialFocusedDate,
        firstDayOfWeek = firstDayOfWeek,
        initialMode = initialMode,
    )
}
