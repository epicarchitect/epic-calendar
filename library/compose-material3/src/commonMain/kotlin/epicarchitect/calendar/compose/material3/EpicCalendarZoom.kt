package epicarchitect.calendar.compose.material3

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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState
import epicarchitect.calendar.base.defaultBaseCalendarZoom

typealias EpicCalendarZoom = BaseCalendarZoom

@Immutable
data class EpicZoomSwitcherColors(
    val selectedContainerColor: Color,
    val selectedContentColor: Color,
    val containerColor: Color,
    val contentColor: Color,
)

object EpicCalendarZoomSwitcherDefaults {

    @Composable
    fun colors(
        selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
        selectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
        containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    ): EpicZoomSwitcherColors = EpicZoomSwitcherColors(
        selectedContainerColor = selectedContainerColor,
        selectedContentColor = selectedContentColor,
        containerColor = containerColor,
        contentColor = contentColor,
    )

    fun label(mode: EpicCalendarMode): String = when (mode) {
        EpicCalendarMode.Month -> "Month"

        is EpicCalendarMode.Weeks -> if (mode.count == 1) {
            "Week"
        } else {
            "${mode.count} weeks"
        }

        is EpicCalendarMode.Days -> if (mode.count == 1) {
            "Day"
        } else {
            "${mode.count} days"
        }
    }
}

@Composable
fun EpicCalendarZoomSwitcher(
    state: BaseCalendarState,
    modifier: Modifier = Modifier,
    zoom: EpicCalendarZoom = remember { defaultBaseCalendarZoom() },
    colors: EpicZoomSwitcherColors = EpicCalendarZoomSwitcherDefaults.colors(),
    modeLabel: (EpicCalendarMode) -> String = { mode ->
        EpicCalendarZoomSwitcherDefaults.label(mode)
    },
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        zoom.modes.forEach { mode ->
            val isSelected = state.mode == mode
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isSelected) {
                            colors.selectedContainerColor
                        } else {
                            colors.containerColor
                        },
                    )
                    .clickable {
                        state.mode = mode
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = modeLabel(mode),
                    color = if (isSelected) {
                        colors.selectedContentColor
                    } else {
                        colors.contentColor
                    },
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
