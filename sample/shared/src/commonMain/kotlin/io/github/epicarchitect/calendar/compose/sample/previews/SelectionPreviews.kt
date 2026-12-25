package io.github.epicarchitect.calendar.compose.sample.previews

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
import io.github.epicarchitect.calendar.compose.base.BaseCalendarState
import io.github.epicarchitect.calendar.compose.base.BaseDatePickerState
import io.github.epicarchitect.calendar.compose.base.SelectableDates
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.base.rememberMultipleDatePickerState
import io.github.epicarchitect.calendar.compose.base.rememberRangeDatePickerState
import io.github.epicarchitect.calendar.compose.base.rememberSingleDatePickerState
import io.github.epicarchitect.calendar.compose.material3.Calendar
import io.github.epicarchitect.calendar.compose.material3.SelectionColors
import io.github.epicarchitect.calendar.compose.material3.SelectionDefaults
import kotlinx.datetime.LocalDate

@Preview(
    name = "English",
    group = "Selection",
    widthDp = 360,
    heightDp = 480,
    locale = "en",
)
@Preview(
    name = "Russian",
    group = "Selection",
    widthDp = 360,
    heightDp = 480,
    locale = "ru",
)
@Composable
private fun SelectionSinglePreview() {
    PickerPreview(
        pickerState = rememberSingleDatePickerState(
            initialSelectedDate = LocalDate(year = 2026, month = 12, day = 15),
        ),
    )
}

@Preview(
    name = "Range selection",
    group = "Selection",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun SelectionRangePreview() {
    PickerPreview(
        pickerState = rememberRangeDatePickerState(
            initialSelectedStartDate = LocalDate(year = 2026, month = 12, day = 8),
            initialSelectedEndDate = LocalDate(year = 2026, month = 12, day = 17),
        ),
    )
}

@Preview(
    name = "Multiple selection",
    group = "Selection",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun SelectionMultiplePreview() {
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
    group = "Selection",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun SelectionDisabledDatesPreview() {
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
    group = "Selection",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun SelectionCustomColorsPreview() {
    PickerPreview(
        pickerState = rememberRangeDatePickerState(
            initialSelectedStartDate = LocalDate(year = 2026, month = 12, day = 5),
            initialSelectedEndDate = LocalDate(year = 2026, month = 12, day = 19),
        ),
        selectionColors = SelectionDefaults.colors(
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
    selectionColors: SelectionColors = SelectionDefaults.colors(),
) {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Calendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = calendarState,
                    selection = pickerState,
                    selectionColors = selectionColors,
                )
            }
        }
    }
}
