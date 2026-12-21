package epicarchitect.calendar.base.compose.pager

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.base.compose.month.BaseDayContent
import epicarchitect.calendar.base.compose.month.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.month.BaseMonthCalendar
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.monthAt
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BaseCalendarPager(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    state: BaseCalendarPagerState,
    modifier: Modifier = Modifier,
    monthConfig: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
    ranges: List<ClosedRange<LocalDate>> = emptyList(),
    rangeColor: Color? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
    onDayOfWeekClick: ((DayOfWeek) -> Unit)? = null
) {
    HorizontalPager(
        modifier = modifier,
        state = state.pagerState,
        verticalAlignment = Alignment.Top
    ) { page ->
        BaseMonthCalendar(
            dayContent = dayContent,
            dayOfWeekContent = dayOfWeekContent,
            state = rememberBaseMonthCalendarState(
                currentMonth = state.monthRange.monthAt(page),
                config = monthConfig
            ),
            ranges = ranges,
            rangeColor = rangeColor,
            onDayClick = onDayClick,
            onDayOfWeekClick = onDayOfWeekClick
        )
    }
}
