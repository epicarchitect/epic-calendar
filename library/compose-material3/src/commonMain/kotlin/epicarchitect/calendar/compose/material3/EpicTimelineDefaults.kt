package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.TimelineEventSegment
import epicarchitect.calendar.base.localized
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

object EpicTimelineDefaults {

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
    fun DayHeaderContent(
        date: LocalDate,
        modifier: Modifier = Modifier,
        locale: Locale = LocalLocale.current,
        textStyle: TextStyle = MaterialTheme.typography.titleSmall,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = date.dayOfWeek.localized(locale).take(2).uppercase(),
                color = contentColor.copy(alpha = 0.6f),
                style = MaterialTheme.typography.labelSmall,
            )
            Text(
                text = date.day.toString(),
                color = contentColor,
                style = textStyle,
                fontWeight = FontWeight.SemiBold,
            )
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
