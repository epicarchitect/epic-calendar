package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.TimelineZoomModes
import epicarchitect.calendar.base.isSupportedTimelineMode
import epicarchitect.calendar.base.localDateTimeBySystem
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BaseTimelinePager(
    state: BaseTimelineState,
    events: List<TimelineEvent>,
    eventContent: TimelineEventContent,
    dayHeaderContent: TimelineDayHeaderContent,
    timeLabelContent: TimelineTimeLabelContent,
    modifier: Modifier = Modifier,
    eventKey: (TimelineEvent) -> Any = { it },
    config: BaseTimelineConfig = rememberBaseTimelineConfig(),
    now: LocalDateTime = remember {
        localDateTimeBySystem(TimeZoneContext.System.currentTimeZone())
    },
) {
    require(isSupportedTimelineMode(state.calendarState.mode)) {
        "Timeline supports Days(1..7) and Weeks(1) modes"
    }
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val timeScrollState = state.timeScrollState

    LaunchedEffect(state) {
        snapshotFlow { state.pagerState.pagerState.settledPage }
            .collect(state.pagerState::syncFocusedDate)
    }

    LaunchedEffect(timeScrollState) {
        state.scrollToTime(
            time = state.initialScrollTime,
            config = config,
            density = density,
        )
    }

    ModeZoomTransition(
        target = state,
        modeOf = { it.calendarState.mode },
        zoomModes = TimelineZoomModes,
        onModeChange = { nextMode, gesturePosition, size ->
            val layoutWidth = size.width.toFloat()
            val (pageIndex, pageXFraction) = state.pagerState.pagePositionAt(
                xFraction = gesturePosition.x / layoutWidth,
            )
            val dates = state.pagerState.mapping.pageAt(
                index = pageIndex,
                fixedSixWeekGrid = false,
            ).rows.flatten()
            state.calendarState.focusedDate = dates.timelineDateAt(
                x = pageXFraction * layoutWidth,
                layoutWidth = layoutWidth,
                config = config,
                density = density,
                layoutDirection = layoutDirection,
            )
            state.calendarState.mode = nextMode
        },
    ) { targetState ->
        key(targetState.pagerState.pagerState) {
            HorizontalPager(
                modifier = modifier,
                state = targetState.pagerState.pagerState,
                key = { pageIndex ->
                    targetState.pagerState.mapping.pageKey(pageIndex)
                },
            ) { pageIndex ->
                val dates = remember(
                    pageIndex,
                    targetState.pagerState,
                    targetState.calendarState.firstDayOfWeek,
                ) {
                    targetState.pagerState.mapping.pageAt(
                        index = pageIndex,
                        fixedSixWeekGrid = false,
                    ).rows.flatten()
                }

                BaseTimelinePageLayout(
                    scrollState = targetState.timeScrollState,
                    dates = dates,
                    events = events,
                    eventKey = eventKey,
                    config = config,
                    now = now,
                    eventContent = eventContent,
                    dayHeaderContent = dayHeaderContent,
                    timeLabelContent = timeLabelContent,
                )
            }
        }
    }
}
