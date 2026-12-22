package epicarchitect.calendar.base.compose.pager

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarPageLayout
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarConfig
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BaseCalendarPager(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    state: BaseCalendarPagerState,
    modifier: Modifier = Modifier,
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    today: LocalDate = remember {
        todayBySystem(TimeZoneContext.System.currentTimeZone())
    },
    ranges: BaseCalendarRanges? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
) {
    LaunchedEffect(state) {
        snapshotFlow { state.pagerState.settledPage }
            .collect(state::syncFocusedDate)
    }

    key(state.pagerState) {
        HorizontalPager(
            modifier = modifier,
            state = state.pagerState,
            verticalAlignment = Alignment.Top,
            key = { pageIndex -> state.mapping.pageKey(pageIndex) },
        ) { pageIndex ->
            val page = remember(
                pageIndex,
                state.mapping,
                state.calendarState.firstDayOfWeek,
                config.fixedSixWeekGrid,
            ) {
                state.mapping.pageAt(
                    index = pageIndex,
                    fixedSixWeekGrid = config.fixedSixWeekGrid,
                )
            }

            BaseCalendarPageLayout(
                page = page,
                config = config,
                today = today,
                dayContent = dayContent,
                dayOfWeekContent = dayOfWeekContent,
                modifier = Modifier.fillMaxWidth(),
                ranges = ranges,
                onDayClick = onDayClick,
            )
        }
    }
}
