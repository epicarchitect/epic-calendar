package epicarchitect.sample.datepickerTesting

import androidx.compose.runtime.Composable
import epicarchitect.calendar.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.calendar.compose.material3.EpicDatePicker
import epicarchitect.calendar.compose.material3.EpicDatePickerDefaults
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.rememberMutableBaseMonthCalendarConfig
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.pagerTesting.PagerStateControls

/**
 * Material 3 usage sample: the date picker works as-is with Material theme colors.
 */
@Composable
fun DatePickerTesting(baseConfig: BaseMonthCalendarConfig) {
    val monthConfig = rememberMutableBaseMonthCalendarConfig(base = baseConfig)
    val state = rememberBaseDatePickerState()

    TestingLayout(
        controls = {
            PagerStateControls(state.pagerState)
            DatePickerStateControls(state)
            TestingSection(title = "MonthCalendarConfig") {
                MonthCalendarConfigControls(monthConfig)
            }
        }
    ) {
        EpicDatePicker(
            state = state,
            monthConfig = monthConfig,
            selectionColors = EpicDatePickerDefaults.colors()
        )
    }
}
