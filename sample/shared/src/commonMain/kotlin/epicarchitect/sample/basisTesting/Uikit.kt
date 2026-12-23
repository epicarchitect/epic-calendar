package epicarchitect.sample.basisTesting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.defaultBaseCalendarDateRange
import epicarchitect.calendar.base.localized
import epicarchitect.sample.Button
import epicarchitect.sample.SelectableOption
import epicarchitect.sample.Switch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

private val testShapes = listOf(
    defaultBaseCalendarConfig().dayShape,
    CircleShape,
    CutCornerShape(8.dp),
)

@Composable
fun MonthCalendarConfigControls(
    config: BaseCalendarConfig,
    onConfigChange: (BaseCalendarConfig) -> Unit,
    calendarState: BaseCalendarState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Switch(
            onChange = { onConfigChange(config.copy(displayOutsideDays = it)) },
            checked = config.displayOutsideDays,
            text = "displayOutsideDays",
        )

        Switch(
            onChange = { onConfigChange(config.copy(fixedSixWeekGrid = it)) },
            checked = config.fixedSixWeekGrid,
            text = "fixedSixWeekGrid",
        )

        Switch(
            onChange = { onConfigChange(config.copy(displayDaysOfWeek = it)) },
            checked = config.displayDaysOfWeek,
            text = "displayDaysOfWeek",
        )

        FirstDayOfWeekControl(calendarState = calendarState)

        DayShapeControl(
            config = config,
            onConfigChange = onConfigChange,
        )

        SliderControl(
            label = "rowsSpacerHeight: ${config.rowsSpacerHeight}",
            value = config.rowsSpacerHeight.value,
            onValueChange = { onConfigChange(config.copy(rowsSpacerHeight = it.dp)) },
        )

        SliderControl(
            label = "dayViewHeight: ${config.dayViewHeight}",
            value = config.dayViewHeight.value,
            valueRange = 1f..100f,
            onValueChange = { onConfigChange(config.copy(dayViewHeight = it.dp)) },
        )

        SliderControl(
            label = "dayOfWeekViewHeight: ${config.dayOfWeekViewHeight}",
            value = config.dayOfWeekViewHeight.value,
            onValueChange = { onConfigChange(config.copy(dayOfWeekViewHeight = it.dp)) },
        )
    }
}

@Composable
private fun SliderControl(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}

@Composable
private fun FirstDayOfWeekControl(calendarState: BaseCalendarState) {
    val firstDayOfWeek = calendarState.firstDayOfWeek
    val locale = LocalLocale.current

    Text(
        text = "firstDayOfWeek",
        style = MaterialTheme.typography.labelMedium,
    )
    DayOfWeek.entries.forEach { dayOfWeek ->
        SelectableOption(
            text = dayOfWeek.localized(locale),
            selected = dayOfWeek == firstDayOfWeek,
            onClick = { calendarState.firstDayOfWeek = dayOfWeek },
        )
    }
}

@Composable
private fun DayShapeControl(
    config: BaseCalendarConfig,
    onConfigChange: (BaseCalendarConfig) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "dayShape",
            style = MaterialTheme.typography.labelMedium,
        )
        Row(
            modifier = Modifier.padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            testShapes.forEach { shape ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(shape)
                        .background(
                            if (config.dayShape == shape) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                            },
                        )
                        .clickable {
                            onConfigChange(config.copy(dayShape = shape))
                        },
                )
            }
        }
    }
}

@Composable
fun MonthCalendarStateControls(
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "month: ${state.focusedDate.yearMonth.year} ${state.focusedDate.yearMonth.month.name}",
            style = MaterialTheme.typography.labelMedium,
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                state.focusedDate = state.focusedDate.minus(
                    value = 1,
                    unit = DateTimeUnit.MONTH,
                )
            },
            text = "-1 month",
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                state.focusedDate = state.focusedDate.plus(
                    value = 1,
                    unit = DateTimeUnit.MONTH,
                )
            },
            text = "+1 month",
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                state.focusedDate = state.focusedDate.minus(
                    value = 1,
                    unit = DateTimeUnit.YEAR,
                )
            },
            text = "-1 year",
        )
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                state.focusedDate = state.focusedDate.plus(
                    value = 1,
                    unit = DateTimeUnit.YEAR,
                )
            },
            text = "+1 year",
        )
    }
}

@Composable
fun CalendarModeControls(
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        EpicCalendarModeOptions.forEach { mode ->
            SelectableOption(
                text = modeLabel(mode),
                selected = state.mode == mode,
                onClick = { state.mode = mode },
            )
        }
    }
}

private val EpicCalendarModeOptions = listOf(
    EpicCalendarMode.Month,
    EpicCalendarMode.Weeks(2),
    EpicCalendarMode.Weeks(1),
    EpicCalendarMode.Days(3),
    EpicCalendarMode.Days(1),
)

private fun modeLabel(mode: EpicCalendarMode): String = when (mode) {
    EpicCalendarMode.Month -> "Month"
    is EpicCalendarMode.Weeks -> if (mode.count == 1) "Week" else "${mode.count} weeks"
    is EpicCalendarMode.Days -> if (mode.count == 1) "Day" else "${mode.count} days"
}

@Preview
@Composable
private fun MonthCalendarControlsPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val focusedDate = LocalDate(year = 2026, month = Month.DECEMBER, day = 20)
            val calendarState = rememberBaseCalendarState(
                dateRange = defaultBaseCalendarDateRange(focusedDate),
                initialFocusedDate = focusedDate,
            )
            MonthCalendarStateControls(
                state = calendarState,
            )
            MonthCalendarConfigControls(
                config = rememberBaseCalendarConfig(),
                onConfigChange = {},
                calendarState = calendarState,
            )
        }
    }
}
