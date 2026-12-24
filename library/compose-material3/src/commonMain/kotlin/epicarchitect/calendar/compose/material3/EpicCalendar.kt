package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRangesContent
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.BaseCalendarTimeline
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.BaseTimeSelectionState
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.TimelineEventItem
import epicarchitect.calendar.base.compose.calendar.TimelineEventsContent
import epicarchitect.calendar.base.compose.calendar.TimelineTimeLabelContent
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarState
import epicarchitect.calendar.base.compose.calendar.rememberBaseCalendarTimeline
import epicarchitect.calendar.base.compose.calendar.rememberBaseTimelineConfig
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.defaultBaseCalendarDateRange
import epicarchitect.calendar.base.rememberLocalDateTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

typealias EpicCalendarTimeline = BaseCalendarTimeline

sealed interface EpicCalendarSelection {
    @ConsistentCopyVisibility
    data class Picker internal constructor(
        val state: BaseDatePickerState,
        val colors: EpicSelectionColors,
    ) : EpicCalendarSelection

    @ConsistentCopyVisibility
    data class Ranges internal constructor(
        val color: Color,
        val onDayClick: ((LocalDate) -> Unit)?,
        val ranges: @Composable (ClosedRange<LocalDate>) -> List<ClosedRange<LocalDate>>,
    ) : EpicCalendarSelection

    companion object {
        @Composable
        fun picker(
            state: BaseDatePickerState,
            colors: EpicSelectionColors = EpicSelectionDefaults.colors(),
        ): EpicCalendarSelection = Picker(
            state = state,
            colors = colors,
        )

        @Composable
        fun ranges(
            color: Color = MaterialTheme.colorScheme.primaryContainer,
            onDayClick: ((LocalDate) -> Unit)? = null,
            ranges: @Composable (ClosedRange<LocalDate>) -> List<ClosedRange<LocalDate>>,
        ): EpicCalendarSelection = Ranges(
            color = color,
            onDayClick = onDayClick,
            ranges = ranges,
        )

        @Composable
        fun ranges(ranges: BaseCalendarRanges): EpicCalendarSelection = Ranges(
            color = ranges.color,
            onDayClick = null,
            ranges = { ranges.values },
        )
    }
}

@Suppress("LongParameterList")
@Composable
fun EpicCalendar(
    modifier: Modifier = Modifier,
    now: LocalDateTime = rememberLocalDateTime(),
    state: BaseCalendarState = rememberDefaultEpicCalendarState(now),
    userScrollEnabled: Boolean = true,
    zoom: EpicCalendarZoom? = null,
    config: BaseCalendarConfig = rememberBaseCalendarConfig(),
    selection: EpicCalendarSelection? = null,
    dayContent: BaseDayContent = remember(selection) { defaultEpicDayContent(selection) },
    dayOfWeekContent: BaseDayOfWeekContent = remember {
        { dayOfWeek -> EpicCalendarDefaults.DayOfWeekContent(dayOfWeek) }
    },
    timeline: EpicCalendarTimeline? = null,
) {
    val ranges: BaseCalendarRangesContent = remember(selection) {
        when (val currentSelection = selection) {
            null -> { _ -> null }

            is EpicCalendarSelection.Picker -> { _ ->
                BaseCalendarRanges(
                    values = currentSelection.state.selectionRanges,
                    color = currentSelection.colors.containerColor,
                )
            }

            is EpicCalendarSelection.Ranges -> { dateRange ->
                BaseCalendarRanges(
                    values = currentSelection.ranges(dateRange),
                    color = currentSelection.color,
                )
            }
        }
    }
    val onDayClick: ((LocalDate) -> Unit)? = remember(selection) {
        when (val currentSelection = selection) {
            null -> null
            is EpicCalendarSelection.Picker -> currentSelection.state::toggleDateSelection
            is EpicCalendarSelection.Ranges -> currentSelection.onDayClick
        }
    }

    BaseCalendar(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        state = state,
        modifier = modifier,
        now = now,
        userScrollEnabled = userScrollEnabled,
        zoom = zoom,
        config = config,
        ranges = ranges,
        onDayClick = onDayClick,
        timeline = timeline,
    )
}

@Composable
private fun rememberDefaultEpicCalendarState(now: LocalDateTime): BaseCalendarState {
    val today = now.date

    return rememberBaseCalendarState(
        dateRange = remember(today) { defaultBaseCalendarDateRange(today) },
        initialFocusedDate = today,
    )
}

private fun defaultEpicDayContent(selection: EpicCalendarSelection?): BaseDayContent = when (selection) {
    is EpicCalendarSelection.Picker -> { cell ->
        EpicSelectionDefaults.DayContent(
            cell = cell,
            state = selection.state,
            selectionColors = selection.colors,
        )
    }

    else -> { cell ->
        EpicCalendarDefaults.DayContent(cell)
    }
}

@Composable
fun rememberEpicCalendarTimeline(
    events: @Composable (ClosedRange<LocalDate>) -> List<EpicTimelineEvent> = { emptyList() },
    config: BaseTimelineConfig = rememberBaseTimelineConfig(),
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
): EpicCalendarTimeline {
    val currentEvents by rememberUpdatedState(events)
    val currentEventContent by rememberUpdatedState(eventContent)
    val baseEvents: TimelineEventsContent = remember {
        { dateRange ->
            val epicEvents = currentEvents(dateRange)
            remember(epicEvents) {
                epicEvents.map { epicEvent ->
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
    }

    return rememberBaseCalendarTimeline(
        events = baseEvents,
        timeLabelContent = timeLabelContent,
        config = config,
        initialScrollTime = initialScrollTime,
        timeSelection = timeSelection,
        selectionColor = selectionColor,
    )
}
