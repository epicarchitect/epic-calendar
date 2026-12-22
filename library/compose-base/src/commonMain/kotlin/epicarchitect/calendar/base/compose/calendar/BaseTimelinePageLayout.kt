package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.TimelineDayLayout
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.calculateTimelineDayLayout
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

@Composable
internal fun BaseTimelinePageLayout(
    scrollState: ScrollState,
    dates: List<LocalDate>,
    events: List<TimelineEvent>,
    eventKey: (TimelineEvent) -> Any,
    config: BaseTimelineConfig,
    now: LocalDateTime,
    eventContent: TimelineEventContent,
    dayHeaderContent: TimelineDayHeaderContent,
    timeLabelContent: TimelineTimeLabelContent,
) {
    val dayLayouts = remember(dates, events, config.startMinute, config.endMinute) {
        dates.map { date ->
            calculateTimelineDayLayout(
                date = date,
                events = events,
                startMinute = config.startMinute,
                endMinute = config.endMinute,
            )
        }
    }
    val maxAllDayEvents = dayLayouts.maxOfOrNull { it.allDaySegments.size } ?: 0
    val allDayLaneHeight = if (config.showAllDayEvents) {
        allDayLaneHeight(
            config = config,
            eventCount = maxAllDayEvents,
        )
    } else {
        0.dp
    }
    val gridHeight = config.hourHeight * (config.endHour - config.startHour)

    Column(modifier = Modifier.fillMaxSize()) {
        TimelineDayHeader(
            dates = dates,
            config = config,
            dayHeaderContent = dayHeaderContent,
        )
        if (config.showAllDayEvents) {
            TimelineAllDayLane(
                layouts = dayLayouts,
                height = allDayLaneHeight,
                config = config,
                eventKey = eventKey,
                eventContent = eventContent,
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
                    timeLabelContent = timeLabelContent,
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    dayLayouts.forEach { layout ->
                        TimelineDayColumn(
                            layout = layout,
                            config = config,
                            now = now,
                            eventKey = eventKey,
                            eventContent = eventContent,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

internal fun List<LocalDate>.timelineDateAt(
    x: Float,
    layoutWidth: Float,
    config: BaseTimelineConfig,
    density: Density,
    layoutDirection: LayoutDirection,
): LocalDate {
    val axisWidth = with(density) { config.timeAxisWidth.toPx() }
    val contentWidth = layoutWidth - axisWidth
    val contentStart = if (layoutDirection == LayoutDirection.Rtl) 0f else axisWidth
    val visualColumn = ((x - contentStart) / contentWidth * size)
        .toInt()
        .coerceIn(minimumValue = 0, maximumValue = lastIndex)
    val column = if (layoutDirection == LayoutDirection.Rtl) {
        lastIndex - visualColumn
    } else {
        visualColumn
    }

    return this[column]
}

@Composable
private fun TimelineDayHeader(
    dates: List<LocalDate>,
    config: BaseTimelineConfig,
    dayHeaderContent: TimelineDayHeaderContent,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(config.dayHeaderHeight),
    ) {
        Spacer(modifier = Modifier.width(config.timeAxisWidth))
        dates.forEach { date ->
            key(date) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    dayHeaderContent(date)
                }
            }
        }
    }
}

@Composable
private fun TimelineAllDayLane(
    layouts: List<TimelineDayLayout>,
    height: Dp,
    config: BaseTimelineConfig,
    eventKey: (TimelineEvent) -> Any,
    eventContent: TimelineEventContent,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        Spacer(modifier = Modifier.width(config.timeAxisWidth))
        layouts.forEach { layout ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(config.eventGap),
            ) {
                layout.allDaySegments.forEach { segment ->
                    key(eventKey(segment.event), segment.date) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(config.allDayEventHeight)
                                .clip(config.allDayShape),
                        ) {
                            eventContent(segment)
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
    now: LocalDateTime,
    eventKey: (TimelineEvent) -> Any,
    eventContent: TimelineEventContent,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .drawBehind {
                val hourHeightPx = config.hourHeight.toPx()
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
            eventKey = eventKey,
            eventContent = eventContent,
        )
        if (config.showCurrentTime && now.date == layout.date) {
            TimelineCurrentTimeIndicator(
                now = now,
                config = config,
            )
        }
    }
}

@Composable
private fun TimelineCurrentTimeIndicator(
    now: LocalDateTime,
    config: BaseTimelineConfig,
) {
    val nowMinute = now.hour * MinutesPerHour + now.minute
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
    eventKey: (TimelineEvent) -> Any,
    eventContent: TimelineEventContent,
) {
    Layout(
        modifier = Modifier.fillMaxSize(),
        content = {
            segments.forEach { segment ->
                key(eventKey(segment.event), segment.date, segment.startMinute) {
                    Box(
                        modifier = Modifier.clip(config.eventShape),
                    ) {
                        eventContent(segment)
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
