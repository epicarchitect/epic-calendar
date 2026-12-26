package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageContent
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageScope
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

@Composable
internal fun CalendarTimelinePage(
    timeline: CalendarTimeline,
    timelineState: CalendarTimelineState,
    page: BaseCalendarPageScope,
    modifier: Modifier = Modifier,
    dayOverlay: TimelineDayOverlayContent? = null,
) {
    val timelineSupported = supportsTimeline(page.mode)
    val contentPadding = page.config.contentPadding
    val layoutDirection = LocalLayoutDirection.current
    Column(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            if (timelineSupported) {
                Spacer(modifier = Modifier.width(timeline.config.timeAxisWidth))
            }
            BaseCalendarPageContent(
                page = page,
                modifier = Modifier.weight(1f),
            )
        }
        if (timelineSupported) {
            CalendarTimelinePageLayout(
                timeline = timeline,
                timelineState = timelineState,
                dates = page.dates,
                dateRange = page.dateRange,
                dayOverlay = dayOverlay,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .absolutePadding(
                        left = contentPadding.calculateLeftPadding(layoutDirection),
                        right = contentPadding.calculateRightPadding(layoutDirection),
                    ),
            )
        }
    }
}

@Composable
internal fun CalendarTimelinePageLayout(
    dates: List<LocalDate>,
    dateRange: ClosedRange<LocalDate>,
    timeline: CalendarTimeline,
    timelineState: CalendarTimelineState,
    dayOverlay: TimelineDayOverlayContent?,
    modifier: Modifier = Modifier,
) {
    val eventsStart = maxOf(a = dates.first(), b = dateRange.start)
    val eventsEnd = minOf(a = dates.last(), b = dateRange.endInclusive)
    val events = timeline.events(eventsStart..eventsEnd)
    val eventKeysUnique = remember(events) {
        events.map { it.key }.toSet().size == events.size
    }
    require(eventKeysUnique) {
        "timeline event keys must be unique within the page"
    }

    val scrollState = rememberTimelinePageScrollState(
        timeline = timeline,
        timelineState = timelineState,
    )
    val config = timeline.config
    val timelineEvents = remember(events) {
        events.map { it.event }
    }
    val visibleDates = remember(dates, dateRange) {
        dates.filter { it in dateRange }
    }
    val dayLayouts = remember(dates, dateRange, timelineEvents, config.startMinute, config.endMinute) {
        dates.map { date ->
            if (date in dateRange) {
                calculateTimelineDayLayout(
                    date = date,
                    events = timelineEvents,
                    startMinute = config.startMinute,
                    endMinute = config.endMinute,
                )
            } else {
                null
            }
        }
    }
    val selectionSpans = rememberTimeSelectionSpans(
        timeSelection = timeline.timeSelection,
        dates = visibleDates,
        config = config,
    )
    val gridHeight = config.hourHeight * (config.endHour - config.startHour)
    val layoutDirection = LocalLayoutDirection.current

    val timedContent: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(scrollState),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight),
            ) {
                timeline.backgroundContent?.invoke(this, config, dates)
                Row(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    TimelineTimeAxis(
                        config = config,
                        timeLabelContent = timeline.timeLabelContent,
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .timeSelection(
                                timeSelection = timeline.timeSelection,
                                dates = dates,
                                dateRange = dateRange,
                                config = config,
                                layoutDirection = layoutDirection,
                            ),
                    ) {
                        TimelineDayColumns(
                            dayLayouts = dayLayouts,
                            config = config,
                            dayOverlay = dayOverlay,
                            items = events,
                            selectionSpans = selectionSpans,
                            selectionContent = timeline.selectionContent,
                        )
                    }
                }
            }
        }
    }

    Box(modifier = modifier) {
        timeline.layoutContent(
            TimelineLayoutScope(
                dates = dates,
                dateRange = dateRange,
                config = config,
                timedContent = timedContent,
            ),
        )
    }
}

