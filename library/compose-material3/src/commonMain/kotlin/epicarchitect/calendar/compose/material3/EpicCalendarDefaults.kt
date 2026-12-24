package epicarchitect.calendar.compose.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.Locale
import epicarchitect.calendar.base.compose.calendar.BaseDayCell
import epicarchitect.calendar.base.localized
import kotlinx.datetime.DayOfWeek

object EpicCalendarDefaults {

    @Composable
    fun DayContent(
        cell: BaseDayCell,
        modifier: Modifier = Modifier,
        textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        outsideDaysAlpha: Float = 0.5f,
        isToday: Boolean = false,
        todayContentColor: Color = MaterialTheme.colorScheme.primary,
    ) {
        Text(
            modifier = modifier.alpha(
                if (cell.isInCurrentRange) 1.0f else outsideDaysAlpha,
            ),
            text = cell.date.day.toString(),
            style = textStyle,
            color = if (isToday) todayContentColor else contentColor,
        )
    }

    @Composable
    fun DayOfWeekContent(
        dayOfWeek: DayOfWeek,
        modifier: Modifier = Modifier,
        locale: Locale = LocalLocale.current,
        textStyle: TextStyle = MaterialTheme.typography.labelMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(
            modifier = modifier,
            text = dayOfWeek.localized(locale),
            style = textStyle,
            color = contentColor,
        )
    }
}
