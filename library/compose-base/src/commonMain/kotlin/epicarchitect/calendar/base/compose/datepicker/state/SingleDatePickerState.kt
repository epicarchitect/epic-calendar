package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import epicarchitect.calendar.base.toLocalDateOrNull
import epicarchitect.calendar.base.toSaveableDate
import kotlinx.datetime.LocalDate

@Stable
class SingleDatePickerState(
    selectedDate: LocalDate?,
    selectableDates: SelectableDates,
) : BaseDatePickerState(selectableDates) {
    var selectedDate by mutableStateOf(selectedDate)

    override val selectionRanges by derivedStateOf {
        this.selectedDate?.let { listOf(it..it) }.orEmpty()
    }

    override fun toggleDateSelection(date: LocalDate) {
        if (!selectableDates.isSelectableDate(date)) return

        selectedDate = if (selectedDate == date) {
            null
        } else {
            date
        }
    }
}

@Composable
fun rememberSingleDatePickerState(
    initialSelectedDate: LocalDate? = null,
    initialSelectableDates: SelectableDates = SelectableDates.All,
): SingleDatePickerState = rememberSaveable(
    saver = singleDatePickerStateSaver(initialSelectableDates),
) {
    SingleDatePickerState(
        selectedDate = initialSelectedDate,
        selectableDates = initialSelectableDates,
    )
}

internal fun singleDatePickerStateSaver(selectableDates: SelectableDates): Saver<SingleDatePickerState, String> = Saver(
    save = { state -> state.selectedDate.toSaveableDate() },
    restore = { saved ->
        SingleDatePickerState(
            selectedDate = saved.toLocalDateOrNull(),
            selectableDates = selectableDates,
        )
    },
)
