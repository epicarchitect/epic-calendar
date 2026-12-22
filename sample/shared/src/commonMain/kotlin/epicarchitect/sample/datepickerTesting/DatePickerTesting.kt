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
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberMultipleDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberRangeDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberSingleDatePickerState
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
    var pickerVariant by remember { mutableStateOf(DatePickerVariant.Single) }
    val singleState = rememberSingleDatePickerState()
    val multipleState = rememberMultipleDatePickerState(maxSize = 3)
    val rangeState = rememberRangeDatePickerState()
    val state: BaseDatePickerState = when (pickerVariant) {
        DatePickerVariant.Single -> singleState
        DatePickerVariant.Multiple -> multipleState
        DatePickerVariant.Range -> rangeState
    }
    val calendarState = rememberBaseCalendarState()
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val pagerState = rememberBaseCalendarPagerState(
        dateRange = remember(today) { defaultEpicCalendarPagerDateRange(today) },
        calendarState = calendarState,
    )

    TestingLayout(
        controls = {
            PagerStateControls(pagerState)
            DatePickerStateControls(
                selected = pickerVariant,
                onSelectedChange = { pickerVariant = it },
            )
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
