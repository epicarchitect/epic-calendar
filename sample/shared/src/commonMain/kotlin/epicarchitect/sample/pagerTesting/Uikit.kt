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
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.sample.Button
import epicarchitect.sample.TestingSection
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth

private val PreviewMonth = YearMonth(year = 2026, month = Month.DECEMBER)
private val PreviewMonthRange = YearMonth(year = 2026, month = Month.JANUARY)..PreviewMonth

@Composable
fun PagerStateControls(
    state: BaseCalendarPagerState,
    modifier: Modifier = Modifier,
) {
    TestingSection(
        modifier = modifier,
        title = "currentMonth: " + state.currentMonth.year.toString() + " " + state.currentMonth.month.name,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = {
                    state.scrollMonths(-1)
                },
                text = "-1 month",
            )

            Button(
                onClick = {
                    state.scrollMonths(1)
                },
                text = "+1 month",
            )

            Button(
                onClick = {
                    state.scrollYears(-1)
                },
                text = "-1 year",
            )

            Button(
                onClick = {
                    state.scrollYears(1)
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
                    monthRange = PreviewMonthRange,
                    initialMonth = PreviewMonth,
                ),
            )
        }
    }
}
