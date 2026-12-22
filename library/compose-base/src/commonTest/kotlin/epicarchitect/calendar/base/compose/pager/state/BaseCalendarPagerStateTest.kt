package epicarchitect.calendar.base.compose.pager.state

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPageMapping
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalFoundationApi::class)
class BaseCalendarPagerStateTest {

    @Test
    fun publicConstructorRejectsReversedDateRange() {
        assertFailsWith<IllegalArgumentException> {
            BaseCalendarPagerState(
                dateRange = LocalDate(2024, 2, 10)..LocalDate(2024, 2, 1),
                calendarState = calendarState(
                    focusedDate = LocalDate(2024, 2, 15),
                    initialMode = EpicCalendarMode.Month,
                ),
                pagerState = PagerState(pageCount = { 1 }),
            )
        }
    }

    @Test
    fun publicConstructorUsesMonthMappingAndExposesHelpers() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 3, 31)
        val state = BaseCalendarPagerState(
            dateRange = dateRange,
            calendarState = calendarState(
                focusedDate = LocalDate(2024, 2, 15),
                initialMode = EpicCalendarMode.Month,
            ),
            pagerState = PagerState(
                currentPage = 1,
                pageCount = { 3 },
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
    fun publicConstructorUsesCalendarStateMode() {
        val dateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val state = BaseCalendarPagerState(
            dateRange = dateRange,
            calendarState = calendarState(
                focusedDate = LocalDate(2024, 2, 7),
                initialMode = EpicCalendarMode.Weeks(1),
            ),
            pagerState = PagerState(pageCount = { 2 }),
        )

        assertEquals(LocalDate(2024, 2, 5), state.currentRange.start)
        assertEquals(LocalDate(2024, 2, 11), state.currentRange.endInclusive)

        val secondPage = state.mapping.pageAt(
            index = 1,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 12), secondPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 18), secondPage.currentRange.endInclusive)
    }

    @Test
    fun internalConstructorUsesProvidedMapping() {
        val dateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val calendarState = calendarState(
            focusedDate = LocalDate(2024, 2, 7),
            initialMode = EpicCalendarMode.Month,
        )
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        val pagerState = PagerState(pageCount = { mapping.pageCount })
        val state = BaseCalendarPagerState(
            mapping = mapping,
            calendarState = calendarState,
            pagerState = pagerState,
        )

        assertEquals(dateRange, state.dateRange)
        assertEquals(2, mapping.pageCount)
        assertEquals(LocalDate(2024, 2, 5), state.currentRange.start)
        assertEquals(LocalDate(2024, 2, 11), state.currentRange.endInclusive)

        val secondPage = state.mapping.pageAt(
            index = 1,
            fixedSixWeekGrid = false,
        )
        assertEquals(LocalDate(2024, 2, 12), secondPage.currentRange.start)
        assertEquals(LocalDate(2024, 2, 18), secondPage.currentRange.endInclusive)
    }

    @Test
    fun pagePositionAtMapsViewportFractionWithCurrentPageOffset() {
        val mapping = EpicCalendarPageMapping(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )
        val samePage = BaseCalendarPagerState(
            mapping = mapping,
            calendarState = calendarState(
                focusedDate = LocalDate(2024, 2, 15),
                initialMode = EpicCalendarMode.Month,
            ),
            pagerState = PagerState(
                currentPage = 5,
                currentPageOffsetFraction = 0.25f,
                pageCount = { mapping.pageCount },
            ),
        )
        assertEquals(5 to 0.25f, samePage.pagePositionAt(0f))
        assertEquals(5 to 0.75f, samePage.pagePositionAt(0.5f))
        assertEquals(6 to 0.125f, samePage.pagePositionAt(0.875f))

        val previousPage = BaseCalendarPagerState(
            mapping = mapping,
            calendarState = calendarState(
                focusedDate = LocalDate(2024, 2, 15),
                initialMode = EpicCalendarMode.Month,
            ),
            pagerState = PagerState(
                currentPage = 5,
                currentPageOffsetFraction = -0.25f,
                pageCount = { mapping.pageCount },
            ),
        )
        assertEquals(4 to 0.75f, previousPage.pagePositionAt(0f))
    }

    @Test
    fun syncFocusedDateMovesFocusUsingMapping() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31)
        val calendarState = calendarState(
            focusedDate = LocalDate(2024, 2, 10),
            initialMode = EpicCalendarMode.Month,
        )
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = calendarState.firstDayOfWeek,
        )
        val state = BaseCalendarPagerState(
            mapping = mapping,
            calendarState = calendarState,
            pagerState = PagerState(pageCount = { mapping.pageCount }),
        )

        state.syncFocusedDate(settledPage = 2)

        assertEquals(LocalDate(2024, 3, 10), calendarState.focusedDate)
    }

    private fun calendarState(
        focusedDate: LocalDate,
        initialMode: EpicCalendarMode,
    ): BaseCalendarState = BaseCalendarState(
        initialFocusedDate = focusedDate,
        firstDayOfWeek = DayOfWeek.MONDAY,
        initialMode = initialMode,
    )
}
