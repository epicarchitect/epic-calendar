package epicarchitect.sample.rangesTesting

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendarPageGeometry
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
        ranges.forEach { range ->
            val rangeGeometry = geometry.rangeGeometry(range) ?: return@forEach
            rangeGeometry.rects.forEach { rect ->
                drawRect(
                    color = color,
                    topLeft = rect.topLeft,
                    size = rect.size,
                )
            }
            rangeGeometry.outlineOffsets.forEach { offset ->
                drawRoundRect(
                    color = color,
                    topLeft = offset,
                    size = geometry.itemSize,
                    cornerRadius = CornerRadius(cornerPx),
                )
            }
        }
    }
}
