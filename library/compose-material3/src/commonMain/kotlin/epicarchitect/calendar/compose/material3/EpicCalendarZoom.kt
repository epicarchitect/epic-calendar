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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.compose.calendar.BaseCalendarState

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

    fun label(mode: EpicCalendarMode): String = label(
        mode = mode,
        locale = Locale("en"),
    )

    fun label(
        mode: EpicCalendarMode,
        locale: Locale,
    ): String = when (mode) {
        EpicCalendarMode.Month -> label(
            language = locale.language,
            english = "Month",
            russian = "Месяц",
        )

        is EpicCalendarMode.Weeks -> when {
            mode.count == 1 -> label(
                language = locale.language,
                english = "Week",
                russian = "Неделя",
            )

            else -> label(
                language = locale.language,
                english = "${mode.count} weeks",
                russian = "${mode.count} ${
                    russianPlural(
                        count = mode.count,
                        one = "неделя",
                        few = "недели",
                        many = "недель",
                    )
                }",
            )
        }

        is EpicCalendarMode.Days -> when {
            mode.count == 1 -> label(
                language = locale.language,
                english = "Day",
                russian = "День",
            )

            else -> label(
                language = locale.language,
                english = "${mode.count} days",
                russian = "${mode.count} ${
                    russianPlural(
                        count = mode.count,
                        one = "день",
                        few = "дня",
                        many = "дней",
                    )
                }",
            )
        }
    }
}

private fun label(
    language: String,
    english: String,
    russian: String,
): String = if (language.substringBefore('-').lowercase() == "ru") russian else english

private fun russianPlural(
    count: Int,
    one: String,
    few: String,
    many: String,
): String {
    val mod10 = count % 10
    val mod100 = count % 100
    return when {
        mod10 == 1 && mod100 != 11 -> one
        mod10 in 2..4 && mod100 !in 12..14 -> few
        else -> many
    }
}

internal fun zoomSwitcherModes(
    zoom: EpicCalendarZoom,
    selectedMode: EpicCalendarMode,
): List<EpicCalendarMode> = if (selectedMode in zoom.modes) {
    zoom.modes
} else {
    listOf(selectedMode) + zoom.modes
}

@Composable
fun EpicCalendarZoomSwitcher(
    state: BaseCalendarState,
    zoom: EpicCalendarZoom,
    modifier: Modifier = Modifier,
    colors: EpicZoomSwitcherColors = EpicCalendarZoomSwitcherDefaults.colors(),
    modeLabel: ((EpicCalendarMode) -> String)? = null,
) {
    val locale = LocalLocale.current
    val resolvedModeLabel: (EpicCalendarMode) -> String = modeLabel ?: { mode ->
        EpicCalendarZoomSwitcherDefaults.label(mode = mode, locale = locale)
    }
    val selectedMode = state.mode
    val modes = zoomSwitcherModes(zoom = zoom, selectedMode = selectedMode)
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
                    text = resolvedModeLabel(mode),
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
