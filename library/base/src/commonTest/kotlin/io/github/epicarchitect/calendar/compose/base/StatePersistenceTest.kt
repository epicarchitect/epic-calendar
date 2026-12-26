package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StatePersistenceTest {

    @Test
    fun calendarStateRestoresFocusedDateFirstDayOfWeekAndMode() {
        val dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31)
        val modes = listOf(
            CalendarMode.Month,
            CalendarMode.Weeks(count = 2),
            CalendarMode.Days(count = 3),
        )

        modes.forEach { mode ->
            val saver = baseCalendarStateSaver(
                dateRange = dateRange,
                initialFocusedDate = LocalDate(2026, 1, 1),
                firstDayOfWeek = DayOfWeek.MONDAY,
                initialMode = CalendarMode.Month,
            )
            val restored = saver.saveAndRestore(
                BaseCalendarState(
                    dateRange = dateRange,
                    initialFocusedDate = LocalDate(2026, 7, 21),
                    initialFirstDayOfWeek = DayOfWeek.SUNDAY,
                    initialMode = mode,
                ),
            )

            assertEquals(
                expected = LocalDate(2026, 7, 21),
                actual = restored.focusedDate,
            )
            assertEquals(
                expected = DayOfWeek.SUNDAY,
                actual = restored.firstDayOfWeek,
            )
            assertEquals(
                expected = mode,
                actual = restored.mode,
            )
            assertEquals(
                expected = dateRange,
                actual = restored.dateRange,
            )
        }
    }

    @Test
    fun timelineStateRestoresScrollMinute() {
        val config = BaseTimelineConfig(
            hourHeight = 64.dp,
            timeAxisWidth = 52.dp,
            eventGap = 2.dp,
            eventShape = RoundedCornerShape(8.dp),
            startHour = 6,
            endHour = 22,
        )
        val saver = baseCalendarTimelineStateSaver(
            config = config,
            initialScrollTime = LocalTime(hour = 8, minute = 0),
        )
        val restored = saver.saveAndRestore(
            BaseCalendarTimelineState(
                config = config,
                initialScrollTime = LocalTime(hour = 8, minute = 0),
            ).apply {
                scrollMinute = 570f
            },
        )

        assertEquals(
            expected = 570f,
            actual = restored.scrollMinute,
        )
        assertEquals(
            expected = LocalTime(hour = 9, minute = 30),
            actual = restored.scrollTime,
        )
        assertNull(saver.restore("not-a-minute"))
    }

    @Test
    fun calendarStateRestoreToleratesMalformedState() {
        val dateRange = LocalDate(2026, 1, 1)..LocalDate(2026, 12, 31)
        val fallbackDate = LocalDate(2026, 7, 21)
        val saver = baseCalendarStateSaver(
            dateRange = dateRange,
            initialFocusedDate = fallbackDate,
            firstDayOfWeek = DayOfWeek.MONDAY,
            initialMode = CalendarMode.Month,
        )

        val malformed = requireNotNull(
            saver.restore(listOf("not-a-date", "NOT_A_DAY", "weeks:999")),
        )
        val outOfRange = requireNotNull(
            saver.restore(listOf("2027-01-01", "SUNDAY", "days:0")),
        )
        val unknownMode = requireNotNull(
            saver.restore(listOf("2026-07-21", "SUNDAY", "years:1")),
        )
        val empty = requireNotNull(saver.restore(emptyList<String>()))

        assertEquals(fallbackDate, malformed.focusedDate)
        assertEquals(DayOfWeek.MONDAY, malformed.firstDayOfWeek)
        assertEquals(CalendarMode.Month, malformed.mode)
        assertEquals(fallbackDate, outOfRange.focusedDate)
        assertEquals(CalendarMode.Month, outOfRange.mode)
        assertEquals(CalendarMode.Month, unknownMode.mode)
        assertEquals(DayOfWeek.MONDAY, empty.firstDayOfWeek)
        assertEquals(fallbackDate, empty.focusedDate)
        assertEquals(CalendarMode.Month, empty.mode)
    }

    @Test
    fun timeSelectionStateRestoresSelectionAndSnapMinutes() {
        val start = LocalDateTime(LocalDate(2026, 7, 21), LocalTime(9, 0))
        val end = LocalDateTime(LocalDate(2026, 7, 21), LocalTime(10, 30))
        val selected = BaseTimeSelectionState(snapMinutes = 30).apply {
            setSelection(start = start, endExclusive = end)
        }
        val empty = BaseTimeSelectionState(snapMinutes = 30)

        val selectedRestored = BaseTimeSelectionStateSaver.saveAndRestore(selected)
        val emptyRestored = BaseTimeSelectionStateSaver.saveAndRestore(empty)

        assertEquals(expected = 30, actual = selectedRestored.snapMinutes)
        assertEquals(
            expected = BaseTimeSelection(start = start, endExclusive = end),
            actual = selectedRestored.selection,
        )
        assertEquals(expected = 30, actual = emptyRestored.snapMinutes)
        assertNull(emptyRestored.selection)
    }

    @Test
    fun singlePickerStateRestoresSelection() {
        val saver = singleDatePickerStateSaver(
            selectableDates = SelectableDates.All,
            dateRange = null,
        )
        val date = LocalDate(2026, 7, 21)

        val selectedRestored = saver.saveAndRestore(
            SingleDatePickerState(
                selectedDate = date,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )
        val emptyRestored = saver.saveAndRestore(
            SingleDatePickerState(
                selectedDate = null,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )

        assertEquals(
            expected = date,
            actual = selectedRestored.selectedDate,
        )
        assertNull(emptyRestored.selectedDate)
    }

    @Test
    fun multiplePickerStateRestoresSelectedDatesAndMaxSize() {
        val saver = multipleDatePickerStateSaver(
            maxSize = 3,
            selectableDates = SelectableDates.All,
            dateRange = null,
        )
        val dates = listOf(
            LocalDate(2026, 7, 21),
            LocalDate(2026, 7, 28),
        )

        val restored = saver.saveAndRestore(
            MultipleDatePickerState(
                selectedDates = dates,
                maxSize = 3,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )
        val emptyRestored = saver.saveAndRestore(
            MultipleDatePickerState(
                selectedDates = emptyList(),
                maxSize = 3,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )

        assertEquals(
            expected = dates,
            actual = restored.selectedDates,
        )
        assertEquals(
            expected = 3,
            actual = restored.maxSize,
        )
        assertEquals(
            expected = emptyList(),
            actual = emptyRestored.selectedDates,
        )
    }

    @Test
    fun timeSelectionStateRestoreRejectsMalformedSnapMinutes() {
        assertNull(
            BaseTimeSelectionStateSaver.restore(
                listOf("not-a-number", "not-a-date", "also-not-a-date"),
            ),
        )
    }

    @Test
    fun singlePickerRestoreDropsInvalidSelection() {
        val selectedDate = LocalDate(2026, 7, 21)
        val state = SingleDatePickerState(
            selectedDate = selectedDate,
            selectableDates = SelectableDates.All,
        )

        val outOfRangeSaver = singleDatePickerStateSaver(
            selectableDates = SelectableDates.All,
            dateRange = LocalDate(2026, 8, 1)..LocalDate(2026, 8, 31),
        )
        val notSelectableSaver = singleDatePickerStateSaver(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate) = date != selectedDate
            },
            dateRange = null,
        )

        assertNull(outOfRangeSaver.saveAndRestore(state).selectedDate)
        assertNull(notSelectableSaver.saveAndRestore(state).selectedDate)
    }

    @Test
    fun multiplePickerRestoreFiltersDuplicatesUnsortedAndOutOfRangeDates() {
        val saver = multipleDatePickerStateSaver(
            maxSize = 2,
            selectableDates = SelectableDates.All,
            dateRange = LocalDate(2026, 7, 1)..LocalDate(2026, 7, 5),
        )

        val restored = requireNotNull(
            saver.restore(
                "2026-07-05,2026-07-01,2026-07-01,2026-07-09",
            ),
        )

        assertEquals(
            listOf(LocalDate(2026, 7, 1), LocalDate(2026, 7, 5)),
            restored.selectedDates,
        )
    }

    @Test
    fun multiplePickerRestoreToleratesMalformedDates() {
        val saver = multipleDatePickerStateSaver(
            maxSize = 2,
            selectableDates = SelectableDates.All,
            dateRange = LocalDate(2026, 7, 1)..LocalDate(2026, 7, 5),
        )

        val restored = requireNotNull(
            saver.restore("not-a-date,2026-07-01,2026-07-02"),
        )

        assertEquals(
            listOf(LocalDate(2026, 7, 1), LocalDate(2026, 7, 2)),
            restored.selectedDates,
        )
    }

    @Test
    fun rangePickerRestoreDropsInvalidEndpoints() {
        val saver = rangeDatePickerStateSaver(
            selectableDates = SelectableDates.All,
            dateRange = LocalDate(2026, 7, 1)..LocalDate(2026, 7, 5),
        )

        val reversed = requireNotNull(saver.restore("2026-07-05|2026-07-01"))
        val outOfRange = requireNotNull(saver.restore("2026-07-01|2026-07-09"))
        val noStart = requireNotNull(saver.restore("|2026-07-05"))

        assertEquals(LocalDate(2026, 7, 5), reversed.selectedStartDate)
        assertNull(reversed.selectedEndDate)
        assertEquals(LocalDate(2026, 7, 1), outOfRange.selectedStartDate)
        assertNull(outOfRange.selectedEndDate)
        assertNull(noStart.selectedStartDate)
        assertNull(noStart.selectedEndDate)
    }

    @Test
    fun rangePickerStateRestoresSelection() {
        val saver = rangeDatePickerStateSaver(
            selectableDates = SelectableDates.All,
            dateRange = null,
        )
        val start = LocalDate(2026, 7, 21)
        val end = LocalDate(2026, 7, 25)

        val rangeRestored = saver.saveAndRestore(
            RangeDatePickerState(
                selectedStartDate = start,
                selectedEndDate = end,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )
        val startOnlyRestored = saver.saveAndRestore(
            RangeDatePickerState(
                selectedStartDate = start,
                selectedEndDate = null,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )
        val emptyRestored = saver.saveAndRestore(
            RangeDatePickerState(
                selectedStartDate = null,
                selectedEndDate = null,
                selectableDates = SelectableDates.All,
                dateRange = null,
            ),
        )

        assertEquals(
            expected = start,
            actual = rangeRestored.selectedStartDate,
        )
        assertEquals(
            expected = end,
            actual = rangeRestored.selectedEndDate,
        )
        assertEquals(
            expected = start,
            actual = startOnlyRestored.selectedStartDate,
        )
        assertNull(startOnlyRestored.selectedEndDate)
        assertNull(emptyRestored.selectedStartDate)
        assertNull(emptyRestored.selectedEndDate)
    }
}

private fun <T, S : Any> Saver<T, S>.saveAndRestore(value: T): T {
    val scope = object : SaverScope {
        override fun canBeSaved(value: Any): Boolean = true
    }
    val saved = with(this@saveAndRestore) {
        scope.save(value)
    }
    requireNotNull(saved) { "State was not saved" }

    return requireNotNull(this.restore(saved)) { "State was not restored" }
}
