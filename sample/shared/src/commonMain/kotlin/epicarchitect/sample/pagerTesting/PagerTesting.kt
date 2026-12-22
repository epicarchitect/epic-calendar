package epicarchitect.sample.pagerTesting

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.calendar.compose.material3.EpicCalendarPager
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerDateRange
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.rangesTesting.testRanges
import kotlinx.datetime.TimeZoneContext

/**
 * Material 3 usage sample: the component works as-is, we only pass ranges.
 */
@Composable
fun PagerTesting(baseConfig: BaseCalendarConfig) {
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val calendarState = rememberBaseCalendarState()
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val state = rememberBaseCalendarPagerState(
        dateRange = remember(today) { defaultEpicCalendarPagerDateRange(today) },
        calendarState = calendarState,
    )

    TestingLayout(
        controls = {
            PagerStateControls(state)
            TestingSection(title = "CalendarConfig") {
                MonthCalendarConfigControls(
                    config = calendarConfig,
                    onConfigChange = { calendarConfig = it },
                    calendarState = calendarState,
                )
            }
        },
    ) {
        EpicCalendarPager(
            state = state,
            config = calendarConfig,
            ranges = BaseCalendarRanges(
                values = testRanges,
                color = MaterialTheme.colorScheme.primaryContainer,
            ),
        )
    }
}

@Preview
@Composable
private fun PagerTestingPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            PagerTesting(
                baseConfig = remember {
                    defaultBaseCalendarConfig().copy(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
