package epicarchitect.calendar.compose.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.base.compose.month.BaseDayContent
import epicarchitect.calendar.base.compose.month.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.pager.BaseCalendarPager
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

fun defaultEpicCalendarPagerMonthRange(): ClosedRange<YearMonth> {
    val currentMonth = todayBySystem().yearMonth
    return currentMonth.minus(100, DateTimeUnit.YEAR)..currentMonth.plus(100, DateTimeUnit.YEAR)
}

@Composable
fun EpicCalendarPager(
    modifier: Modifier = Modifier,
    state: BaseCalendarPagerState = rememberBaseCalendarPagerState(
        monthRange = remember { defaultEpicCalendarPagerMonthRange() }
    ),
    monthConfig: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
    ranges: List<ClosedRange<LocalDate>> = emptyList(),
    rangeColor: Color = MaterialTheme.colorScheme.primaryContainer,
    onDayClick: ((LocalDate) -> Unit)? = null,
    onDayOfWeekClick: ((DayOfWeek) -> Unit)? = null,
    dayContent: BaseDayContent = { cell ->
        EpicMonthCalendarDefaults.DayContent(cell)
    },
    dayOfWeekContent: BaseDayOfWeekContent = { dayOfWeek ->
        EpicMonthCalendarDefaults.DayOfWeekContent(dayOfWeek)
    }
) = BaseCalendarPager(
    dayContent = dayContent,
    dayOfWeekContent = dayOfWeekContent,
    state = state,
    modifier = modifier,
    monthConfig = monthConfig,
    ranges = ranges,
    rangeColor = rangeColor,
    onDayClick = onDayClick,
    onDayOfWeekClick = onDayOfWeekClick
)
