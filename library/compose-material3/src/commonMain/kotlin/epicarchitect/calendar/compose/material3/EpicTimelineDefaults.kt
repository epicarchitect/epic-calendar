package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.compose.calendar.BaseTimelineConfig
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

object EpicTimelineDefaults {

    val currentTimeColor: Color = Color(0xFFFF5A5F)

    @Composable
    fun CurrentTimeIndicator(
        date: LocalDate,
        now: LocalDateTime,
        config: BaseTimelineConfig,
        modifier: Modifier = Modifier,
        color: Color = currentTimeColor,
    ) {
        if (now.date != date) return
        val nowMinute = now.hour * MinutesPerHour + now.minute
        if (nowMinute !in config.startMinute until config.endMinute) return

        val offset = config.hourHeight * ((nowMinute - config.startMinute) / MinutesPerHour.toFloat())
        Box(
            modifier = modifier
                .fillMaxWidth()
                .offset(y = offset)
                .height(1.dp)
                .drawBehind { drawRect(color) },
        )
    }

    @Composable
    fun EventContent(
        segment: TimelineEventSegment,
        item: EpicTimelineItem,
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
        textStyle: TextStyle = MaterialTheme.typography.labelSmall,
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(containerColor)
                .padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
            Text(
                text = item.title,
                color = contentColor,
                style = textStyle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            item.subtitle?.let { subtitle ->
                Text(
                    text = subtitle,
                    color = contentColor.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    @Composable
    fun TimeLabelContent(
        time: LocalTime,
        modifier: Modifier = Modifier,
        textStyle: TextStyle = MaterialTheme.typography.labelSmall,
        contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.TopEnd,
        ) {
            Text(
                text = time.hour.toString().padStart(length = 2, padChar = '0') + ":" +
                    time.minute.toString().padStart(length = 2, padChar = '0'),
                color = contentColor,
                style = textStyle,
            )
        }
    }
}

private const val MinutesPerHour = 60
