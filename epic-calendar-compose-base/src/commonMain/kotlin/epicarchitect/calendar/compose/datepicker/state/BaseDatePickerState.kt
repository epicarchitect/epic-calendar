package epicarchitect.calendar.compose.datepicker.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.EpicMonth
import epicarchitect.calendar.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.compose.pager.state.defaultBaseCalendarPagerMonthRange
import epicarchitect.calendar.compose.pager.state.rememberBaseCalendarPagerState
import kotlinx.datetime.LocalDate

@Stable
class BaseDatePickerState(
    selectedDates: List<LocalDate>,
    selectionMode: SelectionMode,
    selectableDates: SelectableDates,
    val pagerState: BaseCalendarPagerState
) {
    private var _selectionMode by mutableStateOf(selectionMode)

    var selectedDates by mutableStateOf(selectedDates)

    var selectableDates by mutableStateOf(selectableDates)

    var selectionMode: SelectionMode
        get() = _selectionMode
        set(mode) {
            if (mode == _selectionMode) return
            _selectionMode = mode
            selectedDates = trimmedDateSelection(selectedDates, mode)
        }

    init {
        this.selectedDates = trimmedDateSelection(this.selectedDates, _selectionMode)
    }

    val selectionRanges by derivedStateOf {
        val dates = this.selectedDates
        when (_selectionMode) {
            is SelectionMode.Range -> {
                if (dates.isEmpty()) emptyList()
                else listOf(dates.min()..dates.max())
            }

            is SelectionMode.Single -> {
                dates.map { it..it }
            }
        }
    }

    fun toggleDateSelection(date: LocalDate) {
        if (!selectableDates.isSelectableDate(date)) return

        val dates = selectedDates.toMutableList()
        val isRemoved = dates.remove(date)
        if (isRemoved) {
            selectedDates = dates
            return
        }

        when (val mode = _selectionMode) {
            is SelectionMode.Single -> {
                while (dates.size >= mode.maxSize) {
                    dates.removeFirst()
                }
                dates.add(date)
            }

            is SelectionMode.Range -> {
                if (dates.size == 2) {
                    dates.clear()
                }
                dates.add(date)
            }
        }

        selectedDates = dates
    }

    fun isDateSelected(date: LocalDate): Boolean =
        selectionRanges.any { date in it }

    sealed interface SelectionMode {
        data class Single(val maxSize: Int = 1) : SelectionMode {
            init {
                require(maxSize >= 1) { "maxSize must be >= 1, but was $maxSize" }
            }
        }

        object Range : SelectionMode
    }
}

private fun trimmedDateSelection(
    dates: List<LocalDate>,
    mode: BaseDatePickerState.SelectionMode
): List<LocalDate> = if (dates.isEmpty()) {
    emptyList()
} else {
    when (mode) {
        is BaseDatePickerState.SelectionMode.Range ->
            if (dates.size <= 2) dates else listOf(dates.min(), dates.max())

        is BaseDatePickerState.SelectionMode.Single ->
            dates.takeLast(mode.maxSize)
    }
}

@Composable
fun rememberBaseDatePickerState(
    monthRange: ClosedRange<EpicMonth> = remember { defaultBaseCalendarPagerMonthRange() },
    initialMonth: EpicMonth = remember { EpicMonth.now() },
    selectedDates: List<LocalDate> = emptyList(),
    selectionMode: BaseDatePickerState.SelectionMode = BaseDatePickerState.SelectionMode.Single(),
    selectableDates: SelectableDates = SelectableDates.All
): BaseDatePickerState {
    val pagerState = rememberBaseCalendarPagerState(
        monthRange = monthRange,
        initialMonth = initialMonth
    )

    val state = remember(pagerState) {
        BaseDatePickerState(
            selectedDates = selectedDates,
            selectionMode = selectionMode,
            selectableDates = selectableDates,
            pagerState = pagerState
        )
    }

    SideEffect(selectedDates) {
        state.selectedDates = trimmedDateSelection(selectedDates, selectionMode)
    }
    SideEffect(selectionMode) {
        state.selectionMode = selectionMode
    }
    SideEffect(selectableDates) {
        state.selectableDates = selectableDates
    }

    return state
}
