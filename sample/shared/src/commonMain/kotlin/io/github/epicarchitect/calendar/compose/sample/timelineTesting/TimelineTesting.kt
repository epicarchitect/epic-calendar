package io.github.epicarchitect.calendar.compose.sample.timelineTesting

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
import io.github.epicarchitect.calendar.compose.base.BaseCalendarConfig
import io.github.epicarchitect.calendar.compose.base.CalendarMode
import io.github.epicarchitect.calendar.compose.base.TimelineEvent
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.base.todayBySystem
import io.github.epicarchitect.calendar.compose.material3.AllDayEvent
import io.github.epicarchitect.calendar.compose.material3.Calendar
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.material3.CalendarTimelineEvent
import io.github.epicarchitect.calendar.compose.material3.TimelineDefaults
import io.github.epicarchitect.calendar.compose.material3.rememberCalendarTimeline
import io.github.epicarchitect.calendar.compose.material3.rememberTimeSelectionState
import io.github.epicarchitect.calendar.compose.sample.CalendarZoomSwitcher
import io.github.epicarchitect.calendar.compose.sample.Switch
import io.github.epicarchitect.calendar.compose.sample.TestingLayout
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
    var calendarConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    var zoomEnabled by remember { mutableStateOf(true) }
    var showCurrentTime by remember { mutableStateOf(true) }
    var showAllDayEvents by remember { mutableStateOf(true) }
    val state = rememberBaseCalendarState(
        dateRange = remember {
            today.minus(value = 30, unit = DateTimeUnit.DAY)..today.plus(value = 60, unit = DateTimeUnit.DAY)
        },
        initialFocusedDate = today,
        initialMode = CalendarMode.Days(1),
    )
    val events = remember(today) { timelineEvents(today) }
    val allDayEvents = remember(today, showAllDayEvents) {
        if (showAllDayEvents) timelineAllDayEvents(today) else emptyList()
    }
    var selectedEvent by remember { mutableStateOf<CalendarTimelineEvent?>(null) }
    var selectedAllDayEvent by remember { mutableStateOf<AllDayEvent?>(null) }
    val zoom = remember {
        CalendarDefaults.zoom().copy(
            modes = listOf(CalendarMode.Weeks(1), CalendarMode.Days(3), CalendarMode.Days(1)),
        )
    }
    val config = remember(calendarConfig, zoom, zoomEnabled) {
        calendarConfig.copy(zoom = zoom.takeIf { zoomEnabled })
    }
    val timeline = rememberCalendarTimeline(
        events = { events },
        allDayEvents = { allDayEvents },
        config = TimelineDefaults.config(hourHeight = 60.dp, startHour = 0, endHour = 24),
        timeSelection = rememberTimeSelectionState(),
        eventContent = { item, _ ->
            TimelineDefaults.EventContent(
                item = item,
                modifier = Modifier.clickable { selectedEvent = item },
            )
        },
        allDayEventContent = { item, _ ->
            TimelineDefaults.AllDayEventContent(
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
            TimelineControls(
                showCurrentTime = showCurrentTime,
                onShowCurrentTimeChange = { showCurrentTime = it },
                showAllDayEvents = showAllDayEvents,
                onShowAllDayEventsChange = { showAllDayEvents = it },
                userScrollEnabled = calendarConfig.userScrollEnabled,
                onUserScrollEnabledChange = { calendarConfig = calendarConfig.copy(userScrollEnabled = it) },
                zoomEnabled = zoomEnabled,
                onZoomEnabledChange = { zoomEnabled = it },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CalendarZoomSwitcher(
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
            Calendar(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = state,
                config = config,
                timelineContent = timeline,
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
private fun TimelineControls(
    showCurrentTime: Boolean,
    onShowCurrentTimeChange: (Boolean) -> Unit,
    showAllDayEvents: Boolean,
    onShowAllDayEventsChange: (Boolean) -> Unit,
    userScrollEnabled: Boolean,
    onUserScrollEnabledChange: (Boolean) -> Unit,
    zoomEnabled: Boolean,
    onZoomEnabledChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Switch(
            onChange = onShowCurrentTimeChange,
            checked = showCurrentTime,
            text = "showCurrentTime",
        )
        Switch(
            onChange = onShowAllDayEventsChange,
            checked = showAllDayEvents,
            text = "showAllDayEvents",
        )
        Switch(
            onChange = onUserScrollEnabledChange,
            checked = userScrollEnabled,
            text = "userScrollEnabled",
        )
        Switch(
            onChange = onZoomEnabledChange,
            checked = zoomEnabled,
            text = "zoom",
        )
    }
}

@Composable
private fun TimelineEventDialogs(
    selectedEvent: CalendarTimelineEvent?,
    selectedAllDayEvent: AllDayEvent?,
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

private fun timelineEvents(today: LocalDate): List<CalendarTimelineEvent> {
    val tomorrow = today.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)
    val nextWeek = today.plus(value = DayOffsetNextWeek, unit = DateTimeUnit.DAY)

    return listOf(
        CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour9, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = Minute30)),
            ),
            key = "deep-work",
            title = "Deep work",
            subtitle = "Focus",
        ),
        CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour10, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
            ),
            key = "design-review",
            title = "Design review",
        ),
        CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour13, minute = Minute15)),
                endExclusive = LocalDateTime(date = today, time = LocalTime(hour = Hour14, minute = ZeroMinute)),
            ),
            key = "gym",
            title = "Gym",
        ),
        CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = today, time = LocalTime(hour = Hour23, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour1, minute = ZeroMinute)),
            ),
            key = "night-release",
            title = "Night release",
            subtitle = "On-call",
        ),
        CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour9, minute = Minute30)),
                endExclusive = LocalDateTime(date = tomorrow, time = LocalTime(hour = Hour11, minute = ZeroMinute)),
            ),
            key = "planning",
            title = "Planning",
        ),
        CalendarTimelineEvent(
            event = TimelineEvent(
                start = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour16, minute = ZeroMinute)),
                endExclusive = LocalDateTime(date = nextWeek, time = LocalTime(hour = Hour17, minute = ZeroMinute)),
            ),
            key = "retrospective",
            title = "Retrospective",
        ),
    )
}

private fun timelineAllDayEvents(today: LocalDate): List<AllDayEvent> {
    val tomorrow = today.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)
    val dayAfterTomorrow = tomorrow.plus(value = DayOffsetTomorrow, unit = DateTimeUnit.DAY)

    return listOf(
        AllDayEvent(
            startDate = today,
            endDateExclusive = tomorrow,
            key = "sprint-day",
            title = "Sprint day",
        ),
        AllDayEvent(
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
                baseConfig = remember { CalendarDefaults.config() },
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
