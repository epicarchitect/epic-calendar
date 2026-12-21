package epicarchitect.sample.basisTesting

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.state.BaseMonthCalendarState
import epicarchitect.sample.Button
import epicarchitect.sample.Switch
import epicarchitect.sample.TestingSection
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.minus
import kotlinx.datetime.plus

private val testShapes = listOf(
    defaultBaseMonthCalendarConfig().dayOfMonthShape,
    CircleShape,
    CutCornerShape(8.dp)
)

@Composable
fun MonthCalendarConfigControls(
    config: BaseMonthCalendarConfig,
    onConfigChange: (BaseMonthCalendarConfig) -> Unit
) {

    TestingSection(
        title = "displayDaysOfAdjacentMonths: ${config.displayDaysOfAdjacentMonths}"
    ) {
        Switch(
            onChanged = {
                onConfigChange(config.copy(displayDaysOfAdjacentMonths = it))
            },
            checked = config.displayDaysOfAdjacentMonths,
            text = "displayDaysOfAdjacentMonths"
        )
    }

    TestingSection(
        title = "fixedSixWeekGrid: ${config.fixedSixWeekGrid}"
    ) {
        Switch(
            onChanged = {
                onConfigChange(config.copy(fixedSixWeekGrid = it))
            },
            checked = config.fixedSixWeekGrid,
            text = "fixedSixWeekGrid"
        )
    }

    TestingSection(
        title = "displayDaysOfWeek: ${config.displayDaysOfWeek}"
    ) {
        Switch(
            onChanged = {
                onConfigChange(config.copy(displayDaysOfWeek = it))
            },
            checked = config.displayDaysOfWeek,
            text = "displayDaysOfWeek"
        )
    }

    TestingSection(
        title = "dayOfMonthShape: ${
            when (config.dayOfMonthShape) {
                testShapes[0] -> "RoundedCorner(16.dp)"
                testShapes[1] -> "Circle"
                else -> "CutCorner(8.dp)"
            }
        }"
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            testShapes.forEach { shape ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(shape)
                        .background(
                            if (config.dayOfMonthShape == shape) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                            }
                        ).clickable {
                            onConfigChange(config.copy(dayOfMonthShape = shape))
                        }
                )
            }
        }
    }

    TestingSection(
        title = "rowsSpacerHeight: ${config.rowsSpacerHeight}"
    ) {
        Slider(
            value = config.rowsSpacerHeight.value,
            onValueChange = {
                onConfigChange(config.copy(rowsSpacerHeight = it.dp))
            },
            valueRange = 0f..100f
        )
    }

    TestingSection(
        title = "dayOfMonthViewHeight: ${config.dayOfMonthViewHeight}"
    ) {
        Slider(
            value = config.dayOfMonthViewHeight.value,
            onValueChange = {
                onConfigChange(config.copy(dayOfMonthViewHeight = it.dp))
            },
            valueRange = 0f..100f
        )
    }

    TestingSection(
        title = "dayOfWeekViewHeight: ${config.dayOfWeekViewHeight}"
    ) {
        Slider(
            value = config.dayOfWeekViewHeight.value,
            onValueChange = {
                onConfigChange(config.copy(dayOfWeekViewHeight = it.dp))
            },
            valueRange = 0f..100f
        )
    }
}

@Composable
fun MonthCalendarStateControls(state: BaseMonthCalendarState) {
    TestingSection(
        "currentMonth: " + state.currentMonth.year.toString() + " " + state.currentMonth.month.name
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    state.currentMonth = state.currentMonth.minus(1, DateTimeUnit.MONTH)
                },
                text = "-1 month"
            )

            Button(
                onClick = {
                    state.currentMonth = state.currentMonth.plus(1, DateTimeUnit.MONTH)
                },
                text = "+1 month"
            )

            Button(
                onClick = {
                    state.currentMonth = state.currentMonth.minus(1, DateTimeUnit.YEAR)
                },
                text = "-1 year"
            )

            Button(
                onClick = {
                    state.currentMonth = state.currentMonth.plus(1, DateTimeUnit.YEAR)
                },
                text = "+1 year"
            )
        }
    }
}
