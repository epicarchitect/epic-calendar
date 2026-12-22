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
import epicarchitect.calendar.base.TimelineEvent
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

    key(state.pagerState.pagerState) {
        HorizontalPager(
            modifier = modifier,
            state = state.pagerState.pagerState,
            key = { pageIndex ->
                state.pagerState.mapping.pageKey(pageIndex)
            },
        ) { pageIndex ->
            val dates = remember(
                pageIndex,
                state.pagerState,
                state.calendarState.firstDayOfWeek,
            ) {
                state.pagerState.mapping.pageAt(
                    index = pageIndex,
                    fixedSixWeekGrid = false,
                ).rows.flatten()
            }

            BaseTimelinePageLayout(
                scrollState = timeScrollState,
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
