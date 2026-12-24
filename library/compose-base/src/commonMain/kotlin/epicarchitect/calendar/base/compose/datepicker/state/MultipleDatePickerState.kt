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
import kotlinx.datetime.LocalDate

@Stable
class MultipleDatePickerState(
    selectedDates: List<LocalDate>,
    val maxSize: Int?,
    selectableDates: SelectableDates,
    dateRange: ClosedRange<LocalDate>?,
) : BaseDatePickerState(
    selectableDates = selectableDates,
    dateRange = dateRange,
) {
    constructor(
        selectedDates: List<LocalDate>,
        maxSize: Int?,
        selectableDates: SelectableDates,
    ) : this(
        selectedDates = selectedDates,
        maxSize = maxSize,
        selectableDates = selectableDates,
        dateRange = null,
    )
    private var _selectedDates by mutableStateOf<List<LocalDate>>(emptyList())

    var selectedDates: List<LocalDate>
        get() = _selectedDates
        set(value) {
            require(value.all(::isDateInRange)) {
                "selectedDates must be in dateRange"
            }
            require(value.all { selectableDates.isSelectableDate(it) }) {
                "selectedDates must be selectable"
            }
            require(value.distinct().size == value.size) {
                "selectedDates must not contain duplicates"
            }
            require(value == value.sorted()) {
                "selectedDates must be sorted"
            }
            _selectedDates = value.limitToMaxSize()
        }

    init {
        require(maxSize == null || maxSize >= 1) {
            "maxSize must be null or >= 1, but was $maxSize"
        }
        this.selectedDates = selectedDates
    }

    override val selectionRanges by derivedStateOf {
        this.selectedDates.map { it..it }
    }

    override fun isDateSelected(date: LocalDate): Boolean = date in selectedDates

    override fun toggleDateSelection(date: LocalDate) {
        selectedDates = when {
            date in selectedDates -> selectedDates - date
            isDateSelectable(date) -> (selectedDates + date).sorted()
            else -> selectedDates
        }
    }

    override fun onSelectableDatesChanged() {
        _selectedDates = _selectedDates.filter { selectableDates.isSelectableDate(it) }
    }

    override fun onDateRangeChanged() {
        _selectedDates = _selectedDates.filter(::isDateInRange)
    }

    private fun List<LocalDate>.limitToMaxSize(): List<LocalDate> = if (maxSize == null) this else takeLast(maxSize)
}

@Composable
fun rememberMultipleDatePickerState(
    initialSelectedDates: List<LocalDate> = emptyList(),
    maxSize: Int? = null,
    initialSelectableDates: SelectableDates = SelectableDates.All,
    dateRange: ClosedRange<LocalDate>? = null,
): MultipleDatePickerState {
    val state = rememberSaveable(
        saver = multipleDatePickerStateSaver(
            maxSize = maxSize,
            selectableDates = initialSelectableDates,
            dateRange = dateRange,
        ),
    ) {
        MultipleDatePickerState(
            selectedDates = initialSelectedDates,
            maxSize = maxSize,
            selectableDates = initialSelectableDates,
            dateRange = dateRange,
        )
    }
    SideEffect(dateRange) {
        state.dateRange = dateRange
    }
    return state
}

internal fun multipleDatePickerStateSaver(
    maxSize: Int?,
    selectableDates: SelectableDates,
    dateRange: ClosedRange<LocalDate>?,
): Saver<MultipleDatePickerState, String> = Saver(
    save = { state -> state.selectedDates.joinToString(separator = MultipleDatesSeparator) },
    restore = { saved ->
        val dates = if (saved.isEmpty()) {
            emptyList()
        } else {
            saved.split(MultipleDatesSeparator).mapNotNull { it.toLocalDateOrNull() }
        }
        val validDates = dates
            .filter { date ->
                (dateRange == null || date in dateRange) &&
                    selectableDates.isSelectableDate(date)
            }
            .distinct()
            .sorted()
            .let { if (maxSize == null) it else it.takeLast(maxSize) }
        MultipleDatePickerState(
            selectedDates = validDates,
            maxSize = maxSize,
            selectableDates = selectableDates,
            dateRange = dateRange,
        )
    },
)

private const val MultipleDatesSeparator = ","
