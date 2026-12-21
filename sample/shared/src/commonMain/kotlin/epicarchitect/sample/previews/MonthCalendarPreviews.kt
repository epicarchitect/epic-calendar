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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.compose.material3.EpicMonthCalendar
import epicarchitect.calendar.compose.material3.EpicMonthCalendarDefaults
import epicarchitect.calendar.base.compose.month.BaseMonthCalendar
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.base.localizedBySystem

@Preview(
    name = "English",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480,
    locale = "en"
)
@Preview(
    name = "Russian",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480,
    locale = "ru"
)
@Composable
fun EpicMonthCalendarPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicMonthCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseMonthCalendarState(
                        currentMonth = previewMonth,
                        today = previewToday
                    ),
                    ranges = previewRanges
                )
            }
        }
    }
}

@Preview(
    name = "Custom slots and compact grid",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480
)
@Composable
fun EpicMonthCalendarCustomPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val config = defaultBaseMonthCalendarConfig().copy(
                rowsSpacerHeight = 2.dp,
                dayOfWeekShape = RoundedCornerShape(8.dp),
                dayOfMonthShape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                displayDaysOfAdjacentMonths = false,
                fixedSixWeekGrid = false
            )

            Box(modifier = Modifier.padding(8.dp)) {
                EpicMonthCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseMonthCalendarState(
                        config = config,
                        currentMonth = previewMonth,
                        today = previewToday
                    ),
                    ranges = previewRanges,
                    dayContent = { cell ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                modifier = Modifier.alpha(
                                    if (cell.isInCurrentMonth) 1f else 0.5f
                                ),
                                text = cell.date.day.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (cell.isToday) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (cell.isToday) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Preview(
    name = "BaseMonthCalendar",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 480
)
@Composable
fun BaseMonthCalendarPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                BaseMonthCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    dayContent = { cell ->
                        EpicMonthCalendarDefaults.DayContent(cell)
                    },
                    dayOfWeekContent = { dayOfWeek ->
                        Text(
                            text = dayOfWeek.localizedBySystem(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    state = rememberBaseMonthCalendarState(
                        currentMonth = previewMonth,
                        today = previewToday
                    ),
                    ranges = previewRanges,
                    rangeColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }
        }
    }
}

@Preview(
    name = "BaseMonthCalendar variable rows",
    group = "Month calendar",
    widthDp = 360,
    heightDp = 440
)
@Composable
fun BaseMonthCalendarVariableRowsPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val config = defaultBaseMonthCalendarConfig().copy(
                displayDaysOfAdjacentMonths = false,
                fixedSixWeekGrid = false,
                dayOfMonthShape = RoundedCornerShape(12.dp)
            )

            Box(modifier = Modifier.padding(16.dp)) {
                BaseMonthCalendar(
                    modifier = Modifier.fillMaxWidth(),
                    dayContent = { cell ->
                        Text(
                            text = cell.date.day.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    dayOfWeekContent = { dayOfWeek ->
                        Text(
                            text = dayOfWeek.localizedBySystem(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    state = rememberBaseMonthCalendarState(
                        config = config,
                        currentMonth = previewMonth,
                        today = previewToday
                    ),
                    ranges = previewRanges,
                    rangeColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            }
        }
    }
}
