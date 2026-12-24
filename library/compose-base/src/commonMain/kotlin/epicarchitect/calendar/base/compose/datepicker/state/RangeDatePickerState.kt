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
class RangeDatePickerState(
    selectedStartDate: LocalDate?,
    selectedEndDate: LocalDate?,
    selectableDates: SelectableDates,
    dateRange: ClosedRange<LocalDate>?,
) : BaseDatePickerState(
    selectableDates = selectableDates,
    dateRange = dateRange,
) {
    constructor(
        selectedStartDate: LocalDate?,
        selectedEndDate: LocalDate?,
        selectableDates: SelectableDates,
    ) : this(
        selectedStartDate = selectedStartDate,
        selectedEndDate = selectedEndDate,
        selectableDates = selectableDates,
        dateRange = null,
    )
    private var _selectedStartDate by mutableStateOf<LocalDate?>(null)
    private var _selectedEndDate by mutableStateOf<LocalDate?>(null)

    val selectedStartDate: LocalDate?
        get() = _selectedStartDate

    val selectedEndDate: LocalDate?
        get() = _selectedEndDate

    init {
        setSelection(
            startDate = selectedStartDate,
            endDate = selectedEndDate,
        )
    }

    override val selectionRanges by derivedStateOf {
        val start = this.selectedStartDate
        if (start == null) {
            emptyList()
        } else {
            listOf(start..(this.selectedEndDate ?: start))
        }
    }

    override fun isDateSelected(date: LocalDate): Boolean {
        val start = selectedStartDate ?: return false
        val end = selectedEndDate ?: start
        return date in start..end
    }

    override fun toggleDateSelection(date: LocalDate) {
        val isSelected = date == selectedStartDate || date == selectedEndDate
        if (!isSelected && !isDateSelectable(date)) return
        val isSingleDaySelection = selectedEndDate == null || selectedEndDate == selectedStartDate

        when {
            selectedStartDate == null -> setSelection(
                startDate = date,
                endDate = null,
            )

            isSingleDaySelection && selectedStartDate == date -> setSelection(
                startDate = null,
                endDate = null,
            )

            selectedEndDate == null -> {
                val start = selectedStartDate!!
                if (date < start) {
                    setSelection(
                        startDate = date,
                        endDate = start,
                    )
                } else {
                    setSelection(
                        startDate = start,
                        endDate = date,
                    )
                }
            }

            selectedStartDate == date -> setSelection(
                startDate = selectedEndDate,
                endDate = null,
            )

            selectedEndDate == date -> setSelection(
                startDate = selectedStartDate,
                endDate = null,
            )

            else -> setSelection(
                startDate = date,
                endDate = null,
            )
        }
    }

    fun setSelection(
        startDate: LocalDate?,
        endDate: LocalDate?,
    ) {
        require(startDate != null || endDate == null) {
            "endDate cannot be set without startDate"
        }
        require(startDate == null || endDate == null || startDate <= endDate) {
            "startDate must be <= endDate"
        }
        require(startDate == null || isDateInRange(startDate)) {
            "startDate must be in dateRange"
        }
        require(endDate == null || isDateInRange(endDate)) {
            "endDate must be in dateRange"
        }
        require(startDate == null || selectableDates.isSelectableDate(startDate)) {
            "startDate must be selectable"
        }
        require(endDate == null || selectableDates.isSelectableDate(endDate)) {
            "endDate must be selectable"
        }

        _selectedStartDate = startDate
        _selectedEndDate = endDate
    }

    override fun onSelectableDatesChanged() = revalidateSelection { selectableDates.isSelectableDate(it) }

    override fun onDateRangeChanged() = revalidateSelection(::isDateInRange)

    private fun revalidateSelection(isValid: (LocalDate) -> Boolean) {
        val start = _selectedStartDate
        if (start != null && !isValid(start)) {
            _selectedStartDate = null
            _selectedEndDate = null
        } else if (_selectedEndDate?.let { !isValid(it) } == true) {
            _selectedEndDate = null
        }
    }
}

@Composable
fun rememberRangeDatePickerState(
    initialSelectedStartDate: LocalDate? = null,
    initialSelectedEndDate: LocalDate? = null,
    initialSelectableDates: SelectableDates = SelectableDates.All,
    dateRange: ClosedRange<LocalDate>? = null,
): RangeDatePickerState {
    val state = rememberSaveable(
        saver = rangeDatePickerStateSaver(
            selectableDates = initialSelectableDates,
            dateRange = dateRange,
        ),
    ) {
        RangeDatePickerState(
            selectedStartDate = initialSelectedStartDate,
            selectedEndDate = initialSelectedEndDate,
            selectableDates = initialSelectableDates,
            dateRange = dateRange,
        )
    }
    SideEffect(dateRange) {
        state.dateRange = dateRange
    }
    return state
}

internal fun rangeDatePickerStateSaver(
    selectableDates: SelectableDates,
    dateRange: ClosedRange<LocalDate>?,
): Saver<RangeDatePickerState, String> = Saver(
    save = { state ->
        "${state.selectedStartDate.toSaveableDate()}$RangeDatesSeparator${state.selectedEndDate.toSaveableDate()}"
    },
    restore = { saved ->
        val dates = saved.split(RangeDatesSeparator)
        val start = dates.getOrNull(0)?.toLocalDateOrNull()?.takeIf { date ->
            (dateRange == null || date in dateRange) &&
                selectableDates.isSelectableDate(date)
        }
        val end = dates.getOrNull(1)?.toLocalDateOrNull()?.takeIf { date ->
            start != null &&
                date >= start &&
                (dateRange == null || date in dateRange) &&
                selectableDates.isSelectableDate(date)
        }

        RangeDatePickerState(
            selectedStartDate = start,
            selectedEndDate = end,
            selectableDates = selectableDates,
            dateRange = dateRange,
        )
    },
)

private const val RangeDatesSeparator = "|"
