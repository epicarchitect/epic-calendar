package io.github.epicarchitect.calendar.compose.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendarState
import io.github.epicarchitect.calendar.compose.base.BaseCalendarZoom
import io.github.epicarchitect.calendar.compose.base.CalendarMode

@Composable
fun CalendarZoomSwitcher(
    state: BaseCalendarState,
    zoom: BaseCalendarZoom,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val selectedMode = state.mode
    val modes = if (selectedMode in zoom.modes) {
        zoom.modes
    } else {
        listOf(selectedMode) + zoom.modes
    }
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        modes.forEach { mode ->
            val isSelected = selectedMode == mode
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            colorScheme.primary
                        } else {
                            colorScheme.secondaryContainer
                        },
                    )
                    .clickable {
                        state.mode = mode
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = modeLabel(mode = mode),
                    color = if (isSelected) {
                        colorScheme.onPrimary
                    } else {
                        colorScheme.onSecondaryContainer
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

internal fun modeLabel(mode: CalendarMode): String = when (mode) {
    CalendarMode.Month -> "Month"
    is CalendarMode.Weeks -> if (mode.count == 1) "Week" else "${mode.count} weeks"
    is CalendarMode.Days -> if (mode.count == 1) "Day" else "${mode.count} days"
}
