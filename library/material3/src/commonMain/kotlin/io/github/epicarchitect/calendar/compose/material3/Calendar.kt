package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import io.github.epicarchitect.calendar.compose.base.BaseCalendar
import io.github.epicarchitect.calendar.compose.base.BaseCalendarBackgroundContent
import io.github.epicarchitect.calendar.compose.base.BaseCalendarConfig
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageScope
import io.github.epicarchitect.calendar.compose.base.BaseCalendarState
import io.github.epicarchitect.calendar.compose.base.BaseCalendarTimelineState
import io.github.epicarchitect.calendar.compose.base.BaseDatePickerState
import io.github.epicarchitect.calendar.compose.base.BaseDayContent
import io.github.epicarchitect.calendar.compose.base.BaseDayOfWeekContent
import io.github.epicarchitect.calendar.compose.base.BaseTimeSelection
import io.github.epicarchitect.calendar.compose.base.BaseTimeSelectionState
import io.github.epicarchitect.calendar.compose.base.BaseTimelineConfig
import io.github.epicarchitect.calendar.compose.base.TimeSelectionContent
import io.github.epicarchitect.calendar.compose.base.TimelineBackgroundContent
import io.github.epicarchitect.calendar.compose.base.TimelineDayOverlayContent
import io.github.epicarchitect.calendar.compose.base.TimelineEventItem
import io.github.epicarchitect.calendar.compose.base.TimelineEventsProvider
import io.github.epicarchitect.calendar.compose.base.TimelineLayoutContent
import io.github.epicarchitect.calendar.compose.base.TimelineTimeLabelContent
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarState
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarTimeline
import io.github.epicarchitect.calendar.compose.base.rememberBaseCalendarTimelineState
import io.github.epicarchitect.calendar.compose.base.rememberBaseTimeSelectionState
import io.github.epicarchitect.calendar.compose.base.rememberLocalDateTime
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

typealias CalendarTimelineContent = @Composable (
    page: BaseCalendarPageScope,
    contentPadding: PaddingValues,
    now: LocalDateTime,
    showCurrentTime: Boolean,
    currentTimeColor: Color,
    currentTimeThickness: Dp,
) -> Unit

@Suppress("LongParameterList")
@Composable
fun Calendar(
    modifier: Modifier = Modifier,
    now: LocalDateTime = rememberLocalDateTime(),
    state: BaseCalendarState = rememberDefaultCalendarState(now),
    config: BaseCalendarConfig = remember { CalendarDefaults.config() },
    selection: BaseDatePickerState? = null,
    selectionColors: SelectionColors = SelectionDefaults.colors(),
    ranges: CalendarRangesProvider = { emptyList() },
    dayContent: BaseDayContent = remember(
        selection,
        selectionColors,
        now.date,
        state.dateRange,
    ) {
        { cell ->
            CalendarDefaults.DayContent(
                cell = cell,
                selection = selection,
                selectionColors = selectionColors,
                today = now.date,
                dateRange = state.dateRange,
            )
        }
    },
    dayOfWeekContent: BaseDayOfWeekContent = remember {
        { dayOfWeek -> CalendarDefaults.DayOfWeekContent(dayOfWeek) }
    },
    timelineContent: CalendarTimelineContent? = null,
    showCurrentTime: Boolean = true,
    currentTimeColor: Color = TimelineDefaults.currentTimeColor(),
    currentTimeThickness: Dp = 1.dp,
    pageContent: @Composable (BaseCalendarPageScope) -> Unit = { page ->
        CalendarDefaults.PageContent(
            page = page,
            timelineContent = timelineContent,
            contentPadding = config.contentPadding,
            now = now,
            showCurrentTime = showCurrentTime,
            currentTimeColor = currentTimeColor,
            currentTimeThickness = currentTimeThickness,
        )
    },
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
                userRanges + CalendarRanges(
                    values = pageSelectionRanges,
                    color = selectionColors.containerColor,
                )
            }
            CalendarDefaults.RangeLayers(
                ranges = pageRanges,
                geometry = geometry,
                defaultShape = dayShape,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
    BaseCalendar(
        dayContent = dayContent,
        dayOfWeekContent = dayOfWeekContent,
        state = state,
        modifier = modifier,
        config = config,
        backgroundContent = backgroundContent,
        pageContent = pageContent,
    )
}

