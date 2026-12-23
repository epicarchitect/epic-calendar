package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDate

@Stable
abstract class BaseDatePickerState(
    selectableDates: SelectableDates,
    val dateRange: ClosedRange<LocalDate>?,
) {
    constructor(selectableDates: SelectableDates) : this(
        selectableDates = selectableDates,
        dateRange = null,
    )

    init {
        require(dateRange == null || dateRange.start <= dateRange.endInclusive) {
            "dateRange start must be <= endInclusive"
        }
    }

    private var _selectableDates by mutableStateOf(selectableDates)

    var selectableDates: SelectableDates
        get() = _selectableDates
        set(value) {
            _selectableDates = value
            onSelectableDatesChanged()
        }

    abstract val selectionRanges: List<ClosedRange<LocalDate>>

    abstract fun toggleDateSelection(date: LocalDate)

    protected open fun onSelectableDatesChanged() = Unit

    protected fun isDateInRange(date: LocalDate): Boolean = dateRange == null || date in dateRange
}
