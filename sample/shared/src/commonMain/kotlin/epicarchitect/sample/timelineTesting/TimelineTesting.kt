package epicarchitect.sample.timelineTesting

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.defaultBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.defaultBaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimeSelectionState
import epicarchitect.calendar.base.defaultBaseCalendarZoom
import epicarchitect.calendar.base.localDateTimeBySystem
import epicarchitect.calendar.compose.material3.EpicCalendar
import epicarchitect.calendar.compose.material3.EpicCalendarZoomSwitcher
import epicarchitect.calendar.compose.material3.EpicTimelineDefaults
import epicarchitect.calendar.compose.material3.EpicTimelineEvent
import epicarchitect.calendar.compose.material3.EpicTimelineItem
import epicarchitect.calendar.compose.material3.rememberEpicCalendarTimeline
import epicarchitect.sample.Switch
import epicarchitect.sample.TestingLayout
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.plus

@Composable
fun TimelineTesting(
    baseConfig: BaseCalendarConfig,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val nowState = rememberTickingNow()
    val now = nowState.value
    val today = now.date
    var showCurrentTime by remember { mutableStateOf(true) }
    var showAllDayEvents by remember { mutableStateOf(true) }
    val state = rememberBaseCalendarState(
        dateRange = remember {
            today.minus(value = 30, unit = DateTimeUnit.DAY)..today.plus(value = 60, unit = DateTimeUnit.DAY)
        },
        initialFocusedDate = today,
        initialMode = EpicCalendarMode.Days(1),
    )
    val events = remember(today) { timelineEvents(today) }
    val config = remember(showCurrentTime, showAllDayEvents) {
        defaultBaseTimelineConfig().copy(
            hourHeight = 60.dp,
            startHour = 0,
            endHour = 24,
            showCurrentTime = showCurrentTime,
            showAllDayEvents = showAllDayEvents,
        )
    }
    var selectedEvent by remember { mutableStateOf<EpicTimelineEvent?>(null) }
    val timeSelection = rememberBaseTimeSelectionState()
    val zoom = remember {
        defaultBaseCalendarZoom().copy(
            modes = listOf(
                EpicCalendarMode.Weeks(1),
                EpicCalendarMode.Days(3),
                EpicCalendarMode.Days(1),
            ),
        )
    }
    val timeline = rememberEpicCalendarTimeline(
        events = { events },
        config = config,
        timeSelection = timeSelection,
        eventContent = { segment, item ->
            TimelineEventContent(
                segment = segment,
                item = item,
                onEventClick = { selectedEvent = events[segment.eventIndex] },
            )
        },
    )

    TestingLayout(
        title = "Timeline",
        onBack = onBack,
        modifier = modifier,
        controls = {
            Switch(
                onChange = { showCurrentTime = it },
                checked = showCurrentTime,
                text = "showCurrentTime",
            )
            Switch(
                onChange = { showAllDayEvents = it },
                checked = showAllDayEvents,
                text = "showAllDayEvents",
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            EpicCalendarZoomSwitcher(
                state = state,
                zoom = zoom,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                modifier = Modifier.padding(horizontal = 6.dp),
                text = "Timeline · ${state.currentRange}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            EpicCalendar(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = state,
                now = now,
                zoom = zoom,
                config = baseConfig,
                timeline = timeline,
            )
        }
    }

    selectedEvent?.let { selected ->
        EventDetailsDialog(
            selected = selected,
            onDismiss = { selectedEvent = null },
        )
    }
}

@Composable
private fun rememberTickingNow(): State<LocalDateTime> {
    val nowState = remember {
        mutableStateOf(localDateTimeBySystem(TimeZoneContext.System.currentTimeZone()))
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(TickMillis)
            nowState.value = localDateTimeBySystem(TimeZoneContext.System.currentTimeZone())
        }
    }
    return nowState
}

@Composable
private fun TimelineEventContent(
    segment: TimelineEventSegment,
    item: EpicTimelineItem,
    onEventClick: () -> Unit,
) {
    EpicTimelineDefaults.EventContent(
        segment = segment,
        item = item,
        modifier = Modifier.clickable {
            onEventClick()
        },
    )
}

@Composable
private fun EventDetailsDialog(
    selected: EpicTimelineEvent,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = selected.item.title)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                selected.item.subtitle?.let { subtitle ->
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                EventInfo(
                    label = "Start",
                    value = formatDateTime(selected.event.start),
                )
                EventInfo(
                    label = "End",
                    value = formatDateTime(selected.event.endExclusive),
                )
                EventInfo(
                    label = "All day",
                    value = if (selected.event.isAllDay) "Yes" else "No",
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Close")
            }
        },
    )
}

@Composable
private fun EventInfo(
    label: String,
    value: String,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun formatDateTime(value: LocalDateTime): String = buildString {
    append(value.date)
    append(' ')
    append(value.hour.toString().padStart(length = 2, padChar = '0'))
    append(':')
    append(value.minute.toString().padStart(length = 2, padChar = '0'))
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
            key = "sprint-day",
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
            key = "conference",
            item = EpicTimelineItem(title = "Conference", subtitle = "Day 1"),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour9, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = Minute30)),
                isAllDay = false,
            ),
            key = "deep-work",
            item = EpicTimelineItem(title = "Deep work", subtitle = "Focus"),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
                isAllDay = false,
            ),
            key = "design-review",
            item = EpicTimelineItem(title = "Design review", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour13, minute = Minute15)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour14, minute = ZeroMinute)),
                isAllDay = false,
            ),
            key = "gym",
            item = EpicTimelineItem(title = "Gym", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour23, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour1, minute = ZeroMinute)),
                isAllDay = false,
            ),
            key = "night-release",
            item = EpicTimelineItem(title = "Night release", subtitle = "On-call"),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour9, minute = Minute30)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
                isAllDay = false,
            ),
            key = "planning",
            item = EpicTimelineItem(title = "Planning", subtitle = null),
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour16, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour17, minute = ZeroMinute)),
                isAllDay = false,
            ),
            key = "retrospective",
            item = EpicTimelineItem(title = "Retrospective", subtitle = null),
        ),
    )
}

@Preview
@Composable
private fun TimelineTestingPreview() {
    MaterialTheme {
        Surface {
            TimelineTesting(
                baseConfig = remember { defaultBaseCalendarConfig() },
            )
        }
    }
}

private const val TickMillis = 1000L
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
