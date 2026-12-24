package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.TimelineDayLayout
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.calculateTimelineDayLayout
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

@Composable
internal fun BaseTimelinePageLayout(
    dates: List<LocalDate>,
    dateRange: ClosedRange<LocalDate>,
    events: List<TimelineEventItem>,
    timeline: BaseCalendarTimeline,
    now: () -> LocalDateTime,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberTimelinePageScrollState(timeline)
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
    val selectionSpans = rememberTimelineSelectionSpans(
        timeSelection = timeline.timeSelection,
        dates = visibleDates,
        config = config,
    )
    val maxAllDayEvents = dayLayouts.maxOfOrNull { it?.allDaySegments?.size ?: 0 } ?: 0
    val allDayLaneHeight = if (config.showAllDayEvents) {
        allDayLaneHeight(config = config, eventCount = maxAllDayEvents)
    } else {
        0.dp
    }
    val gridHeight = config.hourHeight * (config.endHour - config.startHour)
    val layoutDirection = LocalLayoutDirection.current

    Column(modifier = modifier) {
        if (config.showAllDayEvents) {
            TimelineAllDayLane(
                layouts = dayLayouts,
                height = allDayLaneHeight,
                config = config,
                items = events,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .drawBehind { drawRect(config.gridLineColor) },
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight),
            ) {
                TimelineTimeAxis(
                    config = config,
                    timeLabelContent = timeline.timeLabelContent,
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .timelineSelection(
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
                        now = now,
                        items = events,
                        selectionSpans = selectionSpans,
                        selectionColor = timeline.selectionColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberTimelinePageScrollState(timeline: BaseCalendarTimeline): ScrollState {
    val config = timeline.config
    val hourHeightPx = with(LocalDensity.current) { config.hourHeight.toPx() }
    val scrollState = rememberScrollState()

    LaunchedEffect(scrollState, timeline, hourHeightPx) {
        val initialTarget = timeline.scrollOffsetPx(
            minute = timeline.scrollMinute,
            hourHeightPx = hourHeightPx,
        ).coerceIn(
            minimumValue = 0,
            maximumValue = scrollState.maxValue,
        )
        if (scrollState.value != initialTarget) {
            scrollState.scrollTo(initialTarget)
        }
        var previousMinute = timeline.scrollMinute
        var previousOffset = scrollState.value
        var previousMax = scrollState.maxValue
        snapshotFlow {
            Triple(
                first = timeline.scrollMinute,
                second = scrollState.value,
                third = scrollState.maxValue,
            )
        }.collect { (minute, offset, maxOffset) ->
            val target = timeline.scrollOffsetPx(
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
                timeline.scrollMinute = currentMinute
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
    config: BaseTimelineConfig,
    now: () -> LocalDateTime,
    items: List<TimelineEventItem>,
    selectionSpans: Map<LocalDate, MinuteSpan>,
    selectionColor: Color,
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
                now = now,
                items = items,
                selection = selectionSpans[layout.date],
                selectionColor = selectionColor,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TimelineAllDayLane(
    layouts: List<TimelineDayLayout?>,
    height: Dp,
    config: BaseTimelineConfig,
    items: List<TimelineEventItem>,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        Spacer(modifier = Modifier.width(config.timeAxisWidth))
        layouts.forEach { layout ->
            if (layout == null) {
                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(config.eventGap),
                ) {
                    layout.allDaySegments.forEach { segment ->
                        val item = items[segment.eventIndex]
                        key(item.key, segment.date) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(config.allDayEventHeight)
                                    .clip(config.allDayShape),
                            ) {
                                item.content(this, segment)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineTimeAxis(
    config: BaseTimelineConfig,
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
    config: BaseTimelineConfig,
    now: () -> LocalDateTime,
    items: List<TimelineEventItem>,
    selection: MinuteSpan?,
    selectionColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .drawBehind {
                val hourHeightPx = config.hourHeight.toPx()
                selection?.let { span ->
                    val top = hourHeightPx * ((span.start - config.startMinute) / MinutesPerHour.toFloat())
                    val height = hourHeightPx * ((span.end - span.start) / MinutesPerHour.toFloat())
                    drawRect(
                        color = selectionColor,
                        topLeft = Offset(x = 0f, y = top),
                        size = Size(
                            width = size.width,
                            height = height.coerceAtLeast(1f),
                        ),
                    )
                }
                for (hour in 0..(config.endHour - config.startHour)) {
                    val y = (hourHeightPx * hour).coerceAtMost(size.height)
                    drawLine(
                        color = config.gridLineColor,
                        start = Offset(x = 0f, y = y),
                        end = Offset(x = size.width, y = y),
                        strokeWidth = 1f,
                    )
                }
                drawLine(
                    color = config.gridLineColor,
                    start = Offset(x = size.width, y = 0f),
                    end = Offset(x = size.width, y = size.height),
                    strokeWidth = 1f,
                )
            },
    ) {
        TimelineTimedEventLayer(
            segments = layout.timedSegments,
            config = config,
            items = items,
        )
        if (config.showCurrentTime) {
            TimelineCurrentTimeIndicator(
                date = layout.date,
                now = now,
                config = config,
            )
        }
    }
}

@Composable
private fun TimelineCurrentTimeIndicator(
    date: LocalDate,
    now: () -> LocalDateTime,
    config: BaseTimelineConfig,
) {
    val current = now()
    if (current.date != date) return
    val nowMinute = current.hour * MinutesPerHour + current.minute
    if (nowMinute !in config.startMinute until config.endMinute) return

    val offset = config.hourHeight * ((nowMinute - config.startMinute) / MinutesPerHour.toFloat())
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = offset)
            .height(1.dp)
            .drawBehind { drawRect(config.currentTimeColor) },
    )
}

@Composable
private fun TimelineTimedEventLayer(
    segments: List<TimelineEventSegment>,
    config: BaseTimelineConfig,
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

private fun allDayLaneHeight(
    config: BaseTimelineConfig,
    eventCount: Int,
): Dp {
    val rows = eventCount.coerceAtLeast(1)
    return config.allDayEventHeight * rows + config.eventGap * (rows - 1)
}

private const val MinutesPerHour = 60
