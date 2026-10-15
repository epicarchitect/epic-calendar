package epicarchitect.sample.basisTesting

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import epicarchitect.calendar.compose.month.BaseMonthCalendar
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.rememberMutableBaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.localizedBySystem
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.rangesTesting.testRanges

/**
 * Framework usage sample: no ready-made content, everything is provided by the caller.
 */
@Composable
fun BasisTesting(baseConfig: BaseMonthCalendarConfig) {
    val config = rememberMutableBaseMonthCalendarConfig(base = baseConfig)
    val state = rememberBaseMonthCalendarState(config)

    TestingLayout(
        controls = {
            MonthCalendarStateControls(state)
            MonthCalendarConfigControls(config)
        }
    ) {
        BaseMonthCalendar(
            dayContent = { cell ->
                Text(
                    modifier = Modifier.alpha(
                        if (cell.isInCurrentMonth) 1.0f else 0.5f
                    ),
                    text = cell.date.day.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (cell.isToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface
                )
            },
            dayOfWeekContent = { dayOfWeek ->
                Text(
                    text = dayOfWeek.localizedBySystem(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            state = state,
            ranges = testRanges,
            rangeColor = MaterialTheme.colorScheme.primaryContainer
        )
    }
}
