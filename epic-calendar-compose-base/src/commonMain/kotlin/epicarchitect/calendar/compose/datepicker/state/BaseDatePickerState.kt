package epicarchitect.calendar.compose.datepicker.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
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
    var selectedDates by mutableStateOf(selectedDates)
    var selectableDates by mutableStateOf(selectableDates)
    private var _selectionMode by mutableStateOf(selectionMode)
    var selectionMode: SelectionMode
        get() = _selectionMode
        set(mode) {
            _selectionMode = mode
            val dates = selectedDates
            selectedDates = if (dates.isEmpty()) {
                emptyList()
            } else {
                when (mode) {
                    is SelectionMode.Range -> {
                        if (dates.size == 1) listOf(dates.first())
                        else listOf(dates.min(), dates.max())
                    }

                    is SelectionMode.Single -> {
                        dates.takeLast(mode.maxSize)
                    }
                }
            }
        }

    init {
        this.selectedDates = when (val mode = this.selectionMode) {
            is SelectionMode.Single -> this.selectedDates.takeLast(mode.maxSize)
            is SelectionMode.Range -> {
                if (this.selectedDates.size <= 2) this.selectedDates
                else listOf(this.selectedDates.min(), this.selectedDates.max())
            }
        }
    }

    val selectionRanges: List<ClosedRange<LocalDate>>
        get() = when (selectionMode) {
            is SelectionMode.Range -> {
                if (selectedDates.isEmpty()) emptyList()
                else listOf(selectedDates.min()..selectedDates.max())
            }

            is SelectionMode.Single -> {
                selectedDates.map { it..it }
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

        when (val mode = selectionMode) {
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

@Composable
fun rememberBaseDatePickerState(
    monthRange: ClosedRange<EpicMonth> = defaultBaseCalendarPagerMonthRange(),
    initialMonth: EpicMonth = EpicMonth.now(),
    selectedDates: List<LocalDate> = emptyList(),
    selectionMode: BaseDatePickerState.SelectionMode = BaseDatePickerState.SelectionMode.Single(),
    selectableDates: SelectableDates = SelectableDates.All
): BaseDatePickerState {
    val pagerState = rememberBaseCalendarPagerState(
        monthRange = monthRange,
        initialMonth = initialMonth
    )

    return remember(
        selectedDates,
        selectionMode,
        selectableDates,
        pagerState
    ) {
        BaseDatePickerState(
            selectedDates = selectedDates,
            selectionMode = selectionMode,
            selectableDates = selectableDates,
            pagerState = pagerState
        )
    }
}
