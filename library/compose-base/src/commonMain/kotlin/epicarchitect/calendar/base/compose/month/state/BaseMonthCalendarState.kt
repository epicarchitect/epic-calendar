package epicarchitect.calendar.base.compose.month.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.base.calculateEpicCalendarGridInfo
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

@Stable
class BaseMonthCalendarState(
    config: BaseMonthCalendarConfig,
    currentMonth: YearMonth,
    today: LocalDate,
) {
    var config by mutableStateOf(config)
    var currentMonth by mutableStateOf(currentMonth)
    var today by mutableStateOf(today)

    val dateGridInfo by derivedStateOf {
        calculateEpicCalendarGridInfo(
            currentMonth = this.currentMonth,
            fixedSixWeekGrid = this.config.fixedSixWeekGrid,
            daysOfWeek = this.config.daysOfWeek,
        )
    }
}

@Composable
fun rememberBaseMonthCalendarState(
    config: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
    currentMonth: YearMonth = remember { todayBySystem().yearMonth },
    today: LocalDate? = null,
): BaseMonthCalendarState {
    val resolvedToday = today ?: remember { todayBySystem() }

    val state = remember(currentMonth) {
        BaseMonthCalendarState(
            config = config,
            currentMonth = currentMonth,
            today = resolvedToday,
        )
    }

    SideEffect(config) {
        state.config = config
    }
    SideEffect(resolvedToday) {
        state.today = resolvedToday
    }

    return state
}
