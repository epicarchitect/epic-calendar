package epicarchitect.calendar.base.compose.datepicker.state

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDate

@Stable
class MultipleDatePickerState(
    selectedDates: List<LocalDate>,
    val maxSize: Int?,
    selectableDates: SelectableDates,
) : BaseDatePickerState(selectableDates) {
    init {
        require(maxSize == null || maxSize >= 1) {
            "maxSize must be null or >= 1, but was $maxSize"
        }
    }

    private var _selectedDates by mutableStateOf(selectedDates.limitToMaxSize())

    var selectedDates: List<LocalDate>
        get() = _selectedDates
        set(value) {
            _selectedDates = value.limitToMaxSize()
        }

    override val selectionRanges by derivedStateOf {
        this.selectedDates.map { it..it }
    }

    override fun toggleDateSelection(date: LocalDate) {
        if (!selectableDates.isSelectableDate(date)) return

        selectedDates = if (date in selectedDates) {
            selectedDates - date
        } else {
            selectedDates + date
        }
    }

    private fun List<LocalDate>.limitToMaxSize(): List<LocalDate> = if (maxSize == null) this else takeLast(maxSize)
}

@Composable
fun rememberMultipleDatePickerState(
    initialSelectedDates: List<LocalDate> = emptyList(),
    maxSize: Int? = null,
    initialSelectableDates: SelectableDates = SelectableDates.All,
): MultipleDatePickerState = rememberSaveable(
    saver = multipleDatePickerStateSaver(
        maxSize = maxSize,
        selectableDates = initialSelectableDates,
    ),
) {
    MultipleDatePickerState(
        selectedDates = initialSelectedDates,
        maxSize = maxSize,
        selectableDates = initialSelectableDates,
    )
}

internal fun multipleDatePickerStateSaver(
    maxSize: Int?,
    selectableDates: SelectableDates,
): Saver<MultipleDatePickerState, String> = Saver(
    save = { state -> state.selectedDates.joinToString(separator = MultipleDatesSeparator) },
    restore = { saved ->
        MultipleDatePickerState(
            selectedDates = if (saved.isEmpty()) {
                emptyList()
            } else {
                saved.split(MultipleDatesSeparator).map { LocalDate.parse(it) }
            },
            maxSize = maxSize,
            selectableDates = selectableDates,
        )
    },
)

private const val MultipleDatesSeparator = ","
