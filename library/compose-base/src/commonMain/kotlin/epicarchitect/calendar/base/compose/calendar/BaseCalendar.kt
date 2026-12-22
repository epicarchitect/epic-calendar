package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarPage
import epicarchitect.calendar.base.defaultBaseCalendarZoom
import epicarchitect.calendar.base.localDateTimeBySystem
import epicarchitect.calendar.base.supportsTimeline
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZoneContext

typealias BaseCalendarRangesContent = @Composable (ClosedRange<LocalDate>) -> BaseCalendarRanges?

@Suppress("LongParameterList")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BaseCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
    now: LocalDateTime = remember {
        localDateTimeBySystem(TimeZoneContext.System.currentTimeZone())
    },
    userScrollEnabled: Boolean = true,
    zoom: BaseCalendarZoom = defaultBaseCalendarZoom(),
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    ranges: BaseCalendarRangesContent = { null },
    onDayClick: ((LocalDate) -> Unit)? = null,
    timeline: BaseCalendarTimeline? = null,
) {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val currentNow = rememberUpdatedState(now)
    val nowProvider = remember { { currentNow.value } }
    val today = remember { derivedStateOf { currentNow.value.date } }.value

    LaunchedEffect(state) {
        snapshotFlow { state.pagerState.settledPage }
            .collect(state::syncFocusedDate)
    }

    LaunchedEffect(state, userScrollEnabled) {
        snapshotFlow { state.focusedDate }
            .collect {
                state.syncPageToFocusedDate(animate = userScrollEnabled)
            }
    }

    ModeZoomTransition(
        target = state,
        modeOf = { it.mode },
        zoom = zoom,
        onModeChange = { nextMode, gesturePosition, size ->
            val layoutWidth = size.width.toFloat()
            val (pageIndex, pageXFraction) = state.pagePositionAt(
                xFraction = gesturePosition.x / layoutWidth,
            )
            val page = state.mapping.pageAt(
                index = pageIndex,
                fixedSixWeekGrid = config.fixedSixWeekGrid,
            )
            state.focusedDate = page.dateAt(
                position = Offset(
                    x = pageXFraction * layoutWidth,
                    y = gesturePosition.y,
                ),
                layoutWidth = layoutWidth,
                config = config,
                density = density,
                layoutDirection = layoutDirection,
            )
            state.mode = nextMode
        },
    ) { targetState ->
        key(targetState.pagerState) {
            HorizontalPager(
                modifier = modifier,
                state = targetState.pagerState,
                userScrollEnabled = userScrollEnabled,
                verticalAlignment = Alignment.Top,
                key = { pageIndex -> targetState.mapping.pageKey(pageIndex) },
            ) { pageIndex ->
                val page = remember(
                    pageIndex,
                    targetState.mapping,
                    targetState.firstDayOfWeek,
                    config.fixedSixWeekGrid,
                ) {
                    targetState.mapping.pageAt(
                        index = pageIndex,
                        fixedSixWeekGrid = config.fixedSixWeekGrid,
                    )
                }
                val pageDateRange = remember(page) {
                    page.firstDate..page.lastDate
                }
                val pageRanges = ranges(pageDateRange)

                BaseCalendarPageContent(
                    page = page,
                    state = targetState,
                    today = today,
                    config = config,
                    ranges = pageRanges,
                    onDayClick = onDayClick,
                    dayContent = dayContent,
                    dayOfWeekContent = dayOfWeekContent,
                    timeline = timeline,
                    now = nowProvider,
                )
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun BaseCalendarPageContent(
    page: EpicCalendarPage,
    state: BaseCalendarState,
    today: LocalDate,
    config: BaseCalendarConfig,
    ranges: BaseCalendarRanges?,
    onDayClick: ((LocalDate) -> Unit)?,
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    timeline: BaseCalendarTimeline?,
    now: () -> LocalDateTime,
) {
    val timelineSection = timeline?.takeIf { state.mode.supportsTimeline }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            timelineSection?.let { sectionTimeline ->
                Spacer(modifier = Modifier.width(sectionTimeline.config.timeAxisWidth))
            }
            BaseCalendarPageLayout(
                page = page,
                config = config,
                today = today,
                dayContent = dayContent,
                dayOfWeekContent = dayOfWeekContent,
                modifier = Modifier.weight(1f),
                ranges = ranges,
                onDayClick = onDayClick,
            )
        }
        if (timelineSection != null) {
            BaseTimelineSection(
                timeline = timelineSection,
                dates = page.rows.flatten(),
                now = now,
                showDayHeader = false,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
        }
    }
}
