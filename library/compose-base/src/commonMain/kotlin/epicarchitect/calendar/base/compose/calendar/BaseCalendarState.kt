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
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.intl.Locale
import epicarchitect.calendar.base.EpicCalendarConstants
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPageMapping
import epicarchitect.calendar.base.firstDayOfWeek
import epicarchitect.calendar.base.toLocalDateOrNull
import epicarchitect.calendar.base.toSaveableDate
import epicarchitect.calendar.base.todayBySystem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext

@Stable
@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarState internal constructor(
    dateRange: ClosedRange<LocalDate>,
    initialFocusedDate: LocalDate,
    initialFirstDayOfWeek: DayOfWeek,
    initialMode: EpicCalendarMode,
) {
    init {
        require(dateRange.start <= dateRange.endInclusive) {
            "dateRange start must be <= endInclusive"
        }
    }

    var dateRange: ClosedRange<LocalDate> by mutableStateOf(dateRange)
        private set

    private var _focusedDate by mutableStateOf(initialFocusedDate.coerceIn(dateRange))

    var focusedDate: LocalDate
        get() = _focusedDate
        set(value) {
            require(value in dateRange) {
                "focusedDate must be in dateRange"
            }
            _focusedDate = value
        }

    var firstDayOfWeek: DayOfWeek by mutableStateOf(initialFirstDayOfWeek)

    var mode: EpicCalendarMode by mutableStateOf(initialMode)

    private var cachedMapping: EpicCalendarPageMapping? = null

    internal val mapping: EpicCalendarPageMapping
        get() {
            val currentDateRange = dateRange
            val currentMode = mode
            val currentFirstDayOfWeek = firstDayOfWeek
            val cached = cachedMapping
            if (cached != null) {
                val sameConfiguration =
                    cached.dateRange == currentDateRange &&
                        cached.mode == currentMode &&
                        cached.firstDayOfWeek == currentFirstDayOfWeek
                if (sameConfiguration) return cached
            }
            return EpicCalendarPageMapping(
                dateRange = currentDateRange,
                mode = currentMode,
                firstDayOfWeek = currentFirstDayOfWeek,
            ).also { cachedMapping = it }
        }

    internal lateinit var pagerState: PagerState

    private val currentRangeState = derivedStateOf {
        mapping.currentRangeAt(index = pagerState.currentPage)
    }

    val currentRange: ClosedRange<LocalDate> get() = currentRangeState.value

    internal fun updateDateRange(dateRange: ClosedRange<LocalDate>) {
        require(dateRange.start <= dateRange.endInclusive) {
            "dateRange start must be <= endInclusive"
        }
        if (this.dateRange == dateRange) return

        this.dateRange = dateRange
        _focusedDate = _focusedDate.coerceIn(dateRange)
    }

    suspend fun scrollToDate(date: LocalDate): Boolean {
        val targetIndex = mapping.indexOf(date) ?: return false

        val completed = runInterruptibleScroll {
            pagerState.animateScrollToPage(targetIndex)
        }
        if (completed) {
            focusedDate = date
        }
        return completed
    }

    suspend fun scrollPages(amount: Int): Boolean {
        val targetIndex = pagerState.currentPage + amount
        if (targetIndex !in 0 until mapping.pageCount) return false

        val completed = runInterruptibleScroll {
            pagerState.animateScrollToPage(targetIndex)
        }
        if (completed) {
            syncFocusedDate(targetIndex)
        }
        return completed
    }

    internal suspend fun syncPageToFocusedDate(
        targetDate: LocalDate,
        animate: Boolean,
        restoreFocusedDate: LocalDate,
        mapping: EpicCalendarPageMapping = this.mapping,
        pagerState: PagerState = this.pagerState,
    ): Boolean {
        if (!isCurrentPageBinding(mapping = mapping, pagerState = pagerState)) return false
        val targetIndex = requireNotNull(mapping.indexOf(targetDate)) {
            "focusedDate must be in dateRange"
        }
        val pager = pagerState
        val atTarget = pager.currentPage == targetIndex && pager.currentPageOffsetFraction == 0f
        var completed = true
        if (!atTarget || pager.isScrollInProgress) {
            completed = runInterruptibleScroll {
                if (animate && !atTarget) {
                    pager.animateScrollToPage(targetIndex)
                } else {
                    pager.scrollToPage(targetIndex)
                }
            }
            if (!completed && focusedDate == targetDate) {
                focusedDate = restoreFocusedDate
            }
        }
        return completed
    }

    internal fun syncFocusedDate(
        settledPage: Int,
        mapping: EpicCalendarPageMapping = this.mapping,
        pagerState: PagerState = this.pagerState,
    ) {
        if (!isCurrentPageBinding(mapping = mapping, pagerState = pagerState)) return
        if (settledPage in 0 until mapping.pageCount) {
            val focusedPageIndex = requireNotNull(mapping.indexOf(focusedDate)) {
                "focusedDate must be in dateRange"
            }
            if (focusedPageIndex != settledPage) {
                focusedDate = mapping.focusedDateForPageMove(
                    focusedDate = focusedDate,
                    fromPageIndex = focusedPageIndex,
                    toPageIndex = settledPage,
                )
            }
        }
    }

    private fun isCurrentPageBinding(
        mapping: EpicCalendarPageMapping,
        pagerState: PagerState,
    ): Boolean = mapping === this.mapping && pagerState === this.pagerState
}

