package epicarchitect.sample.basisTesting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import epicarchitect.calendar.base.localized
import epicarchitect.sample.Button
import epicarchitect.sample.Switch
import epicarchitect.sample.TestingSection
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
    Column(modifier = modifier) {
        TestingSection(
            title = "displayOutsideDays: ${config.displayOutsideDays}",
        ) {
            Switch(
                onChange = {
                    onConfigChange(config.copy(displayOutsideDays = it))
                },
                checked = config.displayOutsideDays,
                text = "displayOutsideDays",
            )
        }

        TestingSection(
            title = "fixedSixWeekGrid: ${config.fixedSixWeekGrid}",
        ) {
            Switch(
                onChange = {
                    onConfigChange(config.copy(fixedSixWeekGrid = it))
                },
                checked = config.fixedSixWeekGrid,
                text = "fixedSixWeekGrid",
            )
        }

        TestingSection(
            title = "displayDaysOfWeek: ${config.displayDaysOfWeek}",
        ) {
            Switch(
                onChange = {
                    onConfigChange(config.copy(displayDaysOfWeek = it))
                },
                checked = config.displayDaysOfWeek,
                text = "displayDaysOfWeek",
            )
        }

        FirstDayOfWeekControl(
            calendarState = calendarState,
        )

        DayShapeControl(
            config = config,
            onConfigChange = onConfigChange,
        )

        TestingSection(
            title = "rowsSpacerHeight: ${config.rowsSpacerHeight}",
        ) {
            Slider(
                value = config.rowsSpacerHeight.value,
                onValueChange = {
                    onConfigChange(config.copy(rowsSpacerHeight = it.dp))
                },
                valueRange = 0f..100f,
            )
        }

        TestingSection(
            title = "dayViewHeight: ${config.dayViewHeight}",
        ) {
            Slider(
                value = config.dayViewHeight.value,
                onValueChange = {
                    onConfigChange(config.copy(dayViewHeight = it.dp))
                },
                valueRange = 0f..100f,
            )
        }

        TestingSection(
            title = "dayOfWeekViewHeight: ${config.dayOfWeekViewHeight}",
        ) {
            Slider(
                value = config.dayOfWeekViewHeight.value,
                onValueChange = {
                    onConfigChange(config.copy(dayOfWeekViewHeight = it.dp))
                },
                valueRange = 0f..100f,
            )
        }
    }
}

@Composable
private fun FirstDayOfWeekControl(calendarState: BaseCalendarState) {
    val firstDayOfWeek = calendarState.firstDayOfWeek
    val locale = LocalLocale.current

    TestingSection(
        title = "firstDayOfWeek: $firstDayOfWeek",
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DayOfWeek.entries.forEach { dayOfWeek ->
                val isSelected = dayOfWeek == firstDayOfWeek
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                            },
                        )
                        .clickable {
                            calendarState.firstDayOfWeek = dayOfWeek
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = dayOfWeek.localized(locale),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondary
                        },
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayShapeControl(
    config: BaseCalendarConfig,
    onConfigChange: (BaseCalendarConfig) -> Unit,
) {
    TestingSection(
        title = "dayShape: ${
            when (config.dayShape) {
                testShapes[0] -> "RoundedCorner(16.dp)"
                testShapes[1] -> "Circle"
                else -> "CutCorner(8.dp)"
            }
        }",
    ) {
        Row(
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
                        ).clickable {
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
    TestingSection(
        modifier = modifier,
        title = "month: " + state.focusedDate.yearMonth.year.toString() + " " + state.focusedDate.yearMonth.month.name,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = {
                    state.focusedDate = state.focusedDate.minus(
                        value = 1,
                        unit = DateTimeUnit.MONTH,
                    )
                },
                text = "-1 month",
            )

            Button(
                onClick = {
                    state.focusedDate = state.focusedDate.plus(
                        value = 1,
                        unit = DateTimeUnit.MONTH,
                    )
                },
                text = "+1 month",
            )

            Button(
                onClick = {
                    state.focusedDate = state.focusedDate.minus(
                        value = 1,
                        unit = DateTimeUnit.YEAR,
                    )
                },
                text = "-1 year",
            )

            Button(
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
}

@Composable
fun CalendarModeControls(
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
) {
    TestingSection(
        modifier = modifier,
        title = "mode: ${state.mode}",
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { state.mode = EpicCalendarMode.Month },
                text = "Month",
            )
            Button(
                onClick = { state.mode = EpicCalendarMode.Weeks(2) },
                text = "2 weeks",
            )
            Button(
                onClick = { state.mode = EpicCalendarMode.Weeks(1) },
                text = "Week",
            )
            Button(
                onClick = { state.mode = EpicCalendarMode.Days(3) },
                text = "3 days",
            )
            Button(
                onClick = { state.mode = EpicCalendarMode.Days(1) },
                text = "Day",
            )
        }
    }
}

@Preview
@Composable
private fun MonthCalendarControlsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            val calendarState = rememberBaseCalendarState(
                initialFocusedDate = LocalDate(year = 2026, month = Month.DECEMBER, day = 20),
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
