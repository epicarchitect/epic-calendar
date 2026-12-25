package io.github.epicarchitect.calendar.compose.base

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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

@Stable
class BaseCalendarState internal constructor(
    dateRange: ClosedRange<LocalDate>,
    initialFocusedDate: LocalDate,
    initialFirstDayOfWeek: DayOfWeek,
    initialMode: CalendarMode,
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

    var mode: CalendarMode by mutableStateOf(initialMode)

    internal lateinit var pagerState: PagerState

    private val currentRangeState = derivedStateOf {
        calculateCalendarPageRange(
            dateRange = dateRange,
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
            index = pagerState.currentPage,
        )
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
        val targetIndex = pageIndexOf(
            mode = mode,
            date = date,
            dateRange = dateRange,
            firstDayOfWeek = firstDayOfWeek,
        ) ?: return false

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
        val pageCount = pageCount(
            mode = mode,
            dateRange = dateRange,
            firstDayOfWeek = firstDayOfWeek,
        )
        if (targetIndex !in 0 until pageCount) {
            return false
        }

        val completed = runInterruptibleScroll {
            pagerState.animateScrollToPage(targetIndex)
        }
        if (completed) {
            syncFocusedDate(settledPage = targetIndex)
        }
        return completed
    }

    internal suspend fun syncPageToFocusedDate(
        targetDate: LocalDate,
        animate: Boolean,
        restoreFocusedDate: LocalDate,
        binding: CalendarPageBinding = currentBinding(),
    ): Boolean {
        if (!isCurrentBinding(binding)) return false
        val targetIndex = requireNotNull(
            pageIndexOf(
                mode = binding.mode,
                date = targetDate,
                dateRange = binding.dateRange,
                firstDayOfWeek = binding.firstDayOfWeek,
            ),
        ) {
            "focusedDate must be in dateRange"
        }
        val pager = binding.pagerState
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
        binding: CalendarPageBinding = currentBinding(),
    ) {
        if (!isCurrentBinding(binding)) return
        val dateRange = binding.dateRange
        val mode = binding.mode
        val firstDayOfWeek = binding.firstDayOfWeek
        val pageCount = pageCount(
            mode = mode,
            dateRange = dateRange,
            firstDayOfWeek = firstDayOfWeek,
        )
        if (settledPage in 0 until pageCount) {
            val focusedPageIndex = requireNotNull(
                pageIndexOf(
                    mode = mode,
                    date = focusedDate,
                    dateRange = dateRange,
                    firstDayOfWeek = firstDayOfWeek,
                ),
            ) {
                "focusedDate must be in dateRange"
            }
            if (focusedPageIndex != settledPage) {
                focusedDate = focusedDateForPageMove(
                    focusedDate = focusedDate,
                    fromPageIndex = focusedPageIndex,
                    toPageIndex = settledPage,
                    dateRange = dateRange,
                    mode = mode,
                    firstDayOfWeek = firstDayOfWeek,
                )
            }
        }
    }

    private fun focusedDateForPageMove(
        focusedDate: LocalDate,
        fromPageIndex: Int,
        toPageIndex: Int,
        dateRange: ClosedRange<LocalDate>,
        mode: CalendarMode,
        firstDayOfWeek: DayOfWeek,
    ): LocalDate {
        val fromPageStart = pageStart(
            mode = mode,
            index = fromPageIndex,
            dateRange = dateRange,
            firstDayOfWeek = firstDayOfWeek,
        )
        val toPageStart = pageStart(
            mode = mode,
            index = toPageIndex,
            dateRange = dateRange,
            firstDayOfWeek = firstDayOfWeek,
        )
        val targetDate = toPageStart.plus(
            value = fromPageStart.daysUntil(focusedDate),
            unit = DateTimeUnit.DAY,
        )
        return targetDate.coerceIn(
            calculateCalendarPageRange(
                dateRange = dateRange,
                mode = mode,
                firstDayOfWeek = firstDayOfWeek,
                index = toPageIndex,
            ),
        )
    }

    private fun currentBinding(): CalendarPageBinding = CalendarPageBinding(
        pagerState = pagerState,
        dateRange = dateRange,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )

    private fun isCurrentBinding(binding: CalendarPageBinding): Boolean = binding.pagerState === pagerState &&
        binding.dateRange == dateRange &&
        binding.mode == mode &&
        binding.firstDayOfWeek == firstDayOfWeek
}

internal data class CalendarPageBinding(
    val pagerState: PagerState,
    val dateRange: ClosedRange<LocalDate>,
    val mode: CalendarMode,
    val firstDayOfWeek: DayOfWeek,
)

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

@Composable
fun rememberBaseCalendarState(
    dateRange: ClosedRange<LocalDate>,
    timeZone: TimeZone = TimeZoneContext.System.currentTimeZone(),
    initialFocusedDate: LocalDate = remember(timeZone) { todayBySystem(timeZone) },
    locale: Locale = LocalLocale.current,
    firstDayOfWeek: DayOfWeek = remember(locale) { firstDayOfWeek(locale) },
    initialMode: CalendarMode = CalendarMode.Month,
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

    val currentDateRange = state.dateRange
    val currentMode = state.mode
    val currentFirstDayOfWeek = state.firstDayOfWeek
    val initialPage = requireNotNull(
        pageIndexOf(
            mode = currentMode,
            date = state.focusedDate,
            dateRange = currentDateRange,
            firstDayOfWeek = currentFirstDayOfWeek,
        ),
    ) {
        "focusedDate must be in dateRange"
    }
    key(currentDateRange, currentMode, currentFirstDayOfWeek) {
        state.pagerState = rememberPagerState(
            initialPage = initialPage,
            initialPageOffsetFraction = 0f,
            pageCount = {
                pageCount(
                    mode = currentMode,
                    dateRange = currentDateRange,
                    firstDayOfWeek = currentFirstDayOfWeek,
                )
            },
        )
    }
    return state
}

internal fun baseCalendarStateSaver(
    dateRange: ClosedRange<LocalDate>,
    initialFocusedDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    initialMode: CalendarMode,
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
        val restoredMode = calendarModeByKey(saved.getOrNull(2)) ?: initialMode

        BaseCalendarState(
            dateRange = dateRange,
            initialFocusedDate = restoredFocusedDate,
            initialFirstDayOfWeek = restoredFirstDayOfWeek,
            initialMode = restoredMode,
        )
    },
)

private fun CalendarMode.saveableKey(): String = when (this) {
    CalendarMode.Month -> MonthModeKey
    is CalendarMode.Weeks -> "$WeeksModeKey:$count"
    is CalendarMode.Days -> "$DaysModeKey:$count"
}

private fun calendarModeByKey(key: String?): CalendarMode? {
    if (key == null) return null

    return when {
        key == MonthModeKey -> CalendarMode.Month

        key.startsWith("$WeeksModeKey:") -> key.removePrefix("$WeeksModeKey:")
            .toIntOrNull()
            ?.takeIf { it in 1..(CalendarConstants.MaxPageCellAmount / CalendarConstants.DayOfWeekAmount) }
            ?.let(CalendarMode::Weeks)

        key.startsWith("$DaysModeKey:") -> key.removePrefix("$DaysModeKey:")
            .toIntOrNull()
            ?.takeIf { it in 1..CalendarConstants.DayOfWeekAmount }
            ?.let(CalendarMode::Days)

        else -> null
    }
}

private const val MonthModeKey = "month"
private const val WeeksModeKey = "weeks"
private const val DaysModeKey = "days"
