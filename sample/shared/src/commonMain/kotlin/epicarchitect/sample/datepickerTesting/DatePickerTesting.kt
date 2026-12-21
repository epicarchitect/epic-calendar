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
import epicarchitect.calendar.base.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.compose.material3.EpicDatePicker
import epicarchitect.calendar.compose.material3.EpicDatePickerDefaults
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerMonthRange
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.pagerTesting.PagerStateControls

/**
 * Material 3 usage sample: the date picker works as-is with Material theme colors.
 */
@Composable
fun DatePickerTesting(baseConfig: BaseMonthCalendarConfig) {
    var monthConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val state = rememberBaseDatePickerState(
        monthRange = remember { defaultEpicCalendarPagerMonthRange() },
        monthConfig = monthConfig,
    )

    TestingLayout(
        controls = {
            PagerStateControls(state.pagerState)
            DatePickerStateControls(state)
            TestingSection(title = "MonthCalendarConfig") {
                MonthCalendarConfigControls(
                    config = monthConfig,
                    onConfigChange = { monthConfig = it },
                )
            }
        },
    ) {
        EpicDatePicker(
            state = state,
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
                    defaultBaseMonthCalendarConfig().copy(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
