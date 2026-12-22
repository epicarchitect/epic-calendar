package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDate

@Stable
abstract class BaseDatePickerState(
    selectableDates: SelectableDates,
) {
    var selectableDates by mutableStateOf(selectableDates)

    abstract val selectionRanges: List<ClosedRange<LocalDate>>

    abstract fun toggleDateSelection(date: LocalDate)
}
