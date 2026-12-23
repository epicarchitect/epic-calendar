package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

data class BaseCalendarConfig(
    val rowsSpacerHeight: Dp,
    val dayOfWeekViewHeight: Dp,
    val dayViewHeight: Dp,
    val dayOfWeekShape: Shape,
    val dayShape: Shape,
    val contentPadding: PaddingValues,
    val displayOutsideDays: Boolean,
    val fixedSixWeekGrid: Boolean,
    val displayDaysOfWeek: Boolean,
) {
    init {
        require(rowsSpacerHeight >= 0.dp) { "rowsSpacerHeight must be >= 0.dp" }
        require(dayOfWeekViewHeight >= 0.dp) { "dayOfWeekViewHeight must be >= 0.dp" }
        require(dayViewHeight > 0.dp) { "dayViewHeight must be > 0.dp" }
        require(contentPadding.calculateTopPadding() >= 0.dp) {
            "contentPadding top must be >= 0.dp"
        }
        require(contentPadding.calculateBottomPadding() >= 0.dp) {
            "contentPadding bottom must be >= 0.dp"
        }
        for (layoutDirection in LayoutDirection.entries) {
            require(contentPadding.calculateLeftPadding(layoutDirection) >= 0.dp) {
                "contentPadding left must be >= 0.dp"
            }
            require(contentPadding.calculateRightPadding(layoutDirection) >= 0.dp) {
                "contentPadding right must be >= 0.dp"
            }
        }
    }
}

@Composable
fun rememberBaseCalendarConfig(
    base: BaseCalendarConfig = remember { defaultBaseCalendarConfig() },
    configure: BaseCalendarConfig.() -> BaseCalendarConfig = { this },
): BaseCalendarConfig = remember(base, configure) {
    base.configure()
}
