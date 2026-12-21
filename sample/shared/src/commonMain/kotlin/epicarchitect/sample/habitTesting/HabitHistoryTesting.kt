package epicarchitect.sample.habitTesting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.pager.state.BaseCalendarPagerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.calendar.compose.material3.EpicCalendarPager
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerMonthRange
import epicarchitect.sample.Button
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.pagerTesting.PagerStateControls
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private const val AdjacentMonthAlpha = 0.5f
private const val HistoryDaysBack = 90
private const val HistoryRangeLimit = 120
private const val HistoryRangeStep = 3
private const val HistoryPairOffset = 2

/**
 * Real-world usage sample: habit history is shown as ranges of completed dates.
 */
@Composable
fun HabitHistoryTesting(baseConfig: BaseMonthCalendarConfig) {
    var monthConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val state = rememberBaseCalendarPagerState(
        monthRange = remember { defaultEpicCalendarPagerMonthRange() },
        monthConfig = monthConfig,
    )
    val historyRanges = remember { habitHistoryRanges(todayBySystem()) }
    val highlightedDates = remember(historyRanges) {
        highlightedDatesOf(historyRanges)
    }

    TestingLayout(
        controls = {
            PagerStateControls(state)
            TestingSection(title = "MonthCalendarConfig") {
                MonthCalendarConfigControls(
                    config = monthConfig,
                    onConfigChange = { monthConfig = it },
                )
            }
        },
    ) {
        HabitHistoryContent(
            state = state,
            historyRanges = historyRanges,
            highlightedDates = highlightedDates,
        )
    }
}

@Composable
private fun HabitHistoryContent(
    state: BaseCalendarPagerState,
    historyRanges: List<ClosedRange<LocalDate>>,
    highlightedDates: Set<LocalDate>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { state.scrollMonths(-1) },
                text = "<",
            )
            Text(
                text = "${state.currentMonth.year} ${state.currentMonth.month.name}",
                style = MaterialTheme.typography.titleMedium,
            )
            Button(
                onClick = { state.scrollMonths(1) },
                text = ">",
            )
        }

        EpicCalendarPager(
            state = state,
            ranges = historyRanges,
            rangeColor = MaterialTheme.colorScheme.primaryContainer,
            dayContent = { cell ->
                Text(
                    modifier = Modifier.alpha(
                        if (cell.isInCurrentMonth) 1.0f else AdjacentMonthAlpha,
                    ),
                    text = cell.date.day.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (cell.date in highlightedDates) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            },
        )
    }
}

private fun habitHistoryRanges(today: LocalDate): List<ClosedRange<LocalDate>> {
    val firstDate = today.minus(value = HistoryDaysBack, unit = DateTimeUnit.DAY)
    return (0..HistoryRangeLimit step HistoryRangeStep).map { offset ->
        val start = firstDate.plus(value = offset, unit = DateTimeUnit.DAY)
        if (offset % HistoryPairOffset == 0) {
            start..start
        } else {
            start..start.plus(value = 1, unit = DateTimeUnit.DAY)
        }
    }
}

private fun highlightedDatesOf(ranges: List<ClosedRange<LocalDate>>): Set<LocalDate> = buildSet {
    ranges.forEach { range ->
        var date = range.start
        while (date <= range.endInclusive) {
            add(date)
            date = date.plus(value = 1, unit = DateTimeUnit.DAY)
        }
    }
}

@Preview(
    name = "Habit history calendar",
    group = "Habit",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun HabitHistoryCalendarPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val state = rememberBaseCalendarPagerState(
                monthRange = remember { defaultEpicCalendarPagerMonthRange() },
                initialMonth = remember { YearMonth(year = 2026, month = Month.DECEMBER) },
            )
            val ranges = remember {
                habitHistoryRanges(LocalDate(year = 2026, month = 12, day = 20))
            }

            HabitHistoryContent(
                state = state,
                historyRanges = ranges,
                highlightedDates = remember(ranges) { highlightedDatesOf(ranges) },
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}

@Preview(
    name = "Habit history screen",
    group = "Habit",
    widthDp = 360,
    heightDp = 720,
)
@Composable
private fun HabitHistoryTestingPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            HabitHistoryTesting(
                baseConfig = remember {
                    defaultBaseMonthCalendarConfig().copy(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
