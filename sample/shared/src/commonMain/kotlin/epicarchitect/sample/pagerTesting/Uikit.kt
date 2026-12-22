package epicarchitect.sample.pagerTesting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.sample.Button
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.CalendarModeControls
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.yearMonth

private const val MonthsPerYear = 12

private val PreviewFocusedDate = LocalDate(year = 2026, month = Month.DECEMBER, day = 1)
private val PreviewDateRangeStart = LocalDate(year = 2026, month = Month.JANUARY, day = 1)
private val PreviewDateRangeEnd = LocalDate(year = 2026, month = Month.DECEMBER, day = 31)
private val PreviewDateRange = PreviewDateRangeStart..PreviewDateRangeEnd

@Composable
fun PagerStateControls(
    state: BaseCalendarPagerState,
    modifier: Modifier = Modifier,
) {
    val currentMonth = state.currentRange.start.yearMonth

    CalendarModeControls(
        modifier = modifier,
        state = state.calendarState,
    )

    TestingSection(
        title = "currentRange: ${currentMonth.year} ${currentMonth.month.name}",
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = {
                    state.scrollPages(-1)
                },
                text = "-1 month",
            )

            Button(
                onClick = {
                    state.scrollPages(1)
                },
                text = "+1 month",
            )

            Button(
                onClick = {
                    state.scrollPages(-MonthsPerYear)
                },
                text = "-1 year",
            )

            Button(
                onClick = {
                    state.scrollPages(MonthsPerYear)
                },
                text = "+1 year",
            )
        }
    }
}

@Preview
@Composable
private fun PagerStateControlsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            PagerStateControls(
                state = rememberBaseCalendarPagerState(
                    dateRange = PreviewDateRange,
                    calendarState = rememberBaseCalendarState(
                        initialFocusedDate = PreviewFocusedDate,
                    ),
                ),
            )
        }
    }
}
