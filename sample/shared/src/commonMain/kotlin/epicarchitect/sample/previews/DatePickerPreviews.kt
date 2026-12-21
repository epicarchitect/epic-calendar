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
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.SelectableDates
import epicarchitect.calendar.base.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.calendar.compose.material3.EpicDatePicker
import epicarchitect.calendar.compose.material3.EpicDatePickerDefaults
import kotlinx.datetime.LocalDate

@Preview(
    name = "English",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
    locale = "en"
)
@Preview(
    name = "Russian",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
    locale = "ru"
)
@Composable
fun EpicDatePickerSinglePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                        initialSelectedDates = listOf(LocalDate(2026, 12, 15)),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Single
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Range selection",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480
)
@Composable
fun EpicDatePickerRangePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                        initialSelectedDates = listOf(
                            LocalDate(2026, 12, 8),
                            LocalDate(2026, 12, 17)
                        ),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Range
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Multiple selection",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480
)
@Composable
fun EpicDatePickerMultiplePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                        initialSelectedDates = listOf(
                            LocalDate(2026, 12, 3),
                            LocalDate(2026, 12, 10),
                            LocalDate(2026, 12, 21)
                        ),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Multiple(
                            maxSize = 3
                        )
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Disabled past dates",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480
)
@Composable
fun EpicDatePickerDisabledDatesPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                        initialSelectedDates = listOf(LocalDate(2026, 12, 22)),
                        initialSelectableDates = object : SelectableDates {
                            override fun isSelectableDate(date: LocalDate): Boolean =
                                date >= previewToday
                        }
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Custom selection colors",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480
)
@Composable
fun EpicDatePickerCustomColorsPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                        initialSelectedDates = listOf(
                            LocalDate(2026, 12, 5),
                            LocalDate(2026, 12, 19)
                        ),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Range
                    ),
                    selectionColors = EpicDatePickerDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary
                    )
                )
            }
        }
    }
}
