package epicarchitect.sample.pagerTesting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import epicarchitect.calendar.base.defaultBaseCalendarDateRange
import epicarchitect.calendar.base.defaultBaseCalendarZoom
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.calendar.compose.material3.EpicCalendar
import epicarchitect.calendar.compose.material3.EpicCalendarZoomSwitcher
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.rangesTesting.testRanges
import kotlinx.datetime.TimeZoneContext

/**
 * Material 3 usage sample: the component works as-is, we only pass ranges.
 */
@Composable
fun PagerTesting(
    baseConfig: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val state = rememberBaseCalendarState(
        dateRange = remember(today) { defaultBaseCalendarDateRange(today) },
        initialFocusedDate = today,
    )
    val zoom = remember { defaultBaseCalendarZoom() }
    val rangeColor = MaterialTheme.colorScheme.primaryContainer

    TestingLayout(
        title = "Pager",
        onBack = onBack,
        modifier = modifier,
        controls = {
            PagerStateControls(state)
            MonthCalendarConfigControls(
                config = calendarConfig,
                onConfigChange = { calendarConfig = it },
                calendarState = state,
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            EpicCalendarZoomSwitcher(
                state = state,
                zoom = zoom,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            EpicCalendar(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = state,
                zoom = zoom,
                config = calendarConfig,
                ranges = { dateRange ->
                    listOf(
                        BaseCalendarRanges(
                            values = testRanges.filter { range ->
                                range.start <= dateRange.endInclusive && range.endInclusive >= dateRange.start
                            },
                            color = rangeColor,
                        ),
                    )
                },
            )
        }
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
