package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RangeDatePickerStateTest {

    @Test
    fun twoTapsProduceRange() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(start)

        assertEquals(start, state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertEquals(listOf(start..start), state.selectionRanges)

        state.toggleDateSelection(end)

        assertEquals(start, state.selectedStartDate)
        assertEquals(end, state.selectedEndDate)
        assertEquals(listOf(start..end), state.selectionRanges)
        assertTrue(state.selectionRanges.any { LocalDate(2026, 10, 7) in it })
    }

    @Test
    fun isDateSelectedChecksSelectionRange() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertFalse(state.isDateSelected(start))

        state.toggleDateSelection(start)
        assertTrue(state.isDateSelected(start))
        assertFalse(state.isDateSelected(LocalDate(2026, 10, 6)))

        state.toggleDateSelection(end)
        assertTrue(state.isDateSelected(start))
        assertTrue(state.isDateSelected(LocalDate(2026, 10, 7)))
        assertTrue(state.isDateSelected(end))
        assertFalse(state.isDateSelected(LocalDate(2026, 10, 4)))
        assertFalse(state.isDateSelected(LocalDate(2026, 10, 11)))
    }

    @Test
    fun earlierSecondTapBecomesStart() {
        val end = LocalDate(2026, 10, 10)
        val start = LocalDate(2026, 10, 5)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(end)
        state.toggleDateSelection(start)

        assertEquals(start, state.selectedStartDate)
        assertEquals(end, state.selectedEndDate)
        assertEquals(listOf(start..end), state.selectionRanges)
    }

    @Test
    fun thirdTapStartsNewRange() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val newStart = LocalDate(2026, 10, 20)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(start)
        state.toggleDateSelection(end)
        state.toggleDateSelection(newStart)

        assertEquals(newStart, state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertEquals(listOf(newStart..newStart), state.selectionRanges)
    }

    @Test
    fun tappingEndCollapsesRangeToStart() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(start)
        state.toggleDateSelection(end)
        state.toggleDateSelection(end)

        assertEquals(start, state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertEquals(listOf(start..start), state.selectionRanges)
    }

    @Test
    fun tappingStartCollapsesRangeToEnd() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.toggleDateSelection(start)
        state.toggleDateSelection(end)
        state.toggleDateSelection(start)

        assertEquals(end, state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertEquals(listOf(end..end), state.selectionRanges)
    }

    @Test
    fun singleDaySelectionClearsOnClickForStartOnlyAndEqualDates() {
        val date = LocalDate(2026, 10, 5)

        val startOnly = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )
        startOnly.toggleDateSelection(date)
        assertEquals(date, startOnly.selectedStartDate)
        assertNull(startOnly.selectedEndDate)

        startOnly.toggleDateSelection(date)
        assertNull(startOnly.selectedStartDate)
        assertNull(startOnly.selectedEndDate)
        assertEquals(emptyList(), startOnly.selectionRanges)

        val seededEqual = RangeDatePickerState(
            selectedStartDate = date,
            selectedEndDate = date,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )
        assertEquals(listOf(date..date), seededEqual.selectionRanges)

        seededEqual.toggleDateSelection(date)
        assertNull(seededEqual.selectedStartDate)
        assertNull(seededEqual.selectedEndDate)
        assertEquals(emptyList(), seededEqual.selectionRanges)

        val programmatic = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )
        programmatic.setSelection(startDate = date, endDate = date)
        programmatic.toggleDateSelection(date)
        assertNull(programmatic.selectedStartDate)
        assertNull(programmatic.selectedEndDate)
        assertEquals(emptyList(), programmatic.selectionRanges)
    }

    @Test
    fun updatingDateRangeClearsInvalidEndpoints() {
        val range = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 10)
        val start = LocalDate(2026, 10, 2)
        val end = LocalDate(2026, 10, 8)
        val state = RangeDatePickerState(
            selectedStartDate = start,
            selectedEndDate = end,
            selectableDates = SelectableDates.All,
            dateRange = range,
        )

        state.dateRange = LocalDate(2026, 10, 1)..LocalDate(2026, 10, 5)

        assertEquals(start, state.selectedStartDate)
        assertNull(state.selectedEndDate)

        state.dateRange = LocalDate(2026, 10, 6)..LocalDate(2026, 10, 10)

        assertNull(state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertEquals(emptyList(), state.selectionRanges)
    }

    @Test
    fun seededRangeExposesRange() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = start,
            selectedEndDate = end,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        assertEquals(listOf(start..end), state.selectionRanges)
    }

    @Test
    fun invalidSeededRangeIsRejected() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)

        assertFailsWith<IllegalArgumentException> {
            RangeDatePickerState(
                selectedStartDate = null,
                selectedEndDate = end,
                selectableDates = SelectableDates.All,
                dateRange = null,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            RangeDatePickerState(
                selectedStartDate = end,
                selectedEndDate = start,
                selectableDates = SelectableDates.All,
                dateRange = null,
            )
        }
    }

    @Test
    fun setSelectionUpdatesRangeAndValidatesOrder() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.setSelection(startDate = start, endDate = end)

        assertEquals(listOf(start..end), state.selectionRanges)

        assertFailsWith<IllegalArgumentException> {
            state.setSelection(startDate = end, endDate = start)
        }
        assertFailsWith<IllegalArgumentException> {
            state.setSelection(startDate = null, endDate = end)
        }
    }

    @Test
    fun dateRangeRestrictsToggleAndProgrammaticSelection() {
        val range = LocalDate(2026, 10, 5)..LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = SelectableDates.All,
            dateRange = range,
        )

        state.toggleDateSelection(LocalDate(2026, 10, 4))
        assertNull(state.selectedStartDate)

        state.toggleDateSelection(LocalDate(2026, 10, 5))
        assertEquals(LocalDate(2026, 10, 5), state.selectedStartDate)

        assertFailsWith<IllegalArgumentException> {
            state.setSelection(
                startDate = LocalDate(2026, 10, 5),
                endDate = LocalDate(2026, 10, 11),
            )
        }
        assertEquals(LocalDate(2026, 10, 5), state.selectedStartDate)
        assertNull(state.selectedEndDate)
    }

    @Test
    fun notSelectableDateIsIgnored() {
        val blocked = LocalDate(2026, 10, 5)
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != blocked
            },
            dateRange = null,
        )

        state.toggleDateSelection(blocked)

        assertNull(state.selectedStartDate)
        assertNull(state.selectedEndDate)
        assertFalse(state.selectionRanges.any { blocked in it })
    }

    @Test
    fun changingSelectableDatesClearsInvalidStartOrEnd() {
        val start = LocalDate(2026, 10, 5)
        val end = LocalDate(2026, 10, 10)
        val state = RangeDatePickerState(
            selectedStartDate = start,
            selectedEndDate = end,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )

        state.selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != end
        }

        assertEquals(start, state.selectedStartDate)
        assertNull(state.selectedEndDate)

        state.selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != start
        }

        assertNull(state.selectedStartDate)
        assertNull(state.selectedEndDate)
    }

    @Test
    fun selectedDateCanBeDeselectedAfterPredicateChange() {
        val date = LocalDate(2026, 10, 5)
        var isSelectable = true
        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = isSelectable
            },
            dateRange = null,
        )

        state.toggleDateSelection(date)
        isSelectable = false
        state.toggleDateSelection(date)

        assertNull(state.selectedStartDate)
        assertNull(state.selectedEndDate)
    }

    @Test
    fun programmaticSelectionRejectsNotSelectableDates() {
        val blocked = LocalDate(2026, 10, 5)
        val selectable = LocalDate(2026, 10, 10)
        val selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate) = date != blocked
        }

        assertFailsWith<IllegalArgumentException> {
            RangeDatePickerState(
                selectedStartDate = blocked,
                selectedEndDate = null,
                selectableDates = selectableDates,
                dateRange = null,
            )
        }

        val state = RangeDatePickerState(
            selectedStartDate = null,
            selectedEndDate = null,
            selectableDates = selectableDates,
            dateRange = null,
        )
        assertFailsWith<IllegalArgumentException> {
            state.setSelection(startDate = blocked, endDate = selectable)
        }
        assertFailsWith<IllegalArgumentException> {
            state.setSelection(startDate = selectable, endDate = blocked)
        }
        assertNull(state.selectedStartDate)
        assertNull(state.selectedEndDate)
    }
}
