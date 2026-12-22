package epicarchitect.calendar.compose.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import epicarchitect.calendar.base.compose.calendar.BaseDayCell
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState

object EpicDatePickerDefaults {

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
    ) {
        val isSelected = state.selectionRanges.any { cell.date in it }
        val isSelectable = state.selectableDates.isSelectableDate(cell.date)
        val alpha = when {
            !isSelectable -> 0.4f
            cell.isInCurrentRange -> 1.0f
            else -> 0.5f
        }

        Text(
            modifier = modifier.alpha(alpha),
            text = cell.date.day.toString(),
            style = textStyle,
            color = if (isSelected) selectionColors.contentColor else contentColor,
        )
    }
}
