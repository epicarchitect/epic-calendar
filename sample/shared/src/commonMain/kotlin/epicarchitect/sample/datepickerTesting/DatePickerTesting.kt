package epicarchitect.sample.datepickerTesting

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
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.calendar.compose.material3.EpicDatePicker
import epicarchitect.calendar.compose.material3.EpicDatePickerDefaults
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerDateRange
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.pagerTesting.PagerStateControls
import kotlinx.datetime.TimeZoneContext

/**
 * Material 3 usage sample: the date picker works as-is with Material theme colors.
 */
@Composable
fun DatePickerTesting(baseConfig: BaseCalendarConfig) {
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val state = rememberBaseDatePickerState()
    val calendarState = rememberBaseCalendarState()
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val pagerState = rememberBaseCalendarPagerState(
        dateRange = remember(today) { defaultEpicCalendarPagerDateRange(today) },
        calendarState = calendarState,
    )

    TestingLayout(
        controls = {
            PagerStateControls(pagerState)
            DatePickerStateControls(state)
            TestingSection(title = "CalendarConfig") {
                MonthCalendarConfigControls(
                    config = calendarConfig,
                    onConfigChange = { calendarConfig = it },
                    calendarState = calendarState,
                )
            }
        },
    ) {
        EpicDatePicker(
            state = state,
            calendarState = pagerState,
            config = calendarConfig,
            selectionColors = EpicDatePickerDefaults.colors(),
        )
    }
}

@Preview
@Composable
private fun DatePickerTestingPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            DatePickerTesting(
                baseConfig = remember {
                    defaultBaseCalendarConfig().copy(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
