package epicarchitect.calendar.compose.pager

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.compose.month.BaseDayContent
import epicarchitect.calendar.compose.month.BaseDayOfWeekContent
import epicarchitect.calendar.compose.month.BaseMonthCalendar
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.getByIndex
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BaseCalendarPager(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    state: BaseCalendarPagerState = rememberBaseCalendarPagerState(),
    monthConfig: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
    ranges: List<ClosedRange<LocalDate>> = emptyList(),
    rangeColor: Color = Color.Unspecified,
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
                currentMonth = remember(state.monthRange, page) {
                    state.monthRange.getByIndex(page)
                },
                config = monthConfig
            ),
            ranges = ranges,
            rangeColor = rangeColor,
            onDayClick = onDayClick,
            onDayOfWeekClick = onDayOfWeekClick
        )
    }
}
