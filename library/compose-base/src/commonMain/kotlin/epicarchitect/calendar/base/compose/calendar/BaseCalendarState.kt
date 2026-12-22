package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.intl.Locale
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPageMapping
import epicarchitect.calendar.base.firstDayOfWeek
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlin.math.floor

@Stable
@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarState internal constructor(
    val dateRange: ClosedRange<LocalDate>,
    internal val core: BaseCalendarCoreState,
    internal val mapping: EpicCalendarPageMapping,
    val pagerState: PagerState,
) {
    var focusedDate: LocalDate
        get() = core.focusedDate
        set(value) {
            core.focusedDate = value
        }

    var firstDayOfWeek: DayOfWeek
        get() = core.firstDayOfWeek
        set(value) {
            core.firstDayOfWeek = value
        }

    var mode: EpicCalendarMode
        get() = core.mode
        set(value) {
            core.mode = value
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
        focusedDate = date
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

    internal suspend fun syncPageToFocusedDate(animate: Boolean) {
        val targetIndex = mapping.indexOf(focusedDate) ?: return
        if (targetIndex == pagerState.currentPage || targetIndex == pagerState.settledPage) return

        if (animate) {
            pagerState.animateScrollToPage(targetIndex)
        } else {
            pagerState.scrollToPage(targetIndex)
        }
    }

    internal fun syncFocusedDate(settledPage: Int) {
        if (settledPage in 0 until mapping.pageCount) {
            val focusedPageIndex = mapping.indexOf(focusedDate)
            if (focusedPageIndex != null && focusedPageIndex != settledPage) {
                focusedDate = mapping.focusedDateForPageMove(
                    focusedDate = focusedDate,
                    fromPageIndex = focusedPageIndex,
                    toPageIndex = settledPage,
                )
            }
        }
    }
}

@Stable
internal class BaseCalendarCoreState(
    initialFocusedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    mode: EpicCalendarMode,
) {
    var focusedDate by mutableStateOf(initialFocusedDate)

    var firstDayOfWeek by mutableStateOf(firstDayOfWeek)

    var mode by mutableStateOf(mode)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun rememberBaseCalendarState(
    dateRange: ClosedRange<LocalDate>,
    timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    initialFocusedDate: LocalDate = remember(timeZone) { todayBySystem(timeZone) },
    locale: Locale = LocalLocale.current,
    firstDayOfWeek: DayOfWeek = remember(locale) { firstDayOfWeek(locale) },
    initialMode: EpicCalendarMode = EpicCalendarMode.Month,
): BaseCalendarState {
    val core = remember {
        BaseCalendarCoreState(
            initialFocusedDate = initialFocusedDate,
            firstDayOfWeek = firstDayOfWeek,
            mode = initialMode,
        )
    }
    val focusedDate = core.focusedDate
    val currentFirstDayOfWeek = core.firstDayOfWeek
    val currentMode = core.mode
    val mapping = remember(dateRange, currentMode, currentFirstDayOfWeek) {
        EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = currentMode,
            firstDayOfWeek = currentFirstDayOfWeek,
        )
    }

    return key(mapping) {
        val initialPage = requireNotNull(mapping.indexOf(focusedDate)) {
            "focusedDate must be in dateRange"
        }
        val pagerState = rememberPagerState(
            initialPage = initialPage,
            initialPageOffsetFraction = 0f,
            pageCount = { mapping.pageCount },
        )

        remember(dateRange, mapping, core, pagerState) {
            BaseCalendarState(
                dateRange = dateRange,
                core = core,
                mapping = mapping,
                pagerState = pagerState,
            )
        }
    }
}
