package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.rememberBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

@Stable
class BaseDatePickerState(
    selectedDates: List<LocalDate>,
    selectionMode: SelectionMode,
    selectableDates: SelectableDates,
    val pagerState: BaseCalendarPagerState,
) {
    private var _selectionMode by mutableStateOf(selectionMode)

    var selectedDates by mutableStateOf(selectedDates)

    var selectableDates by mutableStateOf(selectableDates)

    var selectionMode: SelectionMode
        get() = _selectionMode
        set(mode) {
            if (mode == _selectionMode) return
            _selectionMode = mode
            selectedDates = trimmedDateSelection(dates = selectedDates, mode = mode)
        }

    init {
        this.selectedDates = trimmedDateSelection(
            dates = this.selectedDates,
            mode = _selectionMode,
        )
    }

    val selectionRanges by derivedStateOf {
        val dates = this.selectedDates
        when (_selectionMode) {
            is SelectionMode.Range -> {
                if (dates.isEmpty()) {
                    emptyList()
                } else {
                    listOf(dates.min()..dates.max())
                }
            }

            is SelectionMode.Single, is SelectionMode.Multiple -> {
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
                dates.clear()
                dates.add(date)
            }

            is SelectionMode.Multiple -> {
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

    fun isDateSelected(date: LocalDate): Boolean = selectionRanges.any { date in it }

    sealed interface SelectionMode {
        data object Single : SelectionMode

        data class Multiple(val maxSize: Int) : SelectionMode {
            init {
                require(maxSize >= 1) { "maxSize must be >= 1, but was $maxSize" }
            }
        }

        data object Range : SelectionMode
    }
}

private fun trimmedDateSelection(
    dates: List<LocalDate>,
    mode: BaseDatePickerState.SelectionMode,
): List<LocalDate> = if (dates.isEmpty()) {
    emptyList()
} else {
    when (mode) {
        is BaseDatePickerState.SelectionMode.Range ->
            if (dates.size <= 2) dates else listOf(dates.min(), dates.max())

        is BaseDatePickerState.SelectionMode.Single ->
            dates.takeLast(1)

        is BaseDatePickerState.SelectionMode.Multiple ->
            dates.takeLast(mode.maxSize)
    }
}

@Composable
fun rememberBaseDatePickerState(
    monthRange: ClosedRange<YearMonth>,
    initialMonth: YearMonth = remember { todayBySystem().yearMonth },
    initialSelectedDates: List<LocalDate> = emptyList(),
    initialSelectionMode: BaseDatePickerState.SelectionMode =
        BaseDatePickerState.SelectionMode.Single,
    initialSelectableDates: SelectableDates = SelectableDates.All,
    monthConfig: BaseMonthCalendarConfig = rememberBaseMonthCalendarConfig(),
): BaseDatePickerState {
    val pagerState = rememberBaseCalendarPagerState(
        monthRange = monthRange,
        initialMonth = initialMonth,
        monthConfig = monthConfig,
    )

    return remember(pagerState) {
        BaseDatePickerState(
            selectedDates = initialSelectedDates,
            selectionMode = initialSelectionMode,
            selectableDates = initialSelectableDates,
            pagerState = pagerState,
        )
    }
}
