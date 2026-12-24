package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Density
import epicarchitect.calendar.base.EpicRangeInfo
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges

internal fun Modifier.drawBaseRanges(
    config: BaseCalendarConfig,
    columnCount: Int,
    layers: List<Pair<BaseCalendarRanges, List<EpicRangeInfo>>>,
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
        val layersDraws = layers.map { (layer, rangeInfoList) ->
            val insetPx = layer.inset.toPx()
            val layerOutline = (layer.shape ?: config.dayShape).createOutline(
                size = Size(
                    width = (itemSize.width - insetPx * 2f).coerceAtLeast(1f),
                    height = (itemSize.height - insetPx * 2f).coerceAtLeast(1f),
                ),
                layoutDirection = layoutDirection,
                density = Density(density),
            )
            layerOutline to rangeInfoList.map { rangeInfo ->
                calculateBaseRangeDraw(
                    rangeInfo = rangeInfo,
                    color = layer.color,
                    itemSize = itemSize,
                    rowsSpacerHeightPx = rowsSpacerHeightPx,
                    columnCount = columnCount,
                    layoutDirection = layoutDirection,
                    inset = insetPx,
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
                layersDraws.forEach { (layerOutline, rangeDraws) ->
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
                                    outline = layerOutline,
                                    color = rangeDraw.color,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
