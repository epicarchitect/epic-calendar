package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MultipleDatePickerStateTest {

    @Test
    fun toggleAddsAndRemovesDates() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(first)
        state.toggleDateSelection(second)

        assertEquals(listOf(first, second), state.selectedDates)
        assertEquals(listOf(first..first, second..second), state.selectionRanges)
        assertTrue(state.selectionRanges.any { first in it })

        state.toggleDateSelection(first)

        assertEquals(listOf(second), state.selectedDates)
        assertFalse(state.selectionRanges.any { first in it })
    }

    @Test
    fun isDateSelectedChecksSortedSelection() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 3)
        val third = LocalDate(2026, 10, 5)
        val state = MultipleDatePickerState(
            selectedDates = listOf(first, second, third),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertTrue(state.isDateSelected(first))
        assertTrue(state.isDateSelected(second))
        assertTrue(state.isDateSelected(third))
        assertFalse(state.isDateSelected(LocalDate(2026, 10, 2)))
        assertFalse(state.isDateSelected(LocalDate(2026, 10, 4)))
        assertFalse(state.isDateSelected(LocalDate(2026, 10, 6)))
    }

    @Test
    fun maxSizeKeepsOnlyLastSelectedDates() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val third = LocalDate(2026, 10, 3)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = 2,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(first)
        state.toggleDateSelection(second)
        state.toggleDateSelection(third)

        assertEquals(listOf(second, third), state.selectedDates)
        assertFalse(state.selectionRanges.any { first in it })
    }

    @Test
    fun unlimitedSelectionKeepsAllDates() {
        val dates = listOf(
            LocalDate(2026, 10, 1),
            LocalDate(2026, 10, 2),
            LocalDate(2026, 10, 3),
        )
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        dates.forEach(state::toggleDateSelection)

        assertEquals(dates, state.selectedDates)
    }

    @Test
    fun seededSelectionIsTrimmedToMaxSize() {
        val state = MultipleDatePickerState(
            selectedDates = listOf(
                LocalDate(2026, 10, 1),
                LocalDate(2026, 10, 2),
                LocalDate(2026, 10, 3),
            ),
            maxSize = 2,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertEquals(
            listOf(LocalDate(2026, 10, 2), LocalDate(2026, 10, 3)),
            state.selectedDates,
        )
    }

    @Test
    fun settingSelectionKeepsMaxSizeInvariant() {
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = 2,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.selectedDates = listOf(
            LocalDate(2026, 10, 1),
            LocalDate(2026, 10, 2),
            LocalDate(2026, 10, 3),
        )

        assertEquals(
            listOf(LocalDate(2026, 10, 2), LocalDate(2026, 10, 3)),
            state.selectedDates,
        )
    }

    @Test
    fun zeroMaxSizeIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            MultipleDatePickerState(
                selectedDates = emptyList(),
                maxSize = 0,
                selectableDates = SelectableDates.All,
                dateRange = null,
            )
        }
    }

    @Test
    fun dateRangeRestrictsToggleAndProgrammaticSelection() {
        val range = LocalDate(2026, 10, 5)..LocalDate(2026, 10, 10)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = range,
        )

        state.toggleDateSelection(LocalDate(2026, 10, 4))
        assertEquals(emptyList(), state.selectedDates)

        state.toggleDateSelection(LocalDate(2026, 10, 5))
        assertEquals(listOf(LocalDate(2026, 10, 5)), state.selectedDates)

        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(LocalDate(2026, 10, 11))
        }
        assertEquals(listOf(LocalDate(2026, 10, 5)), state.selectedDates)
    }

    @Test
    fun notSelectableDateIsIgnored() {
        val blocked = LocalDate(2026, 10, 1)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != blocked
            },
            dateRange = null,
        )

        state.toggleDateSelection(blocked)

        assertEquals(emptyList(), state.selectedDates)
        assertFalse(state.selectionRanges.any { blocked in it })
    }

    @Test
    fun changingSelectableDatesDropsInvalidDates() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val state = MultipleDatePickerState(
            selectedDates = listOf(first, second),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != first
        }

        assertEquals(listOf(second), state.selectedDates)
    }

    @Test
    fun selectedDateCanBeDeselectedAfterPredicateChange() {
        val date = LocalDate(2026, 10, 1)
        var isSelectable = true
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = isSelectable
            },
            dateRange = null,
        )

        state.toggleDateSelection(date)
        isSelectable = false
        state.toggleDateSelection(date)

        assertEquals(emptyList(), state.selectedDates)
    }

    @Test
    fun programmaticSelectionRejectsNotSelectableDates() {
        val blocked = LocalDate(2026, 10, 1)
        val selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != blocked
        }

        assertFailsWith<IllegalArgumentException> {
            MultipleDatePickerState(
                selectedDates = listOf(blocked),
                maxSize = null,
                selectableDates = selectableDates,
                dateRange = null,
            )
        }

        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = selectableDates,
            dateRange = null,
        )
        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(blocked)
        }
        assertEquals(emptyList(), state.selectedDates)
    }

    @Test
    fun programmaticSelectionRejectsDuplicatesAndUnsortedDates() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(first, first)
        }
        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(second, first)
        }
        assertEquals(emptyList(), state.selectedDates)
    }

    @Test
    fun programmaticSelectionIsValidatedBeforeMaxSizeIsApplied() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val outOfRange = LocalDate(2026, 10, 11)
        val range = first..LocalDate(2026, 10, 10)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = 1,
            selectableDates = SelectableDates.All,
            dateRange = range,
        )

        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(outOfRange, second)
        }
        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(second, second)
        }
        assertFailsWith<IllegalArgumentException> {
            state.selectedDates = listOf(second, first)
        }
        assertEquals(emptyList(), state.selectedDates)

        state.selectedDates = listOf(first, second)
        assertEquals(listOf(second), state.selectedDates)

        assertFailsWith<IllegalArgumentException> {
            MultipleDatePickerState(
                selectedDates = listOf(outOfRange, second),
                maxSize = 1,
                selectableDates = SelectableDates.All,
                dateRange = range,
            )
        }
    }

    @Test
    fun updatingDateRangeDropsOutOfRangeDates() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 5)
        val state = MultipleDatePickerState(
            selectedDates = listOf(first, second),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.dateRange = LocalDate(2026, 10, 3)..LocalDate(2026, 10, 10)

        assertEquals(listOf(second), state.selectedDates)
    }

    @Test
    fun toggleKeepsSelectionSorted() {
        val first = LocalDate(2026, 10, 1)
        val second = LocalDate(2026, 10, 2)
        val state = MultipleDatePickerState(
            selectedDates = emptyList(),
            maxSize = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(second)
        state.toggleDateSelection(first)

        assertEquals(listOf(first, second), state.selectedDates)
    }
}
