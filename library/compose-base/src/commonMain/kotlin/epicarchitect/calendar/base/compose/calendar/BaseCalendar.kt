package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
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
import androidx.compose.ui.platform.LocalLayoutDirection
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPage
import epicarchitect.calendar.base.rememberLocalDateTime
import epicarchitect.calendar.base.supportsTimeline
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

typealias BaseCalendarRangesProvider = (ClosedRange<LocalDate>) -> List<BaseCalendarRanges>

@Suppress("LongParameterList")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BaseCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
    now: LocalDateTime = rememberLocalDateTime(),
    userScrollEnabled: Boolean = true,
    zoom: BaseCalendarZoom? = null,
    config: BaseCalendarConfig = remember { defaultBaseCalendarConfig() },
    ranges: BaseCalendarRangesProvider = { emptyList() },
    onDayClick: ((LocalDate) -> Unit)? = null,
    timeline: BaseCalendarTimeline? = null,
) {
    val currentNow = rememberUpdatedState(now)
    val nowProvider = remember { { currentNow.value } }
    val today = remember { derivedStateOf { currentNow.value.date } }.value
    val mapping = state.mapping
    val pagerState = state.pagerState
    val contentTarget = remember(mapping, pagerState) {
        mapping to pagerState
    }

    LaunchedEffect(state, pagerState, userScrollEnabled) {
        var appliedFocusedDate = state.focusedDate
        coroutineScope {
            launch {
                snapshotFlow { state.focusedDate }.collectLatest { focusedDate ->
                    val completed = state.syncPageToFocusedDate(
                        targetDate = focusedDate,
                        animate = userScrollEnabled,
                        restoreFocusedDate = appliedFocusedDate,
                    )
                    appliedFocusedDate = if (completed) focusedDate else state.focusedDate
                }
            }
            launch {
                snapshotFlow { pagerState.settledPage }.collect { settledPage ->
                    if (state.focusedDate == appliedFocusedDate) {
                        state.syncFocusedDate(settledPage)
                    }
                }
            }
        }
    }

    ModeZoomTransition(
        target = contentTarget,
        modeOf = { target -> target.first.mode },
        zoom = zoom,
    ) { targetState ->
        val (targetMapping, targetPagerState) = targetState
        key(targetPagerState) {
            HorizontalPager(
                modifier = modifier,
                state = targetPagerState,
                userScrollEnabled = userScrollEnabled,
                verticalAlignment = Alignment.Top,
                key = { pageIndex -> targetMapping.pageKey(pageIndex) },
            ) { pageIndex ->
                val page = remember(
                    pageIndex,
                    targetMapping,
                    config.fixedSixWeekGrid,
                ) {
                    targetMapping.pageAt(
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
                    mode = targetMapping.mode,
                    dateRange = targetMapping.dateRange,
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
    mode: EpicCalendarMode,
    dateRange: ClosedRange<LocalDate>,
    today: LocalDate,
    config: BaseCalendarConfig,
    ranges: List<BaseCalendarRanges>,
    onDayClick: ((LocalDate) -> Unit)?,
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    timeline: BaseCalendarTimeline?,
    now: () -> LocalDateTime,
) {
    val timelineSection = timeline?.takeIf { mode.supportsTimeline }
    val layoutDirection = LocalLayoutDirection.current
    val pageDates = remember(page) { page.rows.flatten() }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            timelineSection?.let { sectionTimeline ->
                Spacer(modifier = Modifier.width(sectionTimeline.config.timeAxisWidth))
            }
            BaseCalendarPageLayout(
                page = page,
                dateRange = dateRange,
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
                dates = pageDates,
                dateRange = dateRange,
                now = now,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .absolutePadding(
                        left = config.contentPadding.calculateLeftPadding(layoutDirection),
                        right = config.contentPadding.calculateRightPadding(layoutDirection),
                    ),
            )
        }
    }
}
