package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.intl.Locale
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPageMapping
import epicarchitect.calendar.base.firstDayOfWeek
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
    val dateRange: ClosedRange<LocalDate>,
    internal val core: BaseCalendarCoreState,
    internal val mapping: EpicCalendarPageMapping,
    val pagerState: PagerState,
) {
    var focusedDate: LocalDate
        get() = core.focusedDate.coerceIn(dateRange)
        set(value) {
            require(value in dateRange) {
                "focusedDate must be in dateRange"
            }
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
        animate: Boolean,
        restoreFocusedDate: LocalDate,
    ) {
        val targetIndex = requireNotNull(mapping.indexOf(focusedDate)) {
            "focusedDate must be in dateRange"
        }
        if (targetIndex == pagerState.currentPage || targetIndex == pagerState.settledPage) return

        if (animate) {
            val completed = runInterruptibleScroll {
                pagerState.animateScrollToPage(targetIndex)
            }
            if (!completed) {
                focusedDate = restoreFocusedDate
            }
        } else {
            pagerState.scrollToPage(targetIndex)
        }
    }

    internal fun syncFocusedDate(settledPage: Int) {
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
    val core = rememberSaveable(saver = BaseCalendarCoreStateSaver) {
        require(initialFocusedDate in dateRange) {
            "initialFocusedDate must be in dateRange"
        }
        BaseCalendarCoreState(
            initialFocusedDate = initialFocusedDate,
            firstDayOfWeek = firstDayOfWeek,
            mode = initialMode,
        )
    }
    val focusedDate = core.focusedDate.coerceIn(dateRange)
    val currentFirstDayOfWeek = core.firstDayOfWeek
    val currentMode = core.mode
    SideEffect {
        if (core.focusedDate != focusedDate) {
            core.focusedDate = focusedDate
        }
    }
    val mapping = remember(dateRange, currentMode, currentFirstDayOfWeek) {
        EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = currentMode,
            firstDayOfWeek = currentFirstDayOfWeek,
        )
    }
    val mappingKey = remember(mapping) {
        listOf(
            mapping.dateRange.start.toEpochDays(),
            mapping.dateRange.endInclusive.toEpochDays(),
            mapping.mode.saveableKey(),
            mapping.firstDayOfWeek.name,
        )
    }

    return key(mappingKey) {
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

internal val BaseCalendarCoreStateSaver = listSaver<BaseCalendarCoreState, String>(
    save = { core ->
        listOf(
            core.focusedDate.toSaveableDate(),
            core.firstDayOfWeek.name,
            core.mode.saveableKey(),
        )
    },
    restore = { saved ->
        BaseCalendarCoreState(
            initialFocusedDate = LocalDate.parse(saved[0]),
            firstDayOfWeek = DayOfWeek.valueOf(saved[1]),
            mode = epicCalendarModeByKey(saved[2]),
        )
    },
)

private fun EpicCalendarMode.saveableKey(): String = when (this) {
    EpicCalendarMode.Month -> MonthModeKey
    is EpicCalendarMode.Weeks -> "$WeeksModeKey:$count"
    is EpicCalendarMode.Days -> "$DaysModeKey:$count"
}

private fun epicCalendarModeByKey(key: String): EpicCalendarMode = when {
    key == MonthModeKey -> EpicCalendarMode.Month

    key.startsWith("$WeeksModeKey:") -> key.removePrefix("$WeeksModeKey:")
        .toIntOrNull()
        ?.let(EpicCalendarMode::Weeks)
        ?: error("Invalid weeks mode key: $key")

    key.startsWith("$DaysModeKey:") -> key.removePrefix("$DaysModeKey:")
        .toIntOrNull()
        ?.let(EpicCalendarMode::Days)
        ?: error("Invalid days mode key: $key")

    else -> error("Unknown calendar mode key: $key")
}

private const val MonthModeKey = "month"
private const val WeeksModeKey = "weeks"
private const val DaysModeKey = "days"
