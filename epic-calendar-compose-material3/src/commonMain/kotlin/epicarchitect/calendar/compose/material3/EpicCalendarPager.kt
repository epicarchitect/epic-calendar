package epicarchitect.calendar.compose.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.compose.month.BaseDayContent
import epicarchitect.calendar.compose.month.BaseDayOfWeekContent
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.compose.pager.BaseCalendarPager
import epicarchitect.calendar.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.compose.pager.state.rememberBaseCalendarPagerState
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Composable
fun EpicCalendarPager(
    modifier: Modifier = Modifier,
    state: BaseCalendarPagerState = rememberBaseCalendarPagerState(),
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
    modifier = modifier,
    state = state,
    monthConfig = monthConfig,
    ranges = ranges,
    rangeColor = rangeColor,
    onDayClick = onDayClick,
    onDayOfWeekClick = onDayOfWeekClick
)
