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
    val mapping = state.mapping
    val pagerState = state.pagerState
    val userScrollEnabled = config.userScrollEnabled
    val contentTarget = remember(mapping, pagerState) {
        mapping to pagerState
    }

    LaunchedEffect(state, mapping, pagerState, userScrollEnabled) {
        var appliedFocusedDate = state.focusedDate
        coroutineScope {
            launch {
                snapshotFlow { state.focusedDate }.collectLatest { focusedDate ->
                    val completed = state.syncPageToFocusedDate(
                        targetDate = focusedDate,
                        animate = userScrollEnabled,
                        restoreFocusedDate = appliedFocusedDate,
                        mapping = mapping,
                        pagerState = pagerState,
                    )
                    appliedFocusedDate = if (completed) focusedDate else state.focusedDate
                }
            }
            launch {
                snapshotFlow { pagerState.settledPage }.collect { settledPage ->
                    if (state.focusedDate == appliedFocusedDate) {
                        state.syncFocusedDate(
                            settledPage = settledPage,
                            mapping = mapping,
                            pagerState = pagerState,
                        )
                    }
                }
            }
        }
    }

    ModeZoomTransition(
        target = contentTarget,
        modeOf = { target -> target.first.mode },
        zoom = config.zoom,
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
                val pageScope = BaseCalendarPageScope(
                    page = page,
                    dates = remember(page) { page.rows.flatten() },
                    currentRange = page.currentRange,
                    dateRange = targetMapping.dateRange,
                    mode = targetMapping.mode,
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
