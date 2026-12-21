package epicarchitect.sample.basisTesting

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import epicarchitect.calendar.base.compose.month.BaseMonthCalendar
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.base.localizedBySystem
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.rangesTesting.testRanges

private const val AdjacentMonthAlpha = 0.5f

/**
 * Framework usage sample: no ready-made content, everything is provided by the caller.
 */
@Composable
fun BasisTesting(
    baseConfig: BaseMonthCalendarConfig,
    modifier: Modifier = Modifier,
) {
    var config by remember(baseConfig) { mutableStateOf(baseConfig) }
    val state = rememberBaseMonthCalendarState(config)

    TestingLayout(
        modifier = modifier,
        controls = {
            MonthCalendarStateControls(state)
            MonthCalendarConfigControls(
                config = config,
                onConfigChange = { config = it },
            )
        },
    ) {
        BaseMonthCalendar(
            dayContent = { cell ->
                Text(
                    modifier = Modifier.alpha(
                        if (cell.isInCurrentMonth) 1.0f else AdjacentMonthAlpha,
                    ),
                    text = cell.date.day.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (cell.isToday) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            },
            dayOfWeekContent = { dayOfWeek ->
                Text(
                    text = dayOfWeek.localizedBySystem(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            state = state,
            ranges = testRanges,
            rangeColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

@Preview
@Composable
private fun BasisTestingPreview() {
    MaterialTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BasisTesting(
                baseConfig = remember { defaultBaseMonthCalendarConfig() },
            )
        }
    }
}
