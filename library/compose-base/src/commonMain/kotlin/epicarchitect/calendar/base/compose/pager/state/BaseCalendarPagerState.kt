package epicarchitect.calendar.base.compose.pager.state

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.YearMonth
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

@Stable
@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarPagerState(
    val monthRange: ClosedRange<YearMonth>,
    val pagerState: PagerState
) {
    init {
        require(monthRange.start <= monthRange.endInclusive) {
            "monthRange start must be <= endInclusive"
        }
    }

    val currentMonth get() = monthRange.monthAt(pagerState.currentPage)

    suspend fun scrollToMonth(month: YearMonth) {
        monthRange.indexOfMonth(month)?.let {
            pagerState.animateScrollToPage(it)
        }
    }

    suspend fun scrollYears(amount: Int) =
        scrollToMonth(currentMonth.plus(amount, DateTimeUnit.YEAR))

    suspend fun scrollMonths(amount: Int) =
        scrollToMonth(currentMonth.plus(amount, DateTimeUnit.MONTH))
}

internal fun ClosedRange<YearMonth>.monthCount(): Int =
    start.monthsUntil(endInclusive) + 1

internal fun ClosedRange<YearMonth>.monthAt(index: Int): YearMonth =
    start.plus(index, DateTimeUnit.MONTH)

internal fun ClosedRange<YearMonth>.indexOfMonth(month: YearMonth): Int? =
    start.monthsUntil(month).takeIf { it in 0 until monthCount() }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberBaseCalendarPagerState(
    monthRange: ClosedRange<YearMonth>,
    initialMonth: YearMonth = remember { todayBySystem().yearMonth }
): BaseCalendarPagerState {
    require(monthRange.start <= monthRange.endInclusive) {
        "monthRange start must be <= endInclusive"
    }

    val pageCount = remember(monthRange) { { monthRange.monthCount() } }

    val pagerState = rememberPagerState(
        initialPage = monthRange.indexOfMonth(initialMonth) ?: 0,
        initialPageOffsetFraction = 0f,
        pageCount = pageCount
    )

    return remember(
        monthRange,
        pagerState
    ) {
        BaseCalendarPagerState(
            monthRange = monthRange,
            pagerState = pagerState
        )
    }
}
