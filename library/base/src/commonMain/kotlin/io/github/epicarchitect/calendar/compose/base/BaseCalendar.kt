package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
@Composable
fun BaseCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    state: BaseCalendarState,
    config: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    backgroundContent: BaseCalendarBackgroundContent? = null,
    pageContent: @Composable (BaseCalendarPageScope) -> Unit = { page ->
        BaseCalendarPageContent(
            page = page,
        )
    },
) {
    val dateRange = state.dateRange
    val mode = state.mode
    val firstDayOfWeek = state.firstDayOfWeek
    val pagerState = state.pagerState
    val userScrollEnabled = config.userScrollEnabled
    val binding = remember(dateRange, mode, firstDayOfWeek, pagerState) {
        CalendarPageBinding(
            pagerState = pagerState,
            dateRange = dateRange,
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
        )
    }

    LaunchedEffect(state, binding, userScrollEnabled) {
        var appliedFocusedDate = state.focusedDate
        coroutineScope {
            launch {
                snapshotFlow { state.focusedDate }.collectLatest { focusedDate ->
                    val completed = state.syncPageToFocusedDate(
                        targetDate = focusedDate,
                        animate = userScrollEnabled,
                        restoreFocusedDate = appliedFocusedDate,
                        binding = binding,
                    )
                    appliedFocusedDate = if (completed) focusedDate else state.focusedDate
                }
            }
            launch {
                snapshotFlow { binding.pagerState.settledPage }.collect { settledPage ->
                    if (state.focusedDate == appliedFocusedDate) {
                        state.syncFocusedDate(
                            settledPage = settledPage,
                            binding = binding,
                        )
                    }
                }
            }
        }
    }

    ModeZoomTransition(
        target = binding,
        modeOf = { target -> target.mode },
        zoom = config.zoom,
    ) { targetBinding ->
        key(targetBinding.pagerState) {
            HorizontalPager(
                modifier = modifier,
                state = targetBinding.pagerState,
                userScrollEnabled = userScrollEnabled,
                verticalAlignment = Alignment.Top,
            ) { pageIndex ->
                val page = remember(
                    pageIndex,
                    targetBinding,
                    config.fixedSixWeekGrid,
                ) {
                    calculateCalendarPage(
                        dateRange = targetBinding.dateRange,
                        mode = targetBinding.mode,
                        firstDayOfWeek = targetBinding.firstDayOfWeek,
                        index = pageIndex,
                        fixedSixWeekGrid = config.fixedSixWeekGrid,
                    )
                }
                val pageScope = BaseCalendarPageScope(
                    page = page,
                    dates = remember(page) { page.rows.flatten() },
                    currentRange = page.currentRange,
                    dateRange = targetBinding.dateRange,
                    mode = targetBinding.mode,
                    config = config,
                    dayContent = dayContent,
                    dayOfWeekContent = dayOfWeekContent,
                    backgroundContent = backgroundContent,
                )
                Box(modifier = Modifier.fillMaxSize()) {
                    pageContent(pageScope)
                }
            }
        }
    }
}
