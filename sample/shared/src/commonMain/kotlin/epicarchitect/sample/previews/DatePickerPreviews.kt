package epicarchitect.sample.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.SelectableDates
import epicarchitect.calendar.base.compose.datepicker.state.rememberMultipleDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberRangeDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberSingleDatePickerState
import epicarchitect.calendar.compose.material3.EpicCalendar
import epicarchitect.calendar.compose.material3.EpicCalendarSelection
import epicarchitect.calendar.compose.material3.EpicSelectionColors
import epicarchitect.calendar.compose.material3.EpicSelectionDefaults
import kotlinx.datetime.LocalDate

@Preview(
    name = "English",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
    locale = "en",
)
@Preview(
    name = "Russian",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
    locale = "ru",
)
@Composable
private fun EpicDatePickerSinglePreview() {
    PickerPreview(
        pickerState = rememberSingleDatePickerState(
            initialSelectedDate = LocalDate(year = 2026, month = 12, day = 15),
        ),
    )
}

@Preview(
    name = "Range selection",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerRangePreview() {
    PickerPreview(
        pickerState = rememberRangeDatePickerState(
            initialSelectedStartDate = LocalDate(year = 2026, month = 12, day = 8),
            initialSelectedEndDate = LocalDate(year = 2026, month = 12, day = 17),
        ),
    )
}

@Preview(
    name = "Multiple selection",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerMultiplePreview() {
    PickerPreview(
        pickerState = rememberMultipleDatePickerState(
            initialSelectedDates = listOf(
                LocalDate(year = 2026, month = 12, day = 3),
                LocalDate(year = 2026, month = 12, day = 10),
                LocalDate(year = 2026, month = 12, day = 21),
            ),
            maxSize = 3,
        ),
    )
}

@Preview(
    name = "Disabled past dates",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerDisabledDatesPreview() {
    PickerPreview(
        pickerState = rememberSingleDatePickerState(
            initialSelectedDate = LocalDate(year = 2026, month = 12, day = 22),
            initialSelectableDates = object : SelectableDates {
                override fun isSelectableDate(date: LocalDate): Boolean = date >= previewToday
            },
        ),
    )
}

@Preview(
    name = "Custom selection colors",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerCustomColorsPreview() {
    PickerPreview(
        pickerState = rememberRangeDatePickerState(
            initialSelectedStartDate = LocalDate(year = 2026, month = 12, day = 5),
            initialSelectedEndDate = LocalDate(year = 2026, month = 12, day = 19),
        ),
        selectionColors = EpicSelectionDefaults.colors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        ),
    )
}

@Composable
private fun PickerPreview(
    pickerState: BaseDatePickerState,
    calendarState: BaseCalendarState = rememberBaseCalendarState(
        dateRange = previewDateRange,
        initialFocusedDate = previewFocusedDate,
    ),
    selectionColors: EpicSelectionColors = EpicSelectionDefaults.colors(),
) {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = calendarState,
                    now = previewNow,
                    selection = EpicCalendarSelection.picker(
                        state = pickerState,
                        colors = selectionColors,
                    ),
                )
            }
        }
    }
}
