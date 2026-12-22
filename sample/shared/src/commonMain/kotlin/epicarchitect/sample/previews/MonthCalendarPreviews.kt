package epicarchitect.sample.previews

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
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseDayCell
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.localized
import epicarchitect.calendar.compose.material3.EpicCalendar
import epicarchitect.calendar.compose.material3.EpicCalendarDefaults
import epicarchitect.calendar.compose.material3.EpicCalendarSelection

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
private fun EpicCalendarPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarState(
                        dateRange = previewDateRange,
                        initialFocusedDate = previewFocusedDate,
                    ),
                    now = previewNow,
                    selection = EpicCalendarSelection.ranges(
                        BaseCalendarRanges(
                            values = previewRanges,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ),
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
private fun EpicCalendarCustomPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val config = defaultBaseCalendarConfig().copy(
                rowsSpacerHeight = 2.dp,
                dayOfWeekShape = RoundedCornerShape(8.dp),
                dayShape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                displayOutsideDays = false,
                fixedSixWeekGrid = false,
            )

            Box(modifier = Modifier.padding(8.dp)) {
                EpicCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarState(
                        dateRange = previewDateRange,
                        initialFocusedDate = previewFocusedDate,
                    ),
                    config = config,
                    now = previewNow,
                    selection = EpicCalendarSelection.ranges(
                        BaseCalendarRanges(
                            values = previewRanges,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ),
                    dayContent = { cell ->
                        EpicCalendarCustomDay(cell)
                    },
                )
            }
        }
    }
}

@Composable
private fun EpicCalendarCustomDay(cell: BaseDayCell) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            modifier = Modifier.alpha(
                if (cell.isInCurrentRange) 1f else AdjacentMonthAlpha,
            ),
            text = cell.date.day.toString(),
            style = MaterialTheme.typography.bodyMedium,
            color = if (cell.isToday) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        if (cell.isToday) {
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
                        EpicCalendarDefaults.DayContent(cell)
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
                    now = previewNow,
                    ranges = {
                        BaseCalendarRanges(
                            values = previewRanges,
                            color = MaterialTheme.colorScheme.secondaryContainer,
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
            val config = defaultBaseCalendarConfig().copy(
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
                    now = previewNow,
                    ranges = {
                        BaseCalendarRanges(
                            values = previewRanges,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        )
                    },
                )
            }
        }
    }
}
