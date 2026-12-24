package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendar
import epicarchitect.calendar.base.compose.calendar.BaseCalendarBackgroundContent
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.compose.calendar.BaseCalendarTimeline
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.calendar.BaseDayOfWeekContent
import epicarchitect.calendar.base.compose.calendar.BaseTimeSelection
import epicarchitect.calendar.base.compose.calendar.BaseTimeSelectionState
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.TimelineBackgroundContent
import epicarchitect.calendar.base.compose.calendar.TimelineDayOverlayContent
import epicarchitect.calendar.base.compose.calendar.TimelineEventItem
import epicarchitect.calendar.base.compose.calendar.TimelineEventsProvider
import epicarchitect.calendar.base.compose.calendar.TimelineLayoutContent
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
    ranges: EpicCalendarRangesProvider = { emptyList() },
    dayContent: BaseDayContent = EpicCalendarDefaults.dayContent(
        selection = selection,
        selectionColors = selectionColors,
        today = now.date,
        dateRange = state.dateRange,
    ),
    dayOfWeekContent: BaseDayOfWeekContent = remember {
        { dayOfWeek -> EpicCalendarDefaults.DayOfWeekContent(dayOfWeek) }
    },
    timeline: EpicCalendarTimeline? = null,
    showCurrentTime: Boolean = true,
    currentTimeColor: Color = EpicTimelineDefaults.currentTimeColor(),
    currentTimeThickness: Dp = 1.dp,
) {
    val currentRanges = rememberUpdatedState(ranges)
    val currentSelection = rememberUpdatedState(selection)
    val dayShape = config.dayShape
    val backgroundContent = remember<BaseCalendarBackgroundContent>(selectionColors, dayShape) {
        { geometry ->
            val userRanges = currentRanges.value(geometry.pageDateRange)
            val pageSelectionRanges = currentSelection.value?.selectionRanges.orEmpty().filter { range ->
                range.start <= geometry.pageDateRange.endInclusive &&
                    range.endInclusive >= geometry.pageDateRange.start
            }
            val pageRanges = if (pageSelectionRanges.isEmpty()) {
                userRanges
            } else {
                userRanges + EpicCalendarRanges(
                    values = pageSelectionRanges,
                    color = selectionColors.containerColor,
                )
            }
            EpicCalendarDefaults.RangeLayers(
                ranges = pageRanges,
                geometry = geometry,
                defaultShape = dayShape,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
    val timelineOverlay = rememberTimelineOverlay(
        timeline = timeline,
        now = now,
        showCurrentTime = showCurrentTime,
        currentTimeColor = currentTimeColor,
        currentTimeThickness = currentTimeThickness,
    )

    BaseCalendar(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        state = state,
        modifier = modifier,
        userScrollEnabled = userScrollEnabled,
        zoom = zoom,
        config = config,
        backgroundContent = backgroundContent,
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
    currentTimeThickness: Dp,
): TimelineDayOverlayContent? {
    val timelineConfig = timeline?.config
    return remember(now, timelineConfig, showCurrentTime, currentTimeColor, currentTimeThickness) {
        if (!showCurrentTime || timelineConfig == null) {
            null
        } else {
            val overlay: TimelineDayOverlayContent = { date ->
                EpicTimelineDefaults.CurrentTimeIndicator(
                    date = date,
                    now = now,
                    config = timelineConfig,
                    color = currentTimeColor,
                    thickness = currentTimeThickness,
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
fun rememberEpicTimeSelectionState(
    initialSelection: BaseTimeSelection? = null,
    snapMinutes: Int = DefaultTimeSelectionSnapMinutes,
): BaseTimeSelectionState = rememberBaseTimeSelectionState(
    initialSelection = initialSelection,
    snapMinutes = snapMinutes,
)

@Suppress("LongParameterList")
@Composable
fun rememberEpicCalendarTimeline(
    events: (ClosedRange<LocalDate>) -> List<EpicTimelineEvent> = { emptyList() },
    allDayEvents: (ClosedRange<LocalDate>) -> List<EpicAllDayEvent> = { emptyList() },
    config: BaseTimelineConfig = EpicTimelineDefaults.config(),
    initialScrollTime: LocalTime = remember { LocalTime(hour = 8, minute = 0) },
    timeSelection: BaseTimeSelectionState? = null,
    eventContent: EpicTimelineEventContent = { item, _ ->
        EpicTimelineDefaults.EventContent(
            item = item,
        )
    },
    allDayEventContent: EpicAllDayEventContent = { item, _ ->
        EpicTimelineDefaults.AllDayEventContent(
            item = item,
        )
    },
    timeLabelContent: TimelineTimeLabelContent = { time ->
        EpicTimelineDefaults.TimeLabelContent(time)
    },
    selectionColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
    selectionShape: Shape = RectangleShape,
    backgroundContent: TimelineBackgroundContent? = { timelineConfig, dates ->
        EpicTimelineDefaults.GridContent(
            config = timelineConfig,
            dates = dates,
            modifier = Modifier.matchParentSize(),
        )
    },
    layoutContent: TimelineLayoutContent = { scope ->
        val activeDates = scope.dates.filter { date -> date in scope.dateRange }
        val activeRange = if (activeDates.isEmpty()) {
            null
        } else {
            activeDates.min()..activeDates.max()
        }
        val pageAllDayEvents = activeRange
            ?.let(allDayEvents)
            .orEmpty()
        Column {
            EpicTimelineDefaults.AllDayLaneContent(
                dates = scope.dates,
                dateRange = scope.dateRange,
                events = pageAllDayEvents,
                config = scope.config,
                eventContent = allDayEventContent,
            )
            scope.timedContent()
        }
    },
): EpicCalendarTimeline {
    val currentEvents by rememberUpdatedState(events)
    val currentEventContent by rememberUpdatedState(eventContent)
    val currentLayoutContent by rememberUpdatedState(layoutContent)
    val baseEvents: TimelineEventsProvider = remember {
        { dateRange ->
            currentEvents(dateRange).map { event ->
                TimelineEventItem(
                    event = event.event,
                    key = event.key,
                    content = { segment ->
                        currentEventContent(event, segment.date)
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

    val baseLayoutContent: TimelineLayoutContent = remember {
        { scope ->
            currentLayoutContent(scope)
        }
    }

    return rememberBaseCalendarTimeline(
        events = baseEvents,
        timeLabelContent = timeLabelContent,
        config = config,
        initialScrollTime = initialScrollTime,
        timeSelection = timeSelection,
        selectionContent = selectionContent,
        backgroundContent = backgroundContent,
        layoutContent = baseLayoutContent,
    )
}

private const val DefaultTimeSelectionSnapMinutes = 15
