package epicarchitect.calendar.compose.month.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.EpicMonth
import epicarchitect.calendar.calculateEpicCalendarGridInfo
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.todayBySystem
import kotlinx.datetime.LocalDate

@Stable
class BaseMonthCalendarState(
    config: BaseMonthCalendarConfig,
    currentMonth: EpicMonth,
    today: LocalDate
) {
    var config by mutableStateOf(config)
    var currentMonth by mutableStateOf(currentMonth)
    var today by mutableStateOf(today)

    val dateGridInfo by derivedStateOf {
        calculateEpicCalendarGridInfo(
            currentMonth = this.currentMonth,
            displayDaysOfAdjacentMonths = this.config.displayDaysOfAdjacentMonths,
            daysOfWeek = this.config.daysOfWeek
        )
    }
}

@Composable
fun rememberBaseMonthCalendarState(
    config: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
    currentMonth: EpicMonth = remember { EpicMonth.now() },
    today: LocalDate? = null
): BaseMonthCalendarState {
    val resolvedToday = today ?: remember { todayBySystem() }

    return remember(
        currentMonth,
        config,
        resolvedToday
    ) {
        BaseMonthCalendarState(
            config = config,
            currentMonth = currentMonth,
            today = resolvedToday
        )
    }
}
