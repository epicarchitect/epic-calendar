package io.github.epicarchitect.calendar.compose.sample.calendarTesting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendarState
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.sample.Button
import io.github.epicarchitect.calendar.compose.sample.baseTesting.CalendarModeControls
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.yearMonth

private const val MonthsPerYear = 12

private val PreviewFocusedDate = LocalDate(year = 2026, month = Month.DECEMBER, day = 1)
private val PreviewDateRangeStart = LocalDate(year = 2026, month = Month.JANUARY, day = 1)
private val PreviewDateRangeEnd = LocalDate(year = 2026, month = Month.DECEMBER, day = 31)
private val PreviewDateRange = PreviewDateRangeStart..PreviewDateRangeEnd

@Composable
fun CalendarStateControls(
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
) {
    val currentMonth = state.currentRange.start.yearMonth

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CalendarModeControls(state = state)

        Text(
            text = "currentRange: ${currentMonth.year} ${currentMonth.month.name}",
            style = MaterialTheme.typography.labelMedium,
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { state.scrollPages(-1) },
            text = "-1 month",
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { state.scrollPages(1) },
            text = "+1 month",
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { state.scrollPages(-MonthsPerYear) },
            text = "-1 year",
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { state.scrollPages(MonthsPerYear) },
            text = "+1 year",
        )
    }
}

@Preview
@Composable
private fun CalendarStateControlsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            CalendarStateControls(
                state = rememberBaseCalendarState(
                    dateRange = PreviewDateRange,
                    initialFocusedDate = PreviewFocusedDate,
                ),
            )
        }
    }
}
