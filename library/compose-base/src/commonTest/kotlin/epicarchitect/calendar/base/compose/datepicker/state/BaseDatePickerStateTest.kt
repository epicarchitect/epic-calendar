package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.PagerState
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalFoundationApi::class)
class BaseDatePickerStateTest {

    private fun createState(
        selectedDates: List<LocalDate>,
        selectionMode: BaseDatePickerState.SelectionMode,
        selectableDates: SelectableDates,
    ) = BaseDatePickerState(
        selectedDates = selectedDates,
        selectionMode = selectionMode,
        selectableDates = selectableDates,
        pagerState = BaseCalendarPagerState(
            monthRange = YearMonth(2026, Month.JANUARY)..YearMonth(2026, Month.DECEMBER),
            pagerState = PagerState(pageCount = { 12 }),
            monthConfig = defaultBaseMonthCalendarConfig(),
        ),
    )

    @Test
    fun toggleSelectsAndUpdatesRanges() {
        val date = LocalDate(2026, 10, 1)
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Single,
            selectableDates = SelectableDates.All,
        )

        state.toggleDateSelection(date)

        assertEquals(listOf(date), state.selectedDates)
        assertEquals(listOf(date..date), state.selectionRanges)
        assertTrue(state.selectionRanges.any { date in it })
    }

    @Test
    fun toggleDeselectsAlreadySelectedDate() {
        val date = LocalDate(2026, 10, 1)
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Single,
            selectableDates = SelectableDates.All,
        )

        state.toggleDateSelection(date)
        state.toggleDateSelection(date)

        assertEquals(emptyList(), state.selectedDates)
        assertEquals(emptyList(), state.selectionRanges)
        assertFalse(state.selectionRanges.any { date in it })
    }

    @Test
    fun singleModeReplacesPreviousSelection() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Single,
            selectableDates = SelectableDates.All,
        )

        state.toggleDateSelection(first)
        state.toggleDateSelection(second)

        assertEquals(listOf(second), state.selectedDates)
        assertFalse(state.selectionRanges.any { first in it })
    }

    @Test
    fun multipleModeKeepsOnlyLastMaxSizeDates() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val third = LocalDate(2026, 10, 3)
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Multiple(maxSize = 2),
            selectableDates = SelectableDates.All,
        )

        state.toggleDateSelection(first)
        state.toggleDateSelection(second)
        state.toggleDateSelection(third)

        assertEquals(listOf(second, third), state.selectedDates)
        assertFalse(state.selectionRanges.any { first in it })
    }

    @Test
    fun seededSelectionIsTrimmedToMaxSize() {
        val state = createState(
            selectedDates = listOf(
                LocalDate(2026, 10, 1),
                LocalDate(2026, 10, 2),
                LocalDate(2026, 10, 3),
            ),
            selectionMode = BaseDatePickerState.SelectionMode.Multiple(maxSize = 2),
            selectableDates = SelectableDates.All,
        )

        assertEquals(
            listOf(LocalDate(2026, 10, 2), LocalDate(2026, 10, 3)),
            state.selectedDates,
        )
    }

    @Test
    fun notSelectableDateIsIgnored() {
        val blocked = LocalDate(2026, 10, 1)
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Single,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != blocked
            },
        )

        state.toggleDateSelection(blocked)

        assertEquals(emptyList(), state.selectedDates)
        assertFalse(state.selectionRanges.any { blocked in it })
    }

    @Test
    fun rangeModeProducesSingleRangeAndUpdatesItAfterToggle() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Range,
            selectableDates = SelectableDates.All,
        )

        state.toggleDateSelection(start)
        state.toggleDateSelection(end)

        assertEquals(listOf(start..end), state.selectionRanges)
        assertTrue(state.selectionRanges.any { LocalDate(2026, 10, 7) in it })

        val newEnd = LocalDate(2026, 10, 20)
        state.toggleDateSelection(newEnd)

        assertEquals(listOf(newEnd..newEnd), state.selectionRanges)
    }

    @Test
    fun changingSelectionModeKeepsTrimmingInvariant() {
        val state = createState(
            selectedDates = emptyList(),
            selectionMode = BaseDatePickerState.SelectionMode.Multiple(maxSize = 3),
            selectableDates = SelectableDates.All,
        )

        state.toggleDateSelection(LocalDate(2026, 10, 1))
        state.toggleDateSelection(LocalDate(2026, 10, 2))
        state.toggleDateSelection(LocalDate(2026, 10, 3))

        state.selectionMode = BaseDatePickerState.SelectionMode.Range

        assertEquals(
            listOf(LocalDate(2026, 10, 1), LocalDate(2026, 10, 3)),
            state.selectedDates,
        )
        assertEquals(
            listOf(LocalDate(2026, 10, 1)..LocalDate(2026, 10, 3)),
            state.selectionRanges,
        )
    }
}
