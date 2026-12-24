package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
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
    dateRange: ClosedRange<LocalDate>?,
) : BaseDatePickerState(
    selectableDates = selectableDates,
    dateRange = dateRange,
) {
    constructor(
        selectedDate: LocalDate?,
        selectableDates: SelectableDates,
    ) : this(
        selectedDate = selectedDate,
        selectableDates = selectableDates,
        dateRange = null,
    )
    private var _selectedDate by mutableStateOf<LocalDate?>(null)

    var selectedDate: LocalDate?
        get() = _selectedDate
        set(value) {
            require(value == null || isDateInRange(value)) {
                "selectedDate must be in dateRange"
            }
            require(value == null || selectableDates.isSelectableDate(value)) {
                "selectedDate must be selectable"
            }
            _selectedDate = value
        }

    init {
        this.selectedDate = selectedDate
    }

    override val selectionRanges by derivedStateOf {
        this.selectedDate?.let { listOf(it..it) }.orEmpty()
    }

    override fun isDateSelected(date: LocalDate): Boolean = selectedDate == date

    override fun toggleDateSelection(date: LocalDate) {
        if (selectedDate == date) {
            selectedDate = null
        } else if (isDateSelectable(date)) {
            selectedDate = date
        }
    }

    override fun onSelectableDatesChanged() {
        if (selectedDate?.let { !selectableDates.isSelectableDate(it) } == true) {
            _selectedDate = null
        }
    }

    override fun onDateRangeChanged() {
        if (selectedDate?.let { !isDateInRange(it) } == true) {
            _selectedDate = null
        }
    }
}

@Composable
fun rememberSingleDatePickerState(
    initialSelectedDate: LocalDate? = null,
    initialSelectableDates: SelectableDates = SelectableDates.All,
    dateRange: ClosedRange<LocalDate>? = null,
): SingleDatePickerState {
    val state = rememberSaveable(
        saver = singleDatePickerStateSaver(
            selectableDates = initialSelectableDates,
            dateRange = dateRange,
        ),
    ) {
        SingleDatePickerState(
            selectedDate = initialSelectedDate,
            selectableDates = initialSelectableDates,
            dateRange = dateRange,
        )
    }
    SideEffect(dateRange) {
        state.dateRange = dateRange
    }
    return state
}

internal fun singleDatePickerStateSaver(
    selectableDates: SelectableDates,
    dateRange: ClosedRange<LocalDate>?,
): Saver<SingleDatePickerState, String> = Saver(
    save = { state -> state.selectedDate.toSaveableDate() },
    restore = { saved ->
        val date = saved.toLocalDateOrNull()?.takeIf { date ->
            (dateRange == null || date in dateRange) &&
                selectableDates.isSelectableDate(date)
        }
        SingleDatePickerState(
            selectedDate = date,
            selectableDates = selectableDates,
            dateRange = dateRange,
        )
    },
)
