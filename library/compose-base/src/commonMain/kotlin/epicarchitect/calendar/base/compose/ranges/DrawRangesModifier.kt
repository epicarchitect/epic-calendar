package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.translate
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
        val rangeDraws = layers.flatMap { (color, rangeInfoList) ->
            rangeInfoList.map { rangeInfo ->
                calculateBaseRangeDraw(
                    rangeInfo = rangeInfo,
                    color = color,
                    itemSize = itemSize,
                    rowsSpacerHeightPx = rowsSpacerHeightPx,
                    columnCount = columnCount,
                    layoutDirection = layoutDirection,
                )
            }
        }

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
                rangeDraws.forEach { rangeDraw ->
                    rangeDraw.rects.forEach { rect ->
                        drawRect(
                            color = rangeDraw.color,
                            topLeft = rect.topLeft,
                            size = rect.size,
                        )
                    }
                    rangeDraw.outlineOffsets.forEach { offset ->
                        translate(
                            left = offset.x,
                            top = offset.y,
                        ) {
                            drawOutline(
                                outline = itemShapeOutline,
                                color = rangeDraw.color,
                            )
                        }
                    }
                }
            }
        }
    }
}
