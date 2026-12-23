package epicarchitect.calendar.base.compose

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.compose.calendar.BaseCalendarCoreState
import epicarchitect.calendar.base.compose.calendar.BaseCalendarCoreStateSaver
import epicarchitect.calendar.base.compose.datepicker.state.MultipleDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.RangeDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.SelectableDates
import epicarchitect.calendar.base.compose.datepicker.state.SingleDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.multipleDatePickerStateSaver
import epicarchitect.calendar.base.compose.datepicker.state.rangeDatePickerStateSaver
import epicarchitect.calendar.base.compose.datepicker.state.singleDatePickerStateSaver
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StatePersistenceTest {

    @Test
    fun calendarCoreStateRestoresFocusedDateFirstDayOfWeekAndMode() {
        val modes = listOf(
            EpicCalendarMode.Month,
            EpicCalendarMode.Weeks(count = 2),
            EpicCalendarMode.Days(count = 3),
        )

        modes.forEach { mode ->
            val restored = BaseCalendarCoreStateSaver.saveAndRestore(
                BaseCalendarCoreState(
                    initialFocusedDate = LocalDate(2026, 7, 21),
                    firstDayOfWeek = DayOfWeek.SUNDAY,
                    mode = mode,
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
        }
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
