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
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.defaultBaseCalendarDateRange
import epicarchitect.calendar.base.localized
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.rangesTesting.testRanges
import kotlinx.datetime.TimeZoneContext

private const val AdjacentMonthAlpha = 0.5f

/**
 * Framework usage sample: no ready-made content, everything is provided by the caller.
 */
@Composable
fun BasisTesting(
    baseConfig: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    var config by remember(baseConfig) { mutableStateOf(baseConfig) }
    val locale = LocalLocale.current
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val state = rememberBaseCalendarState(
        dateRange = remember(today) { defaultBaseCalendarDateRange(today) },
        initialFocusedDate = today,
    )
    val rangeColor = MaterialTheme.colorScheme.primaryContainer

    TestingLayout(
        title = "Basis",
        onBack = onBack,
        modifier = modifier,
        controls = {
            MonthCalendarStateControls(state)
            CalendarModeControls(state)
            MonthCalendarConfigControls(
                config = config,
                onConfigChange = { config = it },
                calendarState = state,
            )
        },
    ) {
        BaseCalendar(
            dayContent = { cell ->
                Text(
                    modifier = Modifier.alpha(
                        if (cell.isInCurrentRange) 1.0f else AdjacentMonthAlpha,
                    ),
                    text = cell.date.day.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (cell.date == today) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            },
            dayOfWeekContent = { dayOfWeek ->
                Text(
                    text = dayOfWeek.localized(locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            state = state,
            userScrollEnabled = false,
            config = config,
            ranges = {
                listOf(
                    BaseCalendarRanges(
                        values = testRanges,
                        color = rangeColor,
                    ),
                )
            },
        )
    }
}

@Preview
@Composable
private fun BasisTestingPreview() {
    MaterialTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BasisTesting(
                baseConfig = remember { defaultBaseCalendarConfig() },
            )
        }
    }
}
