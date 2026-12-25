package io.github.epicarchitect.calendar.compose.sample.rangesTesting

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageGeometry
import kotlinx.datetime.LocalDate

@Composable
fun RangesBackground(
    ranges: List<ClosedRange<LocalDate>>,
    geometry: BaseCalendarPageGeometry,
    color: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
) {
    Canvas(modifier = modifier) {
        val cornerPx = cornerRadius.toPx()
        val visibleDates = geometry.dates.filter { date ->
            geometry.displayOutsideDays || date in geometry.currentRange
        }
        for (range in ranges) {
            for (date in visibleDates) {
                if (date < range.start || date > range.endInclusive) continue
                val rect = requireNotNull(geometry.cellRect(date))
                drawRoundRect(
                    color = color,
                    topLeft = rect.topLeft,
                    size = rect.size,
                    cornerRadius = CornerRadius(cornerPx),
                )
            }
        }
    }
}
