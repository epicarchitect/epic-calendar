package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import epicarchitect.calendar.base.compose.calendar.BaseDayCell
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState

object EpicSelectionDefaults {

    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.primary,
        contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    ): EpicSelectionColors = EpicSelectionColors(
        containerColor = containerColor,
        contentColor = contentColor,
    )

    @Composable
    fun DayContent(
        cell: BaseDayCell,
        state: BaseDatePickerState,
        modifier: Modifier = Modifier,
        selectionColors: EpicSelectionColors = colors(),
        textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        todayContentColor: Color = MaterialTheme.colorScheme.primary,
        isToday: Boolean = false,
        onClick: (() -> Unit)? = null,
    ) {
        val isSelected = state.isDateSelected(cell.date)
        val isSelectable = state.isDateSelectable(cell.date)
        val alpha = when {
            !isSelectable -> 0.4f
            cell.isInCurrentRange -> 1.0f
            else -> 0.5f
        }
        val color = when {
            isSelected -> selectionColors.contentColor
            isToday -> todayContentColor
            else -> contentColor
        }
        if (onClick == null) {
            Text(
                modifier = modifier.alpha(alpha),
                text = cell.date.day.toString(),
                style = textStyle,
                color = color,
            )
        } else {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    modifier = Modifier.alpha(alpha),
                    text = cell.date.day.toString(),
                    style = textStyle,
                    color = color,
                )
            }
        }
    }
}
