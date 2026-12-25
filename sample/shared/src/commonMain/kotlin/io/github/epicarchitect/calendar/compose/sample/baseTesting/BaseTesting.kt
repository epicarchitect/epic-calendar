package io.github.epicarchitect.calendar.compose.sample.baseTesting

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
import io.github.epicarchitect.calendar.compose.base.BaseCalendar
import io.github.epicarchitect.calendar.compose.base.BaseCalendarConfig
import io.github.epicarchitect.calendar.compose.base.localized
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.base.todayBySystem
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.sample.Switch
import io.github.epicarchitect.calendar.compose.sample.TestingLayout
import io.github.epicarchitect.calendar.compose.sample.rangesTesting.RangesBackground
import io.github.epicarchitect.calendar.compose.sample.rangesTesting.testRanges
import kotlinx.datetime.TimeZoneContext

private const val AdjacentMonthAlpha = 0.5f

/**
 * Framework usage sample: no ready-made content, everything is provided by the caller.
 */
@Composable
fun BaseTesting(
    baseConfig: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val zoom = remember { CalendarDefaults.zoom() }
    var zoomEnabled by remember { mutableStateOf(true) }
    var config by remember(baseConfig) {
        mutableStateOf(baseConfig.copy(userScrollEnabled = false))
    }
    val calendarConfig = remember(config, zoom, zoomEnabled) {
        config.copy(zoom = zoom.takeIf { zoomEnabled })
    }
    val locale = LocalLocale.current
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
    val ranges = remember(today) { testRanges(today) }
    val state = rememberBaseCalendarState(
        dateRange = remember(today) { CalendarDefaults.dateRange(today) },
        initialFocusedDate = today,
    )
    val rangeColor = MaterialTheme.colorScheme.primaryContainer

    TestingLayout(
        title = "Base",
        onBack = onBack,
        modifier = modifier,
        controls = {
            MonthCalendarStateControls(state)
            CalendarModeControls(state)
            Switch(
                onChange = { zoomEnabled = it },
                checked = zoomEnabled,
                text = "zoom",
            )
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
            config = calendarConfig,
            backgroundContent = { geometry ->
                RangesBackground(
                    ranges = ranges,
                    geometry = geometry,
                    color = rangeColor,
                    modifier = Modifier.matchParentSize(),
                )
            },
        )
    }
}

@Preview
@Composable
private fun BaseTestingPreview() {
    MaterialTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BaseTesting(
                baseConfig = remember { CalendarDefaults.config() },
            )
        }
    }
}