@Composable
private fun rememberTimelinePageScrollState(
    timeline: CalendarTimeline,
    timelineState: CalendarTimelineState,
): ScrollState {
    val config = timeline.config
    val hourHeightPx = with(LocalDensity.current) { config.hourHeight.toPx() }
    val scrollState = rememberScrollState()

    LaunchedEffect(scrollState, timeline, timelineState, hourHeightPx) {
        val initialTarget = timelineState.scrollOffsetPx(
            minute = timelineState.scrollMinute,
            hourHeightPx = hourHeightPx,
        ).coerceIn(
            minimumValue = 0,
            maximumValue = scrollState.maxValue,
        )
        if (scrollState.value != initialTarget) {
            scrollState.scrollTo(initialTarget)
        }
        var previousMinute = timelineState.scrollMinute
        var previousOffset = scrollState.value
        var previousMax = scrollState.maxValue
        snapshotFlow {
            Triple(
                first = timelineState.scrollMinute,
                second = scrollState.value,
                third = scrollState.maxValue,
            )
        }.collect { (minute, offset, maxOffset) ->
            val target = timelineState.scrollOffsetPx(
                minute = minute,
                hourHeightPx = hourHeightPx,
            ).coerceIn(
                minimumValue = 0,
                maximumValue = maxOffset,
            )
            var currentMinute = minute
            if (minute != previousMinute || maxOffset != previousMax) {
                if (offset != target) {
                    scrollState.scrollTo(target)
                }
            } else if (offset != previousOffset) {
                currentMinute = config.startMinute + offset / hourHeightPx * MinutesPerHour
                timelineState.scrollMinute = currentMinute
            }
            previousMinute = currentMinute
            previousOffset = scrollState.value
            previousMax = scrollState.maxValue
        }
    }

    return scrollState
}

@Composable
private fun RowScope.TimelineDayColumns(
    dayLayouts: List<TimelineDayLayout?>,
    config: TimelineConfig,
    dayOverlay: TimelineDayOverlayContent?,
    items: List<TimelineEventItem>,
    selectionSpans: Map<LocalDate, TimeSelectionSpan>,
    selectionContent: TimeSelectionContent?,
) {
    dayLayouts.forEach { layout ->
        if (layout == null) {
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        } else {
            TimelineDayColumn(
                layout = layout,
                config = config,
                dayOverlay = dayOverlay,
                items = items,
                selection = selectionSpans[layout.date],
                selectionContent = selectionContent,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TimelineTimeAxis(
    config: TimelineConfig,
    timeLabelContent: TimelineTimeLabelContent,
) {
    Column(
        modifier = Modifier
            .width(config.timeAxisWidth)
            .fillMaxHeight(),
    ) {
        for (hour in config.startHour until config.endHour) {
            key(hour) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(config.hourHeight),
                ) {
                    timeLabelContent(
                        LocalTime(
                            hour = hour,
                            minute = 0,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineDayColumn(
    layout: TimelineDayLayout,
    config: TimelineConfig,
    dayOverlay: TimelineDayOverlayContent?,
    items: List<TimelineEventItem>,
    selection: TimeSelectionSpan?,
    selectionContent: TimeSelectionContent?,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxHeight(),
    ) {
        if (selection != null && selectionContent != null) {
            selectionContent(selection)
        }
        TimelineTimedEventLayer(
            segments = layout.timedSegments,
            config = config,
            items = items,
        )
        dayOverlay?.invoke(this, layout.date)
    }
}

@Composable
private fun TimelineTimedEventLayer(
    segments: List<TimelineEventSegment>,
    config: TimelineConfig,
    items: List<TimelineEventItem>,
) {
    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            segments.forEach { segment ->
                val item = items[segment.eventIndex]
                key(item.key, segment.date, segment.startMinute) {
                    Box(
                        modifier = Modifier.clip(config.eventShape),
                    ) {
                        item.content(this, segment)
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val gapPx = config.eventGap.roundToPx()
        val hourHeightPx = config.hourHeight.toPx()
        val placeables = ArrayList<Placeable>(segments.size)

        for (index in segments.indices) {
            val segment = segments[index]
            val columnCount = segment.columnCount.coerceAtLeast(1)
            val columnWidth = (width - gapPx * (columnCount - 1)) / columnCount
            val childWidth = (columnWidth - gapPx).coerceAtLeast(1)
            val startOffset = (
                (segment.startMinute - config.startMinute) / MinutesPerHour.toFloat() *
                    hourHeightPx
                ).roundToInt()
            val endOffset = (
                (segment.endMinute - config.startMinute) / MinutesPerHour.toFloat() *
                    hourHeightPx
                ).roundToInt()
            val childHeight = (endOffset - startOffset - gapPx).coerceAtLeast(1)
            placeables.add(
                measurables[index].measure(
                    Constraints.fixed(
                        width = childWidth,
                        height = childHeight,
                    ),
                ),
            )
        }

        layout(width = width, height = constraints.maxHeight) {
            for (index in segments.indices) {
                val segment = segments[index]
                val columnCount = segment.columnCount.coerceAtLeast(1)
                val columnWidth = (width - gapPx * (columnCount - 1)) / columnCount
                val x = segment.column * (columnWidth + gapPx)
                val y = (
                    (segment.startMinute - config.startMinute) / MinutesPerHour.toFloat() *
                        hourHeightPx
                    ).roundToInt()
                placeables[index].placeRelative(
                    x = x,
                    y = y,
                )
            }
        }
    }
}

private const val MinutesPerHour = 60