internal suspend fun runInterruptibleScroll(scroll: suspend () -> Unit): Boolean {
    try {
        scroll()
    } catch (cancellation: CancellationException) {
        if (!currentCoroutineContext().isActive) {
            throw cancellation
        }
        return false
    }
    return true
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
    val state = rememberSaveable(
        saver = baseCalendarStateSaver(
            dateRange = dateRange,
            initialFocusedDate = initialFocusedDate,
            firstDayOfWeek = firstDayOfWeek,
            initialMode = initialMode,
        ),
    ) {
        require(initialFocusedDate in dateRange) {
            "initialFocusedDate must be in dateRange"
        }
        BaseCalendarState(
            dateRange = dateRange,
            initialFocusedDate = initialFocusedDate,
            initialFirstDayOfWeek = firstDayOfWeek,
            initialMode = initialMode,
        )
    }
    state.updateDateRange(dateRange)

    val mapping = state.mapping
    val initialPage = requireNotNull(mapping.indexOf(state.focusedDate)) {
        "focusedDate must be in dateRange"
    }
    key(mapping) {
        state.pagerState = rememberPagerState(
            initialPage = initialPage,
            initialPageOffsetFraction = 0f,
            pageCount = { mapping.pageCount },
        )
    }
    return state
}

internal fun baseCalendarStateSaver(
    dateRange: ClosedRange<LocalDate>,
    initialFocusedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    initialMode: EpicCalendarMode,
): Saver<BaseCalendarState, Any> = listSaver(
    save = { state ->
        listOf(
            state.focusedDate.toSaveableDate(),
            state.firstDayOfWeek.name,
            state.mode.saveableKey(),
        )
    },
    restore = { saved ->
        val restoredFocusedDate = saved.getOrNull(0)
            ?.toLocalDateOrNull()
            ?.takeIf { it in dateRange }
            ?: initialFocusedDate.coerceIn(dateRange)
        val restoredFirstDayOfWeek = saved.getOrNull(1)
            ?.let { savedName -> DayOfWeek.entries.firstOrNull { it.name == savedName } }
            ?: firstDayOfWeek
        val restoredMode = epicCalendarModeByKey(saved.getOrNull(2)) ?: initialMode

        BaseCalendarState(
            dateRange = dateRange,
            initialFocusedDate = restoredFocusedDate,
            initialFirstDayOfWeek = restoredFirstDayOfWeek,
            initialMode = restoredMode,
        )
    },
)

private fun EpicCalendarMode.saveableKey(): String = when (this) {
    EpicCalendarMode.Month -> MonthModeKey
    is EpicCalendarMode.Weeks -> "$WeeksModeKey:$count"
    is EpicCalendarMode.Days -> "$DaysModeKey:$count"
}

private fun epicCalendarModeByKey(key: String?): EpicCalendarMode? {
    if (key == null) return null

    return when {
        key == MonthModeKey -> EpicCalendarMode.Month

        key.startsWith("$WeeksModeKey:") -> key.removePrefix("$WeeksModeKey:")
            .toIntOrNull()
            ?.takeIf { it in 1..(EpicCalendarConstants.MaxPageCellAmount / EpicCalendarConstants.DayOfWeekAmount) }
            ?.let(EpicCalendarMode::Weeks)

        key.startsWith("$DaysModeKey:") -> key.removePrefix("$DaysModeKey:")
            .toIntOrNull()
            ?.takeIf { it in 1..EpicCalendarConstants.DayOfWeekAmount }
            ?.let(EpicCalendarMode::Days)

        else -> null
    }
}

private const val MonthModeKey = "month"
private const val WeeksModeKey = "weeks"
private const val DaysModeKey = "days"
