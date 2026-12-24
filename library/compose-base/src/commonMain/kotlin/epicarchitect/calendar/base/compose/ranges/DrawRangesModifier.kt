package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.Density
import epicarchitect.calendar.base.EpicRangeInfo
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig

internal fun Modifier.drawBaseRanges(
    config: BaseCalendarConfig,
    columnCount: Int,
    layers: List<Pair<Color, List<EpicRangeInfo>>>,
): Modifier {
    if (layers.isEmpty()) return this

    return drawWithCache {
        val contentPaddingTopPx = config.contentPadding.calculateTopPadding().toPx()
        val contentPaddingLeftPx = config.contentPadding.calculateLeftPadding(layoutDirection).toPx()
        val contentPaddingRightPx = config.contentPadding.calculateRightPadding(layoutDirection).toPx()
        val contentPaddingBottomPx = config.contentPadding.calculateBottomPadding().toPx()
        val dayOfWeekHeightPx = config.dayOfWeekViewHeight.toPx()
        val dayViewHeightPx = config.dayViewHeight.toPx()
        val rowsSpacerHeightPx = config.rowsSpacerHeight.toPx()
        val itemSize = Size(
            width = (size.width - contentPaddingLeftPx - contentPaddingRightPx) / columnCount.toFloat(),
            height = dayViewHeightPx,
        )
        val itemShapeOutline = config.dayShape.createOutline(
            size = itemSize,
            layoutDirection = layoutDirection,
            density = Density(density),
        )

        onDrawBehind {
            inset(
                top = if (config.displayDaysOfWeek) {
                    contentPaddingTopPx + dayOfWeekHeightPx + rowsSpacerHeightPx
                } else {
                    contentPaddingTopPx
                },
                bottom = contentPaddingBottomPx,
                left = contentPaddingLeftPx,
                right = contentPaddingRightPx,
            ) {
                layers.forEach { (color, rangeInfoList) ->
                    rangeInfoList.forEach { info ->
                        drawBaseRange(
                            rangeInfo = info,
                            color = color,
                            itemSize = itemSize,
                            rowsSpacerHeightPx = rowsSpacerHeightPx,
                            columnCount = columnCount,
                            layoutDirection = layoutDirection,
                            itemShapeOutline = itemShapeOutline,
                        )
                    }
                }
            }
        }
    }
}
