package epicarchitect.sample.timelineTesting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineState
import epicarchitect.calendar.base.localDateTimeBySystem
import epicarchitect.calendar.compose.material3.EpicTimelineEvent
import epicarchitect.calendar.compose.material3.EpicTimelineItem
import epicarchitect.calendar.compose.material3.EpicTimelinePager
import epicarchitect.sample.Button
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.plus

@Composable
fun TimelineTesting(modifier: Modifier = Modifier) {
    val now = remember { localDateTimeBySystem(TimeZoneContext.System.currentTimeZone()) }
    val today = now.date
    val state = rememberBaseTimelineState(
        dateRange = remember {
            today.minus(value = 30, unit = DateTimeUnit.DAY)..today.plus(value = 60, unit = DateTimeUnit.DAY)
        },
        initialFocusedDate = today,
        initialMode = EpicCalendarMode.Days(1),
        initialScrollTime = LocalTime(hour = 8, minute = 0),
    )
    val events = remember { timelineEvents(today) }
    val config = rememberBaseTimelineConfig {
        copy(
            hourHeight = 60.dp,
            startHour = 0,
            endHour = 24,
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { state.calendarState.mode = EpicCalendarMode.Days(OneDay) },
                text = "Day",
            )
            Button(
                onClick = { state.calendarState.mode = EpicCalendarMode.Days(ThreeDays) },
                text = "3 days",
            )
            Button(
                onClick = { state.calendarState.mode = EpicCalendarMode.Weeks(OneWeek) },
                text = "Week",
            )
        }
        Text(
            modifier = Modifier.padding(horizontal = 6.dp),
            text = "Timeline · ${state.pagerState.currentRange}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        EpicTimelinePager(
            modifier = Modifier.fillMaxSize(),
            state = state,
            events = events,
            config = config,
            now = now,
        )
    }
}

private fun timelineEvents(today: LocalDate): List<EpicTimelineEvent> {
    val tomorrow = today.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)
    val dayAfterTomorrow = tomorrow.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)
    val nextWeek = today.plus(value = DayOffsetNextWeek, unit = DateTimeUnit.DAY)

    return listOf(
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Midnight, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Midnight, minute = ZeroMinute)),
                isAllDay = true,
            ),
            item = EpicTimelineItem(title = "Sprint day", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = tomorrow, time = LocalTime(hour = Midnight, minute = ZeroMinute)),
                endExclusive = LocalDateTime(
                    date = dayAfterTomorrow,
                    time = LocalTime(hour = Midnight, minute = ZeroMinute),
                ),
                isAllDay = true,
            ),
            item = EpicTimelineItem(title = "Conference", subtitle = "Day 1"),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour9, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = Minute30)),
                isAllDay = false,
            ),
            item = EpicTimelineItem(title = "Deep work", subtitle = "Focus"),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
                isAllDay = false,
            ),
            item = EpicTimelineItem(title = "Design review", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour13, minute = Minute15)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour14, minute = ZeroMinute)),
                isAllDay = false,
            ),
            item = EpicTimelineItem(title = "Gym", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour23, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour1, minute = ZeroMinute)),
                isAllDay = false,
            ),
            item = EpicTimelineItem(title = "Night release", subtitle = "On-call"),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour9, minute = Minute30)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
                isAllDay = false,
            ),
            item = EpicTimelineItem(title = "Planning", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour16, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour17, minute = ZeroMinute)),
                isAllDay = false,
            ),
            item = EpicTimelineItem(title = "Retrospective", subtitle = null),
        ),
    )
}

@Preview
@Composable
private fun TimelineTestingPreview() {
    MaterialTheme {
        Surface {
            TimelineTesting()
        }
    }
}

private const val OneDay = 1
private const val ThreeDays = 3
private const val OneWeek = 1
private const val DayOffsetTomorrow = 1
private const val DayOffsetNextWeek = 5
private const val Midnight = 0
private const val Hour1 = 1
private const val Hour9 = 9
private const val Hour10 = 10
private const val Hour11 = 11
private const val Hour13 = 13
private const val Hour14 = 14
private const val Hour16 = 16
private const val Hour17 = 17
private const val Hour23 = 23
private const val ZeroMinute = 0
private const val Minute15 = 15
private const val Minute30 = 30
