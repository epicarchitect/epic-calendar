package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.pager.PagerState
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPageMapping
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.coroutines.Continuation
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarStateTest {

    @Test
    fun focusedDateIsMutable() {
        val state = calendarState(
            dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31),
            focusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertEquals(LocalDate(2026, 10, 15), state.focusedDate)

        state.focusedDate = LocalDate(2026, 11, 2)

        assertEquals(LocalDate(2026, 11, 2), state.focusedDate)
    }

    @Test
    fun focusedDateRejectsDateOutsideDateRange() {
        val state = calendarState(
            dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31),
            focusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertFailsWith<IllegalArgumentException> {
            state.focusedDate = LocalDate(2025, 12, 31)
        }
        assertFailsWith<IllegalArgumentException> {
            state.focusedDate = LocalDate(2027, 1, 1)
        }
        assertEquals(LocalDate(2026, 10, 15), state.focusedDate)
    }

    @Test
    fun focusedDateIsClampedWhenOutsideDateRange() {
        val dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31)
        val state = BaseCalendarState(
            dateRange = dateRange,
            initialFocusedDate = LocalDate(2027, 1, 1),
            initialFirstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertEquals(LocalDate(2026, 12, 31), state.focusedDate)
    }

    @Test
    fun firstDayOfWeekIsMutable() {
        val state = calendarState(
            dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31),
            focusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertEquals(DayOfWeek.MONDAY, state.firstDayOfWeek)

        state.firstDayOfWeek = DayOfWeek.SUNDAY

        assertEquals(DayOfWeek.SUNDAY, state.firstDayOfWeek)
    }

    @Test
    fun modeStartsFromInitialModeAndIsMutable() {
        val state = calendarState(
            dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31),
            focusedDate = LocalDate(2026, 10, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Weeks(2),
        )

        assertEquals(EpicCalendarMode.Weeks(2), state.mode)

        state.mode = EpicCalendarMode.Month

        assertEquals(EpicCalendarMode.Month, state.mode)
    }

    @Test
    fun stateKeepsModeMappingAndDateRangeConsistent() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31)
        val state = calendarState(
            dateRange = dateRange,
            focusedDate = LocalDate(2024, 2, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )
        val reference = state

        state.mode = EpicCalendarMode.Weeks(2)
        state.firstDayOfWeek = DayOfWeek.SUNDAY

        assertEquals(EpicCalendarMode.Weeks(2), reference.mode)
        assertEquals(EpicCalendarMode.Weeks(2), reference.mapping.mode)
        assertEquals(DayOfWeek.SUNDAY, reference.firstDayOfWeek)
        assertEquals(DayOfWeek.SUNDAY, reference.mapping.firstDayOfWeek)

        val narrowedRange = LocalDate(2024, 2, 1)..LocalDate(2024, 3, 31)
        state.updateDateRange(narrowedRange)

        assertEquals(narrowedRange, reference.dateRange)
        assertEquals(narrowedRange, reference.mapping.dateRange)
        assertEquals(LocalDate(2024, 2, 10), reference.focusedDate)

        val shiftedRange = LocalDate(2024, 3, 10)..LocalDate(2024, 3, 31)
        state.updateDateRange(shiftedRange)

        assertEquals(shiftedRange, reference.dateRange)
        assertEquals(LocalDate(2024, 3, 10), reference.focusedDate)
    }

    @Test
    fun constructorRejectsReversedDateRange() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarPageMapping(
                dateRange = LocalDate(2024, 2, 10)..LocalDate(2024, 2, 1),
                mode = EpicCalendarMode.Month,
                firstDayOfWeek = DayOfWeek.MONDAY,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            BaseCalendarState(
                dateRange = LocalDate(2024, 2, 10)..LocalDate(2024, 2, 1),
                initialFocusedDate = LocalDate(2024, 2, 10),
                initialFirstDayOfWeek = DayOfWeek.MONDAY,
                initialMode = EpicCalendarMode.Month,
            )
        }
    }

    @Test
    fun constructorUsesMonthMappingAndExposesHelpers() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 3, 31)
        val state = calendarState(
            dateRange = dateRange,
            focusedDate = LocalDate(2024, 2, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            pagerStateFactory = { mapping ->
                PagerState(
                    currentPage = 1,
                    pageCount = { mapping.pageCount },
                )
            },
        )

        assertEquals(dateRange, state.dateRange)
        assertEquals(LocalDate(2024, 2, 1), state.currentRange.start)
        assertEquals(LocalDate(2024, 2, 29), state.currentRange.endInclusive)

        val variablePage = state.mapping.pageAt(
            index = 2,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 3, 1), variablePage.currentRange.start)
        assertEquals(LocalDate(2024, 3, 31), variablePage.currentRange.endInclusive)
        assertEquals(5, variablePage.rows.size)

        val fixedPage = state.mapping.pageAt(
            index = 2,
            fixedSixWeekGrid = true,
        )
        assertEquals(LocalDate(2024, 3, 1), fixedPage.currentRange.start)
        assertEquals(LocalDate(2024, 3, 31), fixedPage.currentRange.endInclusive)
        assertEquals(6, fixedPage.rows.size)
    }

    @Test
    fun constructorUsesWeeksMode() {
        val dateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val state = calendarState(
            dateRange = dateRange,
            focusedDate = LocalDate(2024, 2, 7),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Weeks(1),
        )

        assertEquals(LocalDate(2024, 2, 7), state.currentRange.start)
        assertEquals(LocalDate(2024, 2, 11), state.currentRange.endInclusive)

        val secondPage = state.mapping.pageAt(
            index = 1,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 12), secondPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 13), secondPage.currentRange.endInclusive)
    }

    @Test
    fun syncFocusedDateMovesFocusUsingMapping() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31)
        val state = calendarState(
            dateRange = dateRange,
            focusedDate = LocalDate(2024, 2, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        state.syncFocusedDate(settledPage = 2)

        assertEquals(LocalDate(2024, 3, 10), state.focusedDate)
    }

    @Test
    fun syncFocusedDateIgnoresSettledPageFromStaleMapping() {
        val state = calendarState(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            focusedDate = LocalDate(2024, 2, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )
        val staleMapping = state.mapping
        val stalePagerState = state.pagerState

        state.mode = EpicCalendarMode.Days(1)
        state.syncFocusedDate(
            settledPage = 0,
            mapping = staleMapping,
            pagerState = stalePagerState,
        )

        assertEquals(LocalDate(2024, 2, 10), state.focusedDate)
    }

    @Test
    fun syncPageToFocusedDateIgnoresStaleMapping() {
        val state = calendarState(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            focusedDate = LocalDate(2024, 2, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            pagerStateFactory = { mapping ->
                RecordingPagerState(
                    currentPage = 0,
                    pageCount = mapping.pageCount,
                    scrolling = false,
                    failScroll = false,
                )
            },
        )
        val staleMapping = state.mapping
        val stalePagerState = state.pagerState as RecordingPagerState

        state.mode = EpicCalendarMode.Days(1)
        val completed = runSuspend {
            state.syncPageToFocusedDate(
                targetDate = LocalDate(2024, 2, 10),
                animate = true,
                restoreFocusedDate = LocalDate(2024, 2, 10),
                mapping = staleMapping,
                pagerState = stalePagerState,
            )
        }

        assertFalse(completed)
        assertEquals(0, stalePagerState.scrollCalls)
        assertEquals(LocalDate(2024, 2, 10), state.focusedDate)
    }

    @Test
    fun syncPageToFocusedDateDoesNothingWhenPagerIsIdleAtTarget() {
        val state = calendarState(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            focusedDate = LocalDate(2024, 1, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            pagerStateFactory = { mapping ->
                RecordingPagerState(
                    currentPage = 0,
                    pageCount = mapping.pageCount,
                    scrolling = false,
                    failScroll = false,
                )
            },
        )

        val completed = runSuspend {
            state.syncPageToFocusedDate(
                targetDate = LocalDate(2024, 1, 10),
                animate = true,
                restoreFocusedDate = LocalDate(2024, 1, 5),
            )
        }

        assertTrue(completed)
        assertEquals(0, (state.pagerState as RecordingPagerState).scrollCalls)
    }

    @Test
    fun syncPageToFocusedDateCancelsOngoingScrollWhenTargetMatchesCurrentPage() {
        val state = calendarState(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            focusedDate = LocalDate(2024, 1, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            pagerStateFactory = { mapping ->
                RecordingPagerState(
                    currentPage = 0,
                    pageCount = mapping.pageCount,
                    scrolling = true,
                    failScroll = false,
                )
            },
        )

        val completed = runSuspend {
            state.syncPageToFocusedDate(
                targetDate = LocalDate(2024, 1, 10),
                animate = true,
                restoreFocusedDate = LocalDate(2024, 1, 5),
            )
        }

        assertTrue(completed)
        assertEquals(1, (state.pagerState as RecordingPagerState).scrollCalls)
        assertEquals(LocalDate(2024, 1, 10), state.focusedDate)
    }

    @Test
    fun interruptedPageSyncRestoresFocusedDate() {
        val state = calendarState(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            focusedDate = LocalDate(2024, 1, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            pagerStateFactory = { mapping ->
                RecordingPagerState(
                    currentPage = 0,
                    pageCount = mapping.pageCount,
                    scrolling = true,
                    failScroll = true,
                )
            },
        )

        val completed = runSuspend {
            state.syncPageToFocusedDate(
                targetDate = LocalDate(2024, 1, 10),
                animate = true,
                restoreFocusedDate = LocalDate(2024, 1, 5),
            )
        }

        assertFalse(completed)
        assertEquals(1, (state.pagerState as RecordingPagerState).scrollCalls)
        assertEquals(LocalDate(2024, 1, 5), state.focusedDate)
    }

    @Test
    fun interruptedScrollReportsIncomplete() {
        val completed = runSuspend {
            runInterruptibleScroll {
                throw CancellationException("interrupted")
            }
        }

        assertFalse(completed)
    }

    @Test
    fun completedScrollReportsComplete() {
        val completed = runSuspend {
            runInterruptibleScroll {}
        }

        assertTrue(completed)
    }

    @Test
    fun inactiveCoroutineCancellationIsRethrown() {
        val job = Job().apply { cancel() }

        val failure = runSuspendFailure(job) {
            runInterruptibleScroll {
                throw CancellationException("cancelled")
            }
        }

        assertTrue(failure is CancellationException)
    }

    @Test
    fun scrollMethodsReportOutOfRangeTargetsAsIncomplete() {
        val state = calendarState(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            focusedDate = LocalDate(2024, 2, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
        )

        assertFalse(runSuspend { state.scrollToDate(LocalDate(2025, 1, 1)) })
        assertFalse(runSuspend { state.scrollPages(100) })
    }

    private fun runSuspend(block: suspend () -> Boolean): Boolean {
        var completed = false
        var value = false
        var failure: Throwable? = null
        block.startCoroutine(
            object : Continuation<Boolean> {
                override val context: CoroutineContext = EmptyCoroutineContext

                override fun resumeWith(result: Result<Boolean>) {
                    result.fold(
                        onSuccess = {
                            completed = true
                            value = it
                        },
                        onFailure = { failure = it },
                    )
                }
            },
        )
        failure?.let { throw it }
        check(completed) {
            "Suspend block did not complete synchronously"
        }
        return value
    }

    private fun runSuspendFailure(
        coroutineContext: CoroutineContext,
        block: suspend () -> Boolean,
    ): Throwable? {
        var completed = false
        var failure: Throwable? = null
        block.startCoroutine(
            object : Continuation<Boolean> {
                override val context: CoroutineContext = coroutineContext

                override fun resumeWith(result: Result<Boolean>) {
                    result.fold(
                        onSuccess = { completed = true },
                        onFailure = { failure = it },
                    )
                }
            },
        )
        failure?.let { return it }
        check(completed) {
            "Suspend block did not complete synchronously"
        }
        return null
    }

    private fun calendarState(
        dateRange: ClosedRange<LocalDate>,
        focusedDate: LocalDate,
        firstDayOfWeek: DayOfWeek,
        initialMode: EpicCalendarMode,
    ): BaseCalendarState = calendarState(
        dateRange = dateRange,
        focusedDate = focusedDate,
        firstDayOfWeek = firstDayOfWeek,
        initialMode = initialMode,
        pagerStateFactory = { mapping ->
            PagerState(pageCount = { mapping.pageCount })
        },
    )

    private fun calendarState(
        dateRange: ClosedRange<LocalDate>,
        focusedDate: LocalDate,
        firstDayOfWeek: DayOfWeek,
        initialMode: EpicCalendarMode,
        pagerStateFactory: (EpicCalendarPageMapping) -> PagerState,
    ): BaseCalendarState {
        val state = BaseCalendarState(
            dateRange = dateRange,
            initialFocusedDate = focusedDate,
            initialFirstDayOfWeek = firstDayOfWeek,
            initialMode = initialMode,
        )
        state.pagerState = pagerStateFactory(state.mapping)
        return state
    }
}

@OptIn(ExperimentalFoundationApi::class)
private class RecordingPagerState(
    currentPage: Int,
    override val pageCount: Int,
    private val scrolling: Boolean,
    private val failScroll: Boolean,
) : PagerState(currentPage = currentPage) {
    var scrollCalls: Int = 0
        private set

    override val isScrollInProgress: Boolean get() = scrolling

    override suspend fun scroll(
        scrollPriority: MutatePriority,
        block: suspend ScrollScope.() -> Unit,
    ) {
        scrollCalls++
        if (failScroll) {
            throw CancellationException("interrupted")
        }
    }
}
