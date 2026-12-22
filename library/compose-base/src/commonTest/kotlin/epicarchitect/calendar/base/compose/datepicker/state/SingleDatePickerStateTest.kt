package epicarchitect.calendar.base.compose.datepicker.state

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SingleDatePickerStateTest {

    @Test
    fun toggleSelectsAndUpdatesRanges() {
        val date = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(selectedDate = null, selectableDates = SelectableDates.All)

        state.toggleDateSelection(date)

        assertEquals(date, state.selectedDate)
        assertEquals(listOf(date..date), state.selectionRanges)
        assertTrue(state.selectionRanges.any { date in it })
    }

    @Test
    fun toggleDeselectsAlreadySelectedDate() {
        val date = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(selectedDate = null, selectableDates = SelectableDates.All)

        state.toggleDateSelection(date)
        state.toggleDateSelection(date)

        assertNull(state.selectedDate)
        assertEquals(emptyList(), state.selectionRanges)
        assertFalse(state.selectionRanges.any { date in it })
    }

    @Test
    fun selectingNewDateReplacesPreviousSelection() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val state = SingleDatePickerState(selectedDate = null, selectableDates = SelectableDates.All)

        state.toggleDateSelection(first)
        state.toggleDateSelection(second)

        assertEquals(second, state.selectedDate)
        assertFalse(state.selectionRanges.any { first in it })
    }

    @Test
    fun seededSelectionExposesRange() {
        val date = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(selectedDate = date, selectableDates = SelectableDates.All)

        assertEquals(date, state.selectedDate)
        assertEquals(listOf(date..date), state.selectionRanges)
    }

    @Test
    fun notSelectableDateIsIgnored() {
        val blocked = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != blocked
            },
        )

        state.toggleDateSelection(blocked)

        assertNull(state.selectedDate)
        assertEquals(emptyList(), state.selectionRanges)
        assertFalse(state.selectionRanges.any { blocked in it })
    }
}
