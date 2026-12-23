package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ExperimentalFoundationApi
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
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        val state = BaseCalendarState(
            dateRange = dateRange,
            core = BaseCalendarCoreState(
                initialFocusedDate = LocalDate(2027, 1, 1),
                firstDayOfWeek = DayOfWeek.MONDAY,
                mode = EpicCalendarMode.Month,
            ),
            mapping = mapping,
            pagerState = PagerState(pageCount = { mapping.pageCount }),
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
    fun constructorRejectsReversedDateRange() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarPageMapping(
                dateRange = LocalDate(2024, 2, 10)..LocalDate(2024, 2, 1),
                mode = EpicCalendarMode.Month,
                firstDayOfWeek = DayOfWeek.MONDAY,
            )
        }
    }

    @Test
    fun constructorUsesMonthMappingAndExposesHelpers() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 3, 31)
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        val state = calendarState(
            dateRange = dateRange,
            focusedDate = LocalDate(2024, 2, 15),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            mapping = mapping,
            pagerState = PagerState(
                currentPage = 1,
                pageCount = { mapping.pageCount },
            ),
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
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        val state = calendarState(
            dateRange = dateRange,
            focusedDate = LocalDate(2024, 2, 10),
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = EpicCalendarMode.Month,
            mapping = mapping,
            pagerState = PagerState(pageCount = { mapping.pageCount }),
        )

        state.syncFocusedDate(settledPage = 2)

        assertEquals(LocalDate(2024, 3, 10), state.focusedDate)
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
    ): BaseCalendarState {
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = initialMode,
            firstDayOfWeek = firstDayOfWeek,
        )
        return calendarState(
            dateRange = dateRange,
            focusedDate = focusedDate,
            firstDayOfWeek = firstDayOfWeek,
            initialMode = initialMode,
            mapping = mapping,
            pagerState = PagerState(pageCount = { mapping.pageCount }),
        )
    }

    private fun calendarState(
        dateRange: ClosedRange<LocalDate>,
        focusedDate: LocalDate,
        firstDayOfWeek: DayOfWeek,
        initialMode: EpicCalendarMode,
        mapping: EpicCalendarPageMapping,
        pagerState: PagerState,
    ): BaseCalendarState = BaseCalendarState(
        dateRange = dateRange,
        core = BaseCalendarCoreState(
            initialFocusedDate = focusedDate,
            firstDayOfWeek = firstDayOfWeek,
            mode = initialMode,
        ),
        mapping = mapping,
        pagerState = pagerState,
    )
}
