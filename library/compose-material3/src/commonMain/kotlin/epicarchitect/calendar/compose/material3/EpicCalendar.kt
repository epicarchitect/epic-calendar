package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRangesProvider
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.BaseCalendarTimeline
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.BaseTimeSelection
import epicarchitect.calendar.base.compose.calendar.BaseTimeSelectionState
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.TimelineDayOverlayContent
import epicarchitect.calendar.base.compose.calendar.TimelineEventItem
import epicarchitect.calendar.base.compose.calendar.TimelineEventsProvider
import epicarchitect.calendar.base.compose.calendar.TimelineSelectionContent
import epicarchitect.calendar.base.compose.calendar.TimelineTimeLabelContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarTimeline
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimeSelectionState
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.rememberLocalDateTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

typealias EpicCalendarTimeline = BaseCalendarTimeline

@Suppress("LongParameterList")
@Composable
fun EpicCalendar(
    modifier: Modifier = Modifier,
    now: LocalDateTime = rememberLocalDateTime(),
    state: BaseCalendarState = rememberDefaultEpicCalendarState(now),
    userScrollEnabled: Boolean = true,
    zoom: EpicCalendarZoom? = null,
    config: BaseCalendarConfig = remember { EpicCalendarDefaults.config() },
    selection: BaseDatePickerState? = null,
    selectionColors: EpicSelectionColors = EpicSelectionDefaults.colors(),
    ranges: BaseCalendarRangesProvider = { emptyList() },
    onDayClick: ((LocalDate) -> Unit)? = null,
    dayContent: BaseDayContent = defaultEpicDayContent(
        state = state,
        selection = selection,
        selectionColors = selectionColors,
        today = now.date,
        onDayClick = onDayClick,
    ),
    dayOfWeekContent: BaseDayOfWeekContent = remember {
        { dayOfWeek -> EpicCalendarDefaults.DayOfWeekContent(dayOfWeek) }
    },
    timeline: EpicCalendarTimeline? = null,
    showCurrentTime: Boolean = true,
    currentTimeColor: Color = EpicTimelineDefaults.currentTimeColor,
) {
    val currentRanges = rememberUpdatedState(ranges)
    val effectiveRanges: BaseCalendarRangesProvider = remember(selection, selectionColors) {
        { dateRange ->
            val userRanges = currentRanges.value(dateRange)
            val pageSelectionRanges = selection?.selectionRanges.orEmpty().filter { range ->
                range.start <= dateRange.endInclusive && range.endInclusive >= dateRange.start
            }
            if (pageSelectionRanges.isEmpty()) {
                userRanges
            } else {
                userRanges + BaseCalendarRanges(
                    values = pageSelectionRanges,
                    color = selectionColors.containerColor,
                )
            }
        }
    }
    val timelineOverlay = rememberTimelineOverlay(
        timeline = timeline,
        now = now,
        showCurrentTime = showCurrentTime,
        currentTimeColor = currentTimeColor,
    )

    BaseCalendar(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        state = state,
        modifier = modifier,
        userScrollEnabled = userScrollEnabled,
        zoom = zoom,
        config = config,
        ranges = effectiveRanges,
        timeline = timeline,
        timelineDayOverlay = timelineOverlay,
    )
}

@Composable
private fun rememberTimelineOverlay(
    timeline: EpicCalendarTimeline?,
    now: LocalDateTime,
    showCurrentTime: Boolean,
    currentTimeColor: Color,
): TimelineDayOverlayContent? {
    val timelineConfig = timeline?.config
    return remember(now, timelineConfig, showCurrentTime, currentTimeColor) {
        if (!showCurrentTime || timelineConfig == null) {
            null
        } else {
            val overlay: TimelineDayOverlayContent = { date ->
                EpicTimelineDefaults.CurrentTimeIndicator(
                    date = date,
                    now = now,
                    config = timelineConfig,
                    color = currentTimeColor,
                )
            }
            overlay
        }
    }
}

@Composable
private fun rememberDefaultEpicCalendarState(now: LocalDateTime): BaseCalendarState {
    val today = now.date

    return rememberBaseCalendarState(
        dateRange = remember(today) { EpicCalendarDefaults.dateRange(today) },
        initialFocusedDate = today,
    )
}

@Composable
private fun defaultEpicDayContent(
    state: BaseCalendarState,
    selection: BaseDatePickerState?,
    selectionColors: EpicSelectionColors,
    today: LocalDate,
    onDayClick: ((LocalDate) -> Unit)?,
): BaseDayContent {
    val currentOnDayClick by rememberUpdatedState(onDayClick)
    val hasOnDayClick = onDayClick != null
    return remember(state, selection, selectionColors, today, hasOnDayClick) {
        { cell ->
            val onClick: (() -> Unit)? = if (cell.date in state.dateRange && (selection != null || hasOnDayClick)) {
                {
                    selection?.toggleDateSelection(cell.date)
                    currentOnDayClick?.invoke(cell.date)
                }
            } else {
                null
            }
            if (selection == null) {
                EpicCalendarDefaults.DayContent(
                    cell = cell,
                    isToday = cell.date == today,
                    onClick = onClick,
                )
            } else {
                EpicSelectionDefaults.DayContent(
                    cell = cell,
                    state = selection,
                    selectionColors = selectionColors,
                    isToday = cell.date == today,
                    onClick = onClick,
                )
            }
        }
    }
}

@Composable
fun rememberEpicTimeSelectionState(
    initialSelection: BaseTimeSelection? = null,
    snapMinutes: Int = DefaultTimeSelectionSnapMinutes,
): BaseTimeSelectionState = rememberBaseTimeSelectionState(
    initialSelection = initialSelection,
    snapMinutes = snapMinutes,
)

@Composable
fun rememberEpicCalendarTimeline(
    events: (ClosedRange<LocalDate>) -> List<EpicTimelineEvent> = { emptyList() },
    config: BaseTimelineConfig = EpicTimelineDefaults.config(),
    initialScrollTime: LocalTime = remember { LocalTime(hour = 8, minute = 0) },
    timeSelection: BaseTimeSelectionState? = null,
    eventContent: @Composable BoxScope.(TimelineEventSegment, EpicTimelineItem) -> Unit = { segment, item ->
        EpicTimelineDefaults.EventContent(
            segment = segment,
            item = item,
        )
    },
    timeLabelContent: TimelineTimeLabelContent = { time ->
        EpicTimelineDefaults.TimeLabelContent(time)
    },
    selectionColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
    selectionShape: Shape = RectangleShape,
): EpicCalendarTimeline {
    val currentEvents by rememberUpdatedState(events)
    val currentEventContent by rememberUpdatedState(eventContent)
    val baseEvents: TimelineEventsProvider = remember {
        { dateRange ->
            currentEvents(dateRange).map { epicEvent ->
                TimelineEventItem(
                    event = epicEvent.event,
                    key = epicEvent.key,
                    content = { segment ->
                        currentEventContent(segment, epicEvent.item)
                    },
                )
            }
        }
    }
    val selectionContent: TimelineSelectionContent = remember(config, selectionColor, selectionShape) {
        { span ->
            EpicTimelineDefaults.SelectionContent(
                span = span,
                config = config,
                color = selectionColor,
                shape = selectionShape,
            )
        }
    }

    return rememberBaseCalendarTimeline(
        events = baseEvents,
        timeLabelContent = timeLabelContent,
        config = config,
        initialScrollTime = initialScrollTime,
        timeSelection = timeSelection,
        selectionContent = selectionContent,
    )
}

private const val DefaultTimeSelectionSnapMinutes = 15
