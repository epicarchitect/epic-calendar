package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import epicarchitect.calendar.base.compose.calendar.TimelineSelectionSpan
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

object EpicTimelineDefaults {

    @ReadOnlyComposable
    @Composable
    fun currentTimeColor(): Color = MaterialTheme.colorScheme.error

    @Suppress("LongParameterList")
    @ReadOnlyComposable
    @Composable
    fun config(
        hourHeight: Dp = 64.dp,
        timeAxisWidth: Dp = 52.dp,
        allDayEventHeight: Dp = 30.dp,
        eventGap: Dp = 2.dp,
        eventShape: Shape = RoundedCornerShape(8.dp),
        allDayShape: Shape = RoundedCornerShape(7.dp),
        gridLineColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        startHour: Int = 0,
        endHour: Int = 24,
        showAllDayEvents: Boolean = true,
    ): BaseTimelineConfig = BaseTimelineConfig(
        hourHeight = hourHeight,
        timeAxisWidth = timeAxisWidth,
        allDayEventHeight = allDayEventHeight,
        eventGap = eventGap,
        eventShape = eventShape,
        allDayShape = allDayShape,
        gridLineColor = gridLineColor,
        startHour = startHour,
        endHour = endHour,
        showAllDayEvents = showAllDayEvents,
    )

    @Composable
    fun SelectionContent(
        span: TimelineSelectionSpan,
        config: BaseTimelineConfig,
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
        config: BaseTimelineConfig,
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
        segment: TimelineEventSegment,
        item: EpicTimelineEvent,
        modifier: Modifier = Modifier,
        containerColor: Color = if (segment.event.isAllDay) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        contentColor: Color = if (segment.event.isAllDay) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimaryContainer
        },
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

private const val MinutesPerHour = 60
