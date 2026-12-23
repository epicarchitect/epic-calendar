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
    init {
        require(dateRange == null || dateRange.start <= dateRange.endInclusive) {
            "dateRange start must be <= endInclusive"
        }
    }

    var selectableDates by mutableStateOf(selectableDates)

    abstract val selectionRanges: List<ClosedRange<LocalDate>>

    abstract fun toggleDateSelection(date: LocalDate)

    protected fun isDateInRange(date: LocalDate): Boolean = dateRange == null || date in dateRange
}
