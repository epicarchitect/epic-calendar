package io.github.epicarchitect.calendar.compose.sample.calendarTesting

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
import io.github.epicarchitect.calendar.compose.base.BaseCalendarConfig
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.base.todayBySystem
import io.github.epicarchitect.calendar.compose.material3.Calendar
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.material3.CalendarRanges
import io.github.epicarchitect.calendar.compose.sample.CalendarZoomSwitcher
import io.github.epicarchitect.calendar.compose.sample.Switch
import io.github.epicarchitect.calendar.compose.sample.TestingLayout
import io.github.epicarchitect.calendar.compose.sample.baseTesting.MonthCalendarConfigControls
import io.github.epicarchitect.calendar.compose.sample.rangesTesting.testRanges
import kotlinx.datetime.TimeZoneContext

/**
 * Material 3 usage sample: the component works as-is, we only pass ranges.
 */
@Composable
fun CalendarTesting(
    baseConfig: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val zoom = remember { CalendarDefaults.zoom() }
    var zoomEnabled by remember { mutableStateOf(true) }
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val ranges = remember(today) { testRanges(today) }
    val state = rememberBaseCalendarState(
        dateRange = remember(today) { CalendarDefaults.dateRange(today) },
        initialFocusedDate = today,
    )
    val config = remember(calendarConfig, zoom, zoomEnabled) {
        calendarConfig.copy(zoom = zoom.takeIf { zoomEnabled })
    }
    val rangeColor = MaterialTheme.colorScheme.primaryContainer

    TestingLayout(
        title = "Calendar",
        onBack = onBack,
        modifier = modifier,
        controls = {
            CalendarStateControls(state)
            Switch(
                onChange = { zoomEnabled = it },
                checked = zoomEnabled,
                text = "zoom",
            )
            MonthCalendarConfigControls(
                config = calendarConfig,
                onConfigChange = { calendarConfig = it },
                calendarState = state,
            )
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CalendarZoomSwitcher(
                state = state,
                zoom = zoom,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Calendar(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = state,
                config = config,
                ranges = { dateRange ->
                    listOf(
                        CalendarRanges(
                            values = ranges.filter { range ->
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
private fun CalendarTestingPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            CalendarTesting(
                baseConfig = remember {
                    CalendarDefaults.config(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
