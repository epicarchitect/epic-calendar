package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDate

@Stable
abstract class BaseDatePickerState(
    selectableDates: SelectableDates,
    dateRange: ClosedRange<LocalDate>?,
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

    private var _dateRange by mutableStateOf(dateRange)

    private var _selectableDates by mutableStateOf(selectableDates)

    var selectableDates: SelectableDates
        get() = _selectableDates
        set(value) {
            _selectableDates = value
            onSelectableDatesChanged()
        }

    var dateRange: ClosedRange<LocalDate>?
        get() = _dateRange
        set(value) {
            require(value == null || value.start <= value.endInclusive) {
                "dateRange start must be <= endInclusive"
            }
            if (value == _dateRange) return
            _dateRange = value
            onDateRangeChanged()
        }

    abstract val selectionRanges: List<ClosedRange<LocalDate>>

    abstract fun isDateSelected(date: LocalDate): Boolean

    abstract fun toggleDateSelection(date: LocalDate)

    fun isDateSelectable(date: LocalDate): Boolean = isDateInRange(date) && selectableDates.isSelectableDate(date)

    protected open fun onSelectableDatesChanged() = Unit

    protected open fun onDateRangeChanged() = Unit

    protected fun isDateInRange(date: LocalDate): Boolean {
        val range = _dateRange ?: return true
        return date in range
    }
}
