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
import epicarchitect.calendar.base.defaultBaseCalendarDateRange
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.calendar.compose.material3.EpicCalendar
import epicarchitect.calendar.compose.material3.EpicCalendarSelection
import epicarchitect.calendar.compose.material3.EpicSelectionDefaults
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.pagerTesting.PagerStateControls
import kotlinx.datetime.TimeZoneContext

/**
 * Material 3 usage sample: the date picker works as-is with Material theme colors.
 */
@Composable
fun DatePickerTesting(
    baseConfig: BaseCalendarConfig,
    onBack: () -> Unit = {},
) {
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    var pickerVariant by remember { mutableStateOf(DatePickerVariant.Single) }
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val dateRange = remember(today) { defaultBaseCalendarDateRange(today) }
    val singleState = rememberSingleDatePickerState(dateRange = dateRange)
    val multipleState = rememberMultipleDatePickerState(
        maxSize = 3,
        dateRange = dateRange,
    )
    val rangeState = rememberRangeDatePickerState(dateRange = dateRange)
    val pickerState: BaseDatePickerState = when (pickerVariant) {
        DatePickerVariant.Single -> singleState
        DatePickerVariant.Multiple -> multipleState
        DatePickerVariant.Range -> rangeState
    }
    val calendarState = rememberBaseCalendarState(
        dateRange = dateRange,
        initialFocusedDate = today,
    )

    TestingLayout(
        title = "Picker",
        onBack = onBack,
        controls = {
            PagerStateControls(calendarState)
            DatePickerStateControls(
                selected = pickerVariant,
                onSelectedChange = { pickerVariant = it },
            )
            MonthCalendarConfigControls(
                config = calendarConfig,
                onConfigChange = { calendarConfig = it },
                calendarState = calendarState,
            )
        },
    ) {
        EpicCalendar(
            state = calendarState,
            config = calendarConfig,
            selection = EpicCalendarSelection.picker(
                state = pickerState,
                colors = EpicSelectionDefaults.colors(),
            ),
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
