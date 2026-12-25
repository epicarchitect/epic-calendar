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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.todayBySystem
import epicarchitect.calendar.compose.material3.EpicAllDayEvent
import epicarchitect.calendar.compose.material3.EpicCalendar
import epicarchitect.calendar.compose.material3.EpicCalendarDefaults
import epicarchitect.calendar.compose.material3.EpicCalendarZoomSwitcher
import epicarchitect.calendar.compose.material3.EpicTimelineDefaults
import epicarchitect.calendar.compose.material3.EpicTimelineEvent
import epicarchitect.calendar.compose.material3.rememberEpicCalendarTimeline
import epicarchitect.calendar.compose.material3.rememberEpicTimeSelectionState
import epicarchitect.sample.Switch
import epicarchitect.sample.TestingLayout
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
    val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }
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
    val allDayEvents = remember(today, showAllDayEvents) {
        if (showAllDayEvents) timelineAllDayEvents(today) else emptyList()
    }
    var selectedEvent by remember { mutableStateOf<EpicTimelineEvent?>(null) }
    var selectedAllDayEvent by remember { mutableStateOf<EpicAllDayEvent?>(null) }
    val zoom = remember {
        EpicCalendarDefaults.zoom().copy(
            modes = listOf(
                EpicCalendarMode.Weeks(1),
                EpicCalendarMode.Days(3),
                EpicCalendarMode.Days(1),
            ),
        )
    }
    val timeline = rememberEpicCalendarTimeline(
        events = { events },
        allDayEvents = { allDayEvents },
        config = EpicTimelineDefaults.config(hourHeight = 60.dp, startHour = 0, endHour = 24),
        timeSelection = rememberEpicTimeSelectionState(),
        eventContent = { item, _ ->
            EpicTimelineDefaults.EventContent(
                item = item,
                modifier = Modifier.clickable { selectedEvent = item },
            )
        },
        allDayEventContent = { item, _ ->
            EpicTimelineDefaults.AllDayEventContent(
                item = item,
                modifier = Modifier.clickable { selectedAllDayEvent = item },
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
                zoom = zoom,
                config = baseConfig,
                timeline = timeline,
                showCurrentTime = showCurrentTime,
            )
        }
    }

    TimelineEventDialogs(
        selectedEvent = selectedEvent,
        selectedAllDayEvent = selectedAllDayEvent,
        onTimedEventDismiss = { selectedEvent = null },
        onAllDayEventDismiss = { selectedAllDayEvent = null },
    )
}

@Composable
private fun TimelineEventDialogs(
    selectedEvent: EpicTimelineEvent?,
    selectedAllDayEvent: EpicAllDayEvent?,
    onTimedEventDismiss: () -> Unit,
    onAllDayEventDismiss: () -> Unit,
) {
    selectedEvent?.let { selected ->
        EventDetailsDialog(
            title = selected.title,
            subtitle = selected.subtitle,
            rows = listOf(
                "Start" to formatDateTime(selected.event.start),
                "End" to formatDateTime(selected.event.endExclusive),
                "All day" to "No",
            ),
            onDismiss = onTimedEventDismiss,
        )
    }
    selectedAllDayEvent?.let { selected ->
        EventDetailsDialog(
            title = selected.title,
            subtitle = selected.subtitle,
            rows = listOf(
                "Start date" to selected.startDate.toString(),
                "End date (exclusive)" to selected.endDateExclusive.toString(),
                "All day" to "Yes",
            ),
            onDismiss = onAllDayEventDismiss,
        )
    }
}

@Composable
private fun EventDetailsDialog(
    title: String,
    subtitle: String?,
    rows: List<Pair<String, String>>,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                subtitle?.let { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                rows.forEach { (label, value) ->
                    EventInfo(
                        label = label,
                        value = value,
                    )
                }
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
    val nextWeek = today.plus(value = DayOffsetNextWeek, unit = DateTimeUnit.DAY)

    return listOf(
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour9, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = Minute30)),
            ),
            key = "deep-work",
            title = "Deep work",
            subtitle = "Focus",
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
            ),
            key = "design-review",
            title = "Design review",
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour13, minute = Minute15)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour14, minute = ZeroMinute)),
            ),
            key = "gym",
            title = "Gym",
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour23, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour1, minute = ZeroMinute)),
            ),
            key = "night-release",
            title = "Night release",
            subtitle = "On-call",
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour9, minute = Minute30)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
            ),
            key = "planning",
            title = "Planning",
        ),
        EpicTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour16, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour17, minute = ZeroMinute)),
            ),
            key = "retrospective",
            title = "Retrospective",
        ),
    )
}

private fun timelineAllDayEvents(today: LocalDate): List<EpicAllDayEvent> {
    val tomorrow = today.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)
    val dayAfterTomorrow = tomorrow.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)

    return listOf(
        EpicAllDayEvent(
            startDate = today,
            endDateExclusive = tomorrow,
            key = "sprint-day",
            title = "Sprint day",
        ),
        EpicAllDayEvent(
            startDate = tomorrow,
            endDateExclusive = dayAfterTomorrow,
            key = "conference",
            title = "Conference",
            subtitle = "Day 1",
        ),
    )
}

@Preview
@Composable
private fun TimelineTestingPreview() {
    MaterialTheme {
        Surface {
            TimelineTesting(
                baseConfig = remember { EpicCalendarDefaults.config() },
            )
        }
    }
}

private const val DayOffsetTomorrow = 1
private const val DayOffsetNextWeek = 5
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
