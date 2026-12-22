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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import epicarchitect.calendar.base.CalendarZoomModes
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarPageLayout
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.ModeZoomTransition
import epicarchitect.calendar.base.compose.calendar.dateAt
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
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

    LaunchedEffect(state) {
        snapshotFlow { state.pagerState.settledPage }
            .collect(state::syncFocusedDate)
    }

    ModeZoomTransition(
        target = state,
        modeOf = { it.calendarState.mode },
        zoomModes = CalendarZoomModes,
        onModeChange = { nextMode, gesturePosition, size ->
            val layoutWidth = size.width.toFloat()
            val (pageIndex, pageXFraction) = state.pagePositionAt(
                xFraction = gesturePosition.x / layoutWidth,
            )
            val page = state.mapping.pageAt(
                index = pageIndex,
                fixedSixWeekGrid = config.fixedSixWeekGrid,
            )
            state.calendarState.focusedDate = page.dateAt(
                position = Offset(
                    x = pageXFraction * layoutWidth,
                    y = gesturePosition.y,
                ),
                layoutWidth = layoutWidth,
                config = config,
                density = density,
                layoutDirection = layoutDirection,
            )
            state.calendarState.mode = nextMode
        },
    ) { targetState ->
        key(targetState.pagerState) {
            HorizontalPager(
                modifier = modifier,
                state = targetState.pagerState,
                verticalAlignment = Alignment.Top,
                key = { pageIndex -> targetState.mapping.pageKey(pageIndex) },
            ) { pageIndex ->
                val page = remember(
                    pageIndex,
                    targetState.mapping,
                    targetState.calendarState.firstDayOfWeek,
                    config.fixedSixWeekGrid,
                ) {
                    targetState.mapping.pageAt(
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
}
