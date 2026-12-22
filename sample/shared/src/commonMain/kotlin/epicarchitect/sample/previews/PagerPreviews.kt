package epicarchitect.sample.previews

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
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.pager.BaseCalendarPager
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.localized
import epicarchitect.calendar.compose.material3.EpicCalendarDefaults
import epicarchitect.calendar.compose.material3.EpicCalendarPager
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerDateRange

@Preview(
    name = "EpicCalendarPager",
    group = "Pager",
    widthDp = 360,
    heightDp = 480,
)
@Composable
private fun EpicCalendarPagerPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicCalendarPager(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                    ranges = BaseCalendarRanges(
                        values = previewRanges,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ),
                )
            }
        }
    }
}

@Preview(
    name = "EpicCalendarPager custom config",
    group = "Pager",
    widthDp = 360,
    heightDp = 440,
)
@Composable
private fun EpicCalendarPagerCustomPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            val config = defaultBaseCalendarConfig().copy(
                rowsSpacerHeight = 2.dp,
                dayOfWeekShape = RoundedCornerShape(8.dp),
                dayShape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp),
                displayOutsideDays = false,
                fixedSixWeekGrid = false,
            )

            Box(modifier = Modifier.padding(8.dp)) {
                EpicCalendarPager(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    config = config,
                    today = previewToday,
                    ranges = BaseCalendarRanges(
                        values = previewRanges,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                )
            }
        }
    }
}

@Preview(
    name = "BaseCalendarPager",
    group = "Pager",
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
                BaseCalendarPager(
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
                    state = rememberBaseCalendarPagerState(
                        dateRange = previewDateRange,
                        calendarState = rememberBaseCalendarState(
                            initialFocusedDate = previewFocusedDate,
                        ),
                    ),
                    today = previewToday,
                    ranges = BaseCalendarRanges(
                        values = previewRanges,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                )
            }
        }
    }
}

@Preview(
    name = "Default range",
    group = "Pager",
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
                EpicCalendarPager(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarPagerState(
                        dateRange = remember { defaultEpicCalendarPagerDateRange(previewToday) },
                    ),
                    today = previewToday,
                )
            }
        }
    }
}
