package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

object TimelineDefaults {

    @ReadOnlyComposable
    @Composable
    fun currentTimeColor(): Color = MaterialTheme.colorScheme.error

    @Suppress("LongParameterList")
    @ReadOnlyComposable
    @Composable
    fun config(
        hourHeight: Dp = 64.dp,
        timeAxisWidth: Dp = 52.dp,
        eventGap: Dp = 2.dp,
        eventShape: Shape = RoundedCornerShape(8.dp),
        startHour: Int = 0,
        endHour: Int = 24,
    ): TimelineConfig = TimelineConfig(
        hourHeight = hourHeight,
        timeAxisWidth = timeAxisWidth,
        eventGap = eventGap,
        eventShape = eventShape,
        startHour = startHour,
        endHour = endHour,
    )

    @Suppress("LongParameterList")
    @Composable
    fun AllDayLaneContent(
        dates: List<LocalDate>,
        dateRange: ClosedRange<LocalDate>,
        events: List<AllDayEvent>,
        config: TimelineConfig,
        modifier: Modifier = Modifier,
        eventContent: AllDayEventContent = { item, _ ->
            AllDayEventContent(item = item)
        },
        eventHeight: Dp = 30.dp,
        eventShape: Shape = RoundedCornerShape(7.dp),
        dividerColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        dividerThickness: Dp = 1.dp,
    ) {
        val eventsByDate = dates.map { date ->
            if (date in dateRange) {
                allDayEventsForDate(
                    date = date,
                    events = events,
                )
            } else {
                null
            }
        }
        if (eventsByDate.all { dateEvents -> dateEvents.isNullOrEmpty() }) return
        val rows = eventsByDate.maxOf { dateEvents -> dateEvents?.size ?: 0 }
        val height = eventHeight * rows + config.eventGap * (rows - 1)
        Column(modifier = modifier) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height),
            ) {
                Spacer(modifier = Modifier.width(config.timeAxisWidth))
                dates.forEachIndexed { index, date ->
                    val dateEvents = eventsByDate[index]
                    if (dateEvents == null) {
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
                            dateEvents.forEach { item ->
                                key(item.key, date) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(eventHeight)
                                            .clip(eventShape),
                                    ) {
                                        eventContent(item, date)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dividerThickness)
                    .background(dividerColor),
            )
        }
    }

    @Composable
    fun GridContent(
        config: TimelineConfig,
        dates: List<LocalDate>,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        thickness: Dp = 1.dp,
    ) {
        Box(
            modifier = modifier.drawBehind {
                val strokeWidth = thickness.toPx()
                val timeAxisWidthPx = config.timeAxisWidth.toPx()
                val hourHeightPx = config.hourHeight.toPx()
                for (hour in 0..(config.endHour - config.startHour)) {
                    val y = hourHeightPx * hour
                    drawLine(
                        color = color,
                        start = Offset(x = timeAxisWidthPx, y = y),
                        end = Offset(x = size.width, y = y),
                        strokeWidth = strokeWidth,
                    )
                }
                if (dates.isNotEmpty()) {
                    val columnWidth = (size.width - timeAxisWidthPx) / dates.size
                    for (column in 1..dates.size) {
                        val x = timeAxisWidthPx + columnWidth * column
                        drawLine(
                            color = color,
                            start = Offset(x = x, y = 0f),
                            end = Offset(x = x, y = size.height),
                            strokeWidth = strokeWidth,
                        )
                    }
                }
            },
        )
    }

    @Composable
    fun SelectionContent(
        span: TimeSelectionSpan,
        config: TimelineConfig,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
        shape: Shape = RectangleShape,
    ) {
        val top = config.hourHeight * ((span.startMinute - config.startMinute) / MinutesPerHour.toFloat())
        val height = (config.hourHeight * ((span.endMinute - span.startMinute) / MinutesPerHour.toFloat()))
            .coerceAtLeast(1.dp)
        Box(
            modifier = modifier
                .fillMaxWidth()
                .offset(y = top)
                .height(height)
                .background(color = color, shape = shape),
        )
    }

    @Composable
    fun CurrentTimeIndicator(
        date: LocalDate,
        now: LocalDateTime,
        config: TimelineConfig,
        modifier: Modifier = Modifier,
        color: Color = currentTimeColor(),
        thickness: Dp = 1.dp,
    ) {
        if (now.date != date) return
        val nowMinute = now.hour * MinutesPerHour + now.minute
        if (nowMinute !in config.startMinute until config.endMinute) return

        val offset = config.hourHeight * ((nowMinute - config.startMinute) / MinutesPerHour.toFloat())
        Box(
            modifier = modifier
                .fillMaxWidth()
                .offset(y = offset)
                .height(thickness)
                .drawBehind { drawRect(color) },
        )
    }

    @Composable
    fun EventContent(
        item: CalendarTimelineEvent,
        modifier: Modifier = Modifier,
        containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
        contentPadding: PaddingValues = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        title: @Composable () -> Unit = {
            EventTitle(
                title = item.title,
                color = contentColor,
            )
        },
        subtitle: @Composable () -> Unit = {
            item.subtitle?.let { subtitleText ->
                EventSubtitle(
                    subtitle = subtitleText,
                    color = contentColor,
                )
            }
        },
    ) {
        EventContainer(
            modifier = modifier,
            containerColor = containerColor,
            contentPadding = contentPadding,
            title = title,
            subtitle = subtitle,
        )
    }

    @Composable
    fun AllDayEventContent(
        item: AllDayEvent,
        modifier: Modifier = Modifier,
        containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
        contentPadding: PaddingValues = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        title: @Composable () -> Unit = {
            EventTitle(
                title = item.title,
                color = contentColor,
            )
        },
        subtitle: @Composable () -> Unit = {
            item.subtitle?.let { subtitleText ->
                EventSubtitle(
                    subtitle = subtitleText,
                    color = contentColor,
                )
            }
        },
    ) {
        EventContainer(
            modifier = modifier,
            containerColor = containerColor,
            contentPadding = contentPadding,
            title = title,
            subtitle = subtitle,
        )
    }

    @Composable
    fun EventTitle(
        title: String,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.onSurface,
        textStyle: TextStyle = MaterialTheme.typography.labelSmall,
        maxLines: Int = 2,
    ) {
        Text(
            modifier = modifier,
            text = title,
            color = color,
            style = textStyle,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }

    @Composable
    fun EventSubtitle(
        subtitle: String,
        modifier: Modifier = Modifier,
        color: Color = MaterialTheme.colorScheme.onSurface,
        textStyle: TextStyle = MaterialTheme.typography.labelSmall,
        maxLines: Int = 1,
        alpha: Float = 0.78f,
    ) {
        Text(
            modifier = modifier,
            text = subtitle,
            color = color.copy(alpha = alpha),
            style = textStyle,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }

    @Composable
    fun TimeLabelContent(
        time: LocalTime,
        modifier: Modifier = Modifier,
        textStyle: TextStyle = MaterialTheme.typography.labelSmall,
        contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        formatter: (LocalTime) -> String = { formattedTime ->
            formattedTime.hour.toString().padStart(length = 2, padChar = '0') + ":" +
                formattedTime.minute.toString().padStart(length = 2, padChar = '0')
        },
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.TopEnd,
        ) {
            Text(
                text = formatter(time),
                color = contentColor,
                style = textStyle,
            )
        }
    }
}

@Composable
private fun EventContainer(
    containerColor: Color,
    contentPadding: PaddingValues,
    title: @Composable () -> Unit,
    subtitle: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor)
            .padding(contentPadding),
    ) {
        title()
        subtitle()
    }
}

internal fun allDayEventsForDate(
    date: LocalDate,
    events: List<AllDayEvent>,
): List<AllDayEvent> = events
    .filter { event ->
        date >= event.startDate && date < event.endDateExclusive
    }
    .sortedWith(compareBy { it.startDate })

private const val MinutesPerHour = 60
