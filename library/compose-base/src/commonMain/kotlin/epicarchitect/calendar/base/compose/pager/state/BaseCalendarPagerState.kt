package epicarchitect.calendar.base.compose.pager.state

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import epicarchitect.calendar.base.EpicCalendarPageMapping
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import kotlinx.datetime.LocalDate
import kotlin.math.floor

@Stable
@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarPagerState internal constructor(
    internal val mapping: EpicCalendarPageMapping,
    val calendarState: BaseCalendarState,
    val pagerState: PagerState,
) {
    constructor(
        dateRange: ClosedRange<LocalDate>,
        calendarState: BaseCalendarState,
        pagerState: PagerState,
    ) : this(
        mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = calendarState.mode,
            firstDayOfWeek = calendarState.firstDayOfWeek,
        ),
        calendarState = calendarState,
        pagerState = pagerState,
    )

    val dateRange: ClosedRange<LocalDate> get() = mapping.dateRange

    init {
        require(calendarState.focusedDate in dateRange) {
            "calendarState.focusedDate must be in dateRange"
        }
    }

    private val currentRangeState = derivedStateOf {
        mapping.pageAt(
            index = pagerState.currentPage,
            fixedSixWeekGrid = false,
        ).currentRange
    }

    val currentRange: ClosedRange<LocalDate> get() = currentRangeState.value

    suspend fun scrollToDate(date: LocalDate) {
        val targetIndex = mapping.indexOf(date) ?: return

        pagerState.animateScrollToPage(targetIndex)
        calendarState.focusedDate = date
    }

    suspend fun scrollPages(amount: Int) {
        val targetIndex = pagerState.currentPage + amount
        if (targetIndex !in 0 until mapping.pageCount) return

        pagerState.animateScrollToPage(targetIndex)
        syncFocusedDate(targetIndex)
    }

    internal fun pagePositionAt(xFraction: Float): Pair<Int, Float> {
        val position = pagerState.currentPage + pagerState.currentPageOffsetFraction + xFraction
        val pageIndex = floor(position).toInt()
            .coerceIn(minimumValue = 0, maximumValue = mapping.pageCount - 1)
        val pageFraction = (position - pageIndex)
            .coerceIn(minimumValue = 0f, maximumValue = 1f)

        return pageIndex to pageFraction
    }

    fun syncFocusedDate(settledPage: Int) {
        if (settledPage in 0 until mapping.pageCount) {
            val focusedPageIndex = mapping.indexOf(calendarState.focusedDate)
            if (focusedPageIndex != null && focusedPageIndex != settledPage) {
                calendarState.focusedDate = mapping.focusedDateForPageMove(
                    focusedDate = calendarState.focusedDate,
                    fromPageIndex = focusedPageIndex,
                    toPageIndex = settledPage,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberBaseCalendarPagerState(
    dateRange: ClosedRange<LocalDate>,
    calendarState: BaseCalendarState = rememberBaseCalendarState(),
): BaseCalendarPagerState {
    val mode = calendarState.mode
    val firstDayOfWeek = calendarState.firstDayOfWeek
    val mapping = remember(dateRange, mode, firstDayOfWeek) {
        EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
        )
    }

    return key(mapping) {
        val initialPage = requireNotNull(mapping.indexOf(calendarState.focusedDate)) {
            "calendarState.focusedDate must be in dateRange"
        }
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            initialPageOffsetFraction = 0f,
            pageCount = { mapping.pageCount },
        )

        remember(mapping, calendarState, pagerState) {
            BaseCalendarPagerState(
                mapping = mapping,
                calendarState = calendarState,
                pagerState = pagerState,
            )
        }
    }
}
