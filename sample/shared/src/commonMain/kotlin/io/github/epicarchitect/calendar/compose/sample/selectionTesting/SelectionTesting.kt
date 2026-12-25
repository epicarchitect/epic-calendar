package io.github.epicarchitect.calendar.compose.sample.selectionTesting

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
import io.github.epicarchitect.calendar.compose.base.BaseCalendarConfig
import io.github.epicarchitect.calendar.compose.base.BaseDatePickerState
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.base.rememberMultipleDatePickerState
import io.github.epicarchitect.calendar.compose.base.rememberRangeDatePickerState
import io.github.epicarchitect.calendar.compose.base.rememberSingleDatePickerState
import io.github.epicarchitect.calendar.compose.base.todayBySystem
import io.github.epicarchitect.calendar.compose.material3.Calendar
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.material3.SelectionDefaults
import io.github.epicarchitect.calendar.compose.sample.Switch
import io.github.epicarchitect.calendar.compose.sample.TestingLayout
import io.github.epicarchitect.calendar.compose.sample.baseTesting.MonthCalendarConfigControls
import io.github.epicarchitect.calendar.compose.sample.calendarTesting.CalendarStateControls
import kotlinx.datetime.TimeZoneContext

/**
 * Material 3 usage sample: the date picker works as-is with Material theme colors.
 */
@Composable
fun SelectionTesting(
    baseConfig: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val zoom = remember { CalendarDefaults.zoom() }
    var zoomEnabled by remember { mutableStateOf(true) }
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    var pickerVariant by remember { mutableStateOf(SelectionVariant.Single) }
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val dateRange = remember(today) { CalendarDefaults.dateRange(today) }
    val singleState = rememberSingleDatePickerState(dateRange = dateRange)
    val multipleState = rememberMultipleDatePickerState(
        maxSize = 3,
        dateRange = dateRange,
    )
    val rangeState = rememberRangeDatePickerState(dateRange = dateRange)
    val pickerState: BaseDatePickerState = when (pickerVariant) {
        SelectionVariant.Single -> singleState
        SelectionVariant.Multiple -> multipleState
        SelectionVariant.Range -> rangeState
    }
    val calendarState = rememberBaseCalendarState(
        dateRange = dateRange,
        initialFocusedDate = today,
    )
    val config = remember(calendarConfig, zoom, zoomEnabled) {
        calendarConfig.copy(zoom = zoom.takeIf { zoomEnabled })
    }

    TestingLayout(
        title = "Selection",
        onBack = onBack,
        modifier = modifier,
        controls = {
            CalendarStateControls(calendarState)
            Switch(
                onChange = { zoomEnabled = it },
                checked = zoomEnabled,
                text = "zoom",
            )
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
        Calendar(
            state = calendarState,
            config = config,
            selection = pickerState,
            selectionColors = SelectionDefaults.colors(),
        )
    }
}

@Preview
@Composable
private fun SelectionTestingPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            SelectionTesting(
                baseConfig = remember {
                    CalendarDefaults.config(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
