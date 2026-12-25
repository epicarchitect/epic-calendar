package io.github.epicarchitect.calendar.compose.sample.previews

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendar
import io.github.epicarchitect.calendar.compose.base.localized
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.material3.Calendar
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.sample.rangesTesting.RangesBackground

@Preview(
    name = "Calendar pager",
    group = "Calendar",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun CalendarPagerPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Calendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarState(
                        dateRange = previewDateRange,
                        initialFocusedDate = previewFocusedDate,
                    ),
                    ranges = previewRangesProvider(MaterialTheme.colorScheme.primaryContainer),
                )
            }
        }
    }
}

@Preview(
    name = "Calendar pager custom config",
    group = "Calendar",
    widthDp = 360,
    heightDp = 440,
)
@Composable
private fun CalendarPagerCustomPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val config = CalendarDefaults.config().copy(
                rowsSpacerHeight = 2.dp,
                dayOfWeekShape = RoundedCornerShape(8.dp),
                dayShape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp),
                displayOutsideDays = false,
                fixedSixWeekGrid = false,
            )

            Box(modifier = Modifier.padding(8.dp)) {
                Calendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarState(
                        dateRange = previewDateRange,
                        initialFocusedDate = previewFocusedDate,
                    ),
                    config = config,
                    ranges = previewRangesProvider(MaterialTheme.colorScheme.tertiaryContainer),
                )
            }
        }
    }
}

@Preview(
    name = "BaseCalendar pager",
    group = "Calendar",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun BaseCalendarPagerPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                BaseCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    dayContent = { cell ->
                        CalendarDefaults.DayContent(cell = cell, today = previewToday)
                    },
                    dayOfWeekContent = { dayOfWeek ->
                        Text(
                            text = dayOfWeek.localized(LocalLocale.current),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    state = rememberBaseCalendarState(
                        dateRange = previewDateRange,
                        initialFocusedDate = previewFocusedDate,
                    ),
                    config = CalendarDefaults.config(),
                    backgroundContent = { geometry ->
                        RangesBackground(
                            ranges = previewRanges,
                            geometry = geometry,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.matchParentSize(),
                            cornerRadius = 16.dp,
                        )
                    },
                )
            }
        }
    }
}

@Preview(
    name = "Default range",
    group = "Calendar",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun DefaultPagerDateRangePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Calendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarState(
                        dateRange = remember { CalendarDefaults.dateRange(previewToday) },
                        initialFocusedDate = previewToday,
                    ),
                )
            }
        }
    }
}
