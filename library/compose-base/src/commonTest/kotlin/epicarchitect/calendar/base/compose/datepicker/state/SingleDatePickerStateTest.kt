package epicarchitect.calendar.base.compose.datepicker.state

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SingleDatePickerStateTest {

    @Test
    fun toggleSelectsAndUpdatesRanges() {
        val date = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(date)

        assertEquals(date, state.selectedDate)
        assertEquals(listOf(date..date), state.selectionRanges)
        assertTrue(state.selectionRanges.any { date in it })
    }

    @Test
    fun isDateSelectedChecksSingleSelection() {
        val date = LocalDate(2026, 10, 1)
        val other = LocalDate(2026, 10, 2)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertFalse(state.isDateSelected(date))

        state.toggleDateSelection(date)
        assertTrue(state.isDateSelected(date))
        assertFalse(state.isDateSelected(other))

        state.toggleDateSelection(date)
        assertFalse(state.isDateSelected(date))
    }

    @Test
    fun toggleDeselectsAlreadySelectedDate() {
        val date = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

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
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(first)
        state.toggleDateSelection(second)

        assertEquals(second, state.selectedDate)
        assertFalse(state.selectionRanges.any { first in it })
    }

    @Test
    fun seededSelectionExposesRange() {
        val date = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(
            selectedDate = date,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertEquals(date, state.selectedDate)
        assertEquals(listOf(date..date), state.selectionRanges)
    }

    @Test
    fun dateRangeRestrictsToggleAndProgrammaticSelection() {
        val range = LocalDate(2026, 10, 5)..LocalDate(2026, 10, 10)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = SelectableDates.All,
            dateRange = range,
        )

        state.toggleDateSelection(LocalDate(2026, 10, 4))
        assertNull(state.selectedDate)

        state.toggleDateSelection(LocalDate(2026, 10, 5))
        assertEquals(LocalDate(2026, 10, 5), state.selectedDate)

        assertFailsWith<IllegalArgumentException> {
            state.selectedDate = LocalDate(2026, 10, 11)
        }
        assertEquals(LocalDate(2026, 10, 5), state.selectedDate)
    }

    @Test
    fun notSelectableDateIsIgnored() {
        val blocked = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != blocked
            },
            dateRange = null,
        )

        state.toggleDateSelection(blocked)

        assertNull(state.selectedDate)
        assertEquals(emptyList(), state.selectionRanges)
        assertFalse(state.selectionRanges.any { blocked in it })
    }

    @Test
    fun changingSelectableDatesClearsInvalidSelection() {
        val selected = LocalDate(2026, 10, 1)
        val state = SingleDatePickerState(
            selectedDate = selected,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != selected
        }

        assertNull(state.selectedDate)
    }

    @Test
    fun selectedDateCanBeDeselectedAfterPredicateChange() {
        val date = LocalDate(2026, 10, 1)
        var isSelectable = true
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = isSelectable
            },
            dateRange = null,
        )

        state.toggleDateSelection(date)
        isSelectable = false
        state.toggleDateSelection(date)

        assertNull(state.selectedDate)
    }

    @Test
    fun isDateSelectableCombinesRangeAndSelectableDates() {
        val blocked = LocalDate(2026, 10, 7)
        val range = LocalDate(2026, 10, 5)..LocalDate(2026, 10, 10)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != blocked
            },
            dateRange = range,
        )

        assertTrue(state.isDateSelectable(LocalDate(2026, 10, 5)))
        assertFalse(state.isDateSelectable(blocked))
        assertFalse(state.isDateSelectable(LocalDate(2026, 10, 4)))
        assertFalse(state.isDateSelectable(LocalDate(2026, 10, 11)))
    }

    @Test
    fun updatingDateRangeClearsOutOfRangeSelection() {
        val selected = LocalDate(2026, 10, 5)
        val state = SingleDatePickerState(
            selectedDate = selected,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.dateRange = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 3)

        assertNull(state.selectedDate)

        state.dateRange = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 10)
        state.toggleDateSelection(selected)
        state.dateRange = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 6)

        assertEquals(selected, state.selectedDate)
    }

    @Test
    fun updatingDateRangeRejectsReversedRange() {
        val range = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 10)
        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = SelectableDates.All,
            dateRange = range,
        )

        assertFailsWith<IllegalArgumentException> {
            state.dateRange = LocalDate(2026, 10, 10)..LocalDate(2026, 10, 1)
        }
        assertEquals(range, state.dateRange)
    }

    @Test
    fun programmaticSelectionRejectsNotSelectableDate() {
        val blocked = LocalDate(2026, 10, 1)
        val selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != blocked
        }

        assertFailsWith<IllegalArgumentException> {
            SingleDatePickerState(
                selectedDate = blocked,
                selectableDates = selectableDates,
                dateRange = null,
            )
        }

        val state = SingleDatePickerState(
            selectedDate = null,
            selectableDates = selectableDates,
            dateRange = null,
        )
        assertFailsWith<IllegalArgumentException> {
            state.selectedDate = blocked
        }
        assertNull(state.selectedDate)
    }
}
