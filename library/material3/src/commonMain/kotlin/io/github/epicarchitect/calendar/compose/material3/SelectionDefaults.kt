package io.github.epicarchitect.calendar.compose.material3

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
import io.github.epicarchitect.calendar.compose.base.BaseDatePickerState
import io.github.epicarchitect.calendar.compose.base.BaseDayCell

object SelectionDefaults {

    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.primary,
        contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    ): SelectionColors = SelectionColors(
        containerColor = containerColor,
        contentColor = contentColor,
    )

    @Suppress("LongParameterList")
    @Composable
    fun DayContent(
        cell: BaseDayCell,
        state: BaseDatePickerState,
        modifier: Modifier = Modifier,
        selectionColors: SelectionColors = colors(),
        textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        todayContentColor: Color = MaterialTheme.colorScheme.primary,
        isToday: Boolean = false,
        onClick: (() -> Unit)? = null,
        outsideDaysAlpha: Float = 0.5f,
    ) {
        val isSelected = state.isDateSelected(cell.date)
        val isSelectable = state.isDateSelectable(cell.date)
        val alpha = when {
            !isSelectable -> 0.4f
            cell.isInCurrentRange -> 1.0f
            else -> outsideDaysAlpha
        }
        val color = when {
            isSelected -> selectionColors.contentColor
            isToday -> todayContentColor
            else -> contentColor
        }
        DayCellContent(
            cell = cell,
            alpha = alpha,
            color = color,
            textStyle = textStyle,
            modifier = modifier,
            onClick = onClick,
        )
    }
}

@Composable
internal fun DayCellContent(
    cell: BaseDayCell,
    alpha: Float,
    color: Color,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    if (onClick == null) {
        Text(
            modifier = modifier.alpha(alpha),
            text = cell.date.day.toString(),
            style = textStyle,
            color = color,
        )
        return
    }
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
