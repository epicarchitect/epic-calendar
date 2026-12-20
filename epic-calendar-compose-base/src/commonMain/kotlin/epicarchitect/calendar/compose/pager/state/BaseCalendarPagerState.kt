package epicarchitect.calendar.compose.pager.state

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.EpicMonth
import epicarchitect.calendar.addMonths
import epicarchitect.calendar.addYears
import epicarchitect.calendar.getByIndex
import epicarchitect.calendar.indexOf
import epicarchitect.calendar.size
import kotlinx.datetime.Month

fun defaultBaseCalendarPagerMonthRange() =
    EpicMonth(1900, Month.JANUARY)..EpicMonth(2100, Month.DECEMBER)

@Stable
@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarPagerState(
    monthRange: ClosedRange<EpicMonth>,
    val pagerState: PagerState
) {
    var monthRange by mutableStateOf(monthRange)
    val currentMonth get() = monthRange.getByIndex(pagerState.currentPage)

    suspend fun scrollToMonth(month: EpicMonth) {
        monthRange.indexOf(month)?.let {
            pagerState.animateScrollToPage(it)
        }
    }

    suspend fun scrollYears(amount: Int) =
        scrollToMonth(currentMonth.addYears(amount))

    suspend fun scrollMonths(amount: Int) =
        scrollToMonth(currentMonth.addMonths(amount))
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberBaseCalendarPagerState(
    monthRange: ClosedRange<EpicMonth> = remember { defaultBaseCalendarPagerMonthRange() },
    initialMonth: EpicMonth = remember { EpicMonth.now() }
): BaseCalendarPagerState {
    val pageCount = remember(monthRange) { { monthRange.size() } }

    val pagerState = rememberPagerState(
        initialPage = monthRange.indexOf(initialMonth) ?: 0,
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
