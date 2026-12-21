package epicarchitect.calendar.base.compose.pager.state

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.rememberBaseMonthCalendarConfig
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
    val pagerState: PagerState,
    monthConfig: BaseMonthCalendarConfig,
) {
    var monthConfig by mutableStateOf(monthConfig)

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

    suspend fun scrollYears(amount: Int) = scrollToMonth(
        currentMonth.plus(value = amount, unit = DateTimeUnit.YEAR),
    )

    suspend fun scrollMonths(amount: Int) = scrollToMonth(
        currentMonth.plus(value = amount, unit = DateTimeUnit.MONTH),
    )
}

internal fun ClosedRange<YearMonth>.monthCount(): Int = start.monthsUntil(endInclusive) + 1

internal fun ClosedRange<YearMonth>.monthAt(index: Int): YearMonth =
    start.plus(value = index, unit = DateTimeUnit.MONTH)

internal fun ClosedRange<YearMonth>.indexOfMonth(month: YearMonth): Int? =
    start.monthsUntil(month).takeIf { it in 0 until monthCount() }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberBaseCalendarPagerState(
    monthRange: ClosedRange<YearMonth>,
    initialMonth: YearMonth = remember { todayBySystem().yearMonth },
    monthConfig: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
): BaseCalendarPagerState {
    require(monthRange.start <= monthRange.endInclusive) {
        "monthRange start must be <= endInclusive"
    }

    val pageCount = remember(monthRange) { { monthRange.monthCount() } }

    val pagerState = rememberPagerState(
        initialPage = monthRange.indexOfMonth(initialMonth) ?: 0,
        initialPageOffsetFraction = 0f,
        pageCount = pageCount,
    )

    val state = remember(
        monthRange,
        pagerState,
    ) {
        BaseCalendarPagerState(
            monthRange = monthRange,
            pagerState = pagerState,
            monthConfig = monthConfig,
        )
    }

    SideEffect(monthConfig) {
        state.monthConfig = monthConfig
    }

    return state
}