@Composable
private fun rememberDefaultCalendarState(now: LocalDateTime): BaseCalendarState {
    val today = now.date

    return rememberBaseCalendarState(
        dateRange = remember(today) { CalendarDefaults.dateRange(today) },
        initialFocusedDate = today,
    )
}

@Composable
fun rememberTimeSelectionState(
    initialSelection: BaseTimeSelection? = null,
    snapMinutes: Int = DefaultTimeSelectionSnapMinutes,
): BaseTimeSelectionState = rememberBaseTimeSelectionState(
    initialSelection = initialSelection,
    snapMinutes = snapMinutes,
)

@Suppress("LongParameterList")
@Composable
fun rememberCalendarTimeline(
    events: (ClosedRange<LocalDate>) -> List<CalendarTimelineEvent> = { emptyList() },
    allDayEvents: (ClosedRange<LocalDate>) -> List<AllDayEvent> = { emptyList() },
    config: BaseTimelineConfig = TimelineDefaults.config(),
    initialScrollTime: LocalTime = remember { LocalTime(hour = 8, minute = 0) },
    timeSelection: BaseTimeSelectionState? = null,
    state: BaseCalendarTimelineState = rememberBaseCalendarTimelineState(
        config = config,
        initialScrollTime = initialScrollTime,
    ),
    eventContent: CalendarTimelineEventContent = { item, _ ->
        TimelineDefaults.EventContent(
            item = item,
        )
    },
    allDayEventContent: AllDayEventContent = { item, _ ->
        TimelineDefaults.AllDayEventContent(
            item = item,
        )
    },
    timeLabelContent: TimelineTimeLabelContent = { time ->
        TimelineDefaults.TimeLabelContent(time)
    },
    selectionColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
    selectionShape: Shape = RectangleShape,
    backgroundContent: TimelineBackgroundContent? = { timelineConfig, dates ->
        TimelineDefaults.GridContent(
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
            TimelineDefaults.AllDayLaneContent(
                dates = scope.dates,
                dateRange = scope.dateRange,
                events = pageAllDayEvents,
                config = scope.config,
                eventContent = allDayEventContent,
            )
            scope.timedContent()
        }
    },
): CalendarTimelineContent {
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
    val selectionContent: TimeSelectionContent = remember(config, selectionColor, selectionShape) {
        { span ->
            TimelineDefaults.SelectionContent(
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

    val baseContent = rememberBaseCalendarTimeline(
        events = baseEvents,
        timeLabelContent = timeLabelContent,
        config = config,
        initialScrollTime = initialScrollTime,
        timeSelection = timeSelection,
        state = state,
        selectionContent = selectionContent,
        backgroundContent = backgroundContent,
        layoutContent = baseLayoutContent,
    )
    return remember<CalendarTimelineContent>(baseContent, config) {
        { page, contentPadding, now, showCurrentTime, currentTimeColor, currentTimeThickness ->
            val timelineOverlay: TimelineDayOverlayContent? = remember(
                now,
                showCurrentTime,
                currentTimeColor,
                currentTimeThickness,
                config,
            ) {
                if (!showCurrentTime) {
                    null
                } else {
                    { date ->
                        TimelineDefaults.CurrentTimeIndicator(
                            date = date,
                            now = now,
                            config = config,
                            color = currentTimeColor,
                            thickness = currentTimeThickness,
                        )
                    }
                }
            }
            baseContent(page, contentPadding, timelineOverlay)
        }
    }
}

private const val DefaultTimeSelectionSnapMinutes = 15
