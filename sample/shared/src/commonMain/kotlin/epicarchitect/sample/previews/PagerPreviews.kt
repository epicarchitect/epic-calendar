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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.pager.BaseCalendarPager
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.base.localizedBySystem
import epicarchitect.calendar.compose.material3.EpicCalendarPager
import epicarchitect.calendar.compose.material3.EpicMonthCalendarDefaults
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerMonthRange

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
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                    ),
                    ranges = previewRanges,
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
            val config = defaultBaseMonthCalendarConfig().copy(
                rowsSpacerHeight = 2.dp,
                dayOfWeekShape = RoundedCornerShape(8.dp),
                dayOfMonthShape = CircleShape,
                contentPadding = PaddingValues(horizontal = 16.dp),
                displayDaysOfAdjacentMonths = false,
                fixedSixWeekGrid = false,
            )

            Box(modifier = Modifier.padding(8.dp)) {
                EpicCalendarPager(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarPagerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                        monthConfig = config,
                    ),
                    ranges = previewRanges,
                    rangeColor = MaterialTheme.colorScheme.tertiaryContainer,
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
                        EpicMonthCalendarDefaults.DayContent(cell)
                    },
                    dayOfWeekContent = { dayOfWeek ->
                        Text(
                            text = dayOfWeek.localizedBySystem(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    state = rememberBaseCalendarPagerState(
                        monthRange = previewMonthRange,
                        initialMonth = previewMonth,
                    ),
                    ranges = previewRanges,
                    rangeColor = MaterialTheme.colorScheme.secondaryContainer,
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
private fun DefaultPagerMonthRangePreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                EpicCalendarPager(
                    modifier = Modifier.fillMaxWidth(),
                    state = rememberBaseCalendarPagerState(
                        monthRange = remember { defaultEpicCalendarPagerMonthRange() },
                    ),
                )
            }
        }
    }
}
