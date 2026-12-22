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
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.SelectableDates
import epicarchitect.calendar.base.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.compose.material3.EpicDatePicker
import epicarchitect.calendar.compose.material3.EpicDatePickerDefaults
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
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        initialSelectedDates = listOf(LocalDate(year = 2026, month = 12, day = 15)),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Single,
                    ),
                    calendarState = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                )
            }
        }
    }
}

@Preview(
    name = "Range selection",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerRangePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        initialSelectedDates = listOf(
                            LocalDate(year = 2026, month = 12, day = 8),
                            LocalDate(year = 2026, month = 12, day = 17),
                        ),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Range,
                    ),
                    calendarState = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                )
            }
        }
    }
}

@Preview(
    name = "Multiple selection",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerMultiplePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        initialSelectedDates = listOf(
                            LocalDate(year = 2026, month = 12, day = 3),
                            LocalDate(year = 2026, month = 12, day = 10),
                            LocalDate(year = 2026, month = 12, day = 21),
                        ),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Multiple(
                            maxSize = 3,
                        ),
                    ),
                    calendarState = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                )
            }
        }
    }
}

@Preview(
    name = "Disabled past dates",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerDisabledDatesPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        initialSelectedDates = listOf(LocalDate(year = 2026, month = 12, day = 22)),
                        initialSelectableDates = object : SelectableDates {
                            override fun isSelectableDate(date: LocalDate): Boolean = date >= previewToday
                        },
                    ),
                    calendarState = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                )
            }
        }
    }
}

@Preview(
    name = "Custom selection colors",
    group = "Date picker",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicDatePickerCustomColorsPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicDatePicker(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseDatePickerState(
                        initialSelectedDates = listOf(
                            LocalDate(year = 2026, month = 12, day = 5),
                            LocalDate(year = 2026, month = 12, day = 19),
                        ),
                        initialSelectionMode = BaseDatePickerState.SelectionMode.Range,
                    ),
                    calendarState = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                    selectionColors = EpicDatePickerDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                )
            }
        }
    }
}
