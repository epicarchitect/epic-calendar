package io.github.epicarchitect.calendar.compose.sample.previews

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendar
import io.github.epicarchitect.calendar.compose.base.BaseDayCell
import io.github.epicarchitect.calendar.compose.base.localized
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.material3.Calendar
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.sample.rangesTesting.RangesBackground
import kotlinx.datetime.LocalDate

private const val AdjacentMonthAlpha = 0.5f

@Preview(
    name = "English",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480,
    locale = "en",
)
@Preview(
    name = "Russian",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480,
    locale = "ru",
)
@Composable
private fun CalendarPreview() {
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
    name = "Custom slots and compact grid",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun CalendarCustomPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val config = CalendarDefaults.config().copy(
                rowsSpacerHeight = 2.dp,
                dayOfWeekShape = RoundedCornerShape(8.dp),
                dayShape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                    ranges = previewRangesProvider(MaterialTheme.colorScheme.primaryContainer),
                    dayContent = { cell ->
                        CalendarCustomDay(cell = cell, today = previewToday)
                    },
                )
            }
        }
    }
}

@Composable
private fun CalendarCustomDay(
    cell: BaseDayCell,
    today: LocalDate,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            modifier = Modifier.alpha(
                if (cell.isInCurrentRange) 1f else AdjacentMonthAlpha,
            ),
            text = cell.date.day.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (cell.date == today) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        if (cell.date == today) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

@Preview(
    name = "BaseCalendar",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun BaseCalendarPreview() {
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
    name = "BaseCalendar variable rows",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 440,
)
@Composable
private fun BaseCalendarVariableRowsPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val config = CalendarDefaults.config().copy(
                displayOutsideDays = false,
                fixedSixWeekGrid = false,
                dayShape = RoundedCornerShape(12.dp),
            )

            Box(modifier = Modifier.padding(16.dp)) {
                BaseCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    dayContent = { cell ->
                        Text(
                            text = cell.date.day.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    dayOfWeekContent = { dayOfWeek ->
                        Text(
                            text = dayOfWeek.localized(LocalLocale.current),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    state = rememberBaseCalendarState(
                        dateRange = previewDateRange,
                        initialFocusedDate = previewFocusedDate,
                    ),
                    config = config,
                    backgroundContent = { geometry ->
                        RangesBackground(
                            ranges = previewRanges,
                            geometry = geometry,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.matchParentSize(),
                        )
                    },
                )
            }
        }
    }
}
