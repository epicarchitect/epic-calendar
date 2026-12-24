package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import epicarchitect.calendar.base.EpicRangeInfo

internal data class DrawRange(
    val color: Color,
    val rects: List<Rect>,
    val outlineOffsets: List<Offset>,
)

internal fun calculateBaseRangeDraw(
    rangeInfo: EpicRangeInfo,
    color: Color,
    itemSize: Size,
    rowsSpacerHeightPx: Float,
    columnCount: Int,
    layoutDirection: LayoutDirection,
    inset: Float = 0f,
): DrawRange {
    val rowHeight = itemSize.height + rowsSpacerHeightPx
    val outlineOffsets = buildList {
        if (rangeInfo.isStartInGrid) {
            add(
                Offset(
                    x = visualColumn(
                        column = rangeInfo.startCoordinates.x,
                        columnCount = columnCount,
                        layoutDirection = layoutDirection,
                    ) * itemSize.width + inset,
                    y = rangeInfo.startCoordinates.y * rowHeight + inset,
                ),
            )
        }
        if (rangeInfo.isEndInGrid) {
            add(
                Offset(
                    x = visualColumn(
                        column = rangeInfo.endCoordinates.x,
                        columnCount = columnCount,
                        layoutDirection = layoutDirection,
                    ) * itemSize.width + inset,
                    y = rangeInfo.endCoordinates.y * rowHeight + inset,
                ),
            )
        }
    }

    return DrawRange(
        color = color,
        rects = calculateBaseRangeRects(
            rangeInfo = rangeInfo,
            itemSize = itemSize,
            rowsSpacerHeightPx = rowsSpacerHeightPx,
            columnCount = columnCount,
            layoutDirection = layoutDirection,
            inset = inset,
        ),
        outlineOffsets = outlineOffsets,
    )
}

internal fun calculateBaseRangeRects(
    rangeInfo: EpicRangeInfo,
    itemSize: Size,
    rowsSpacerHeightPx: Float,
    columnCount: Int,
    layoutDirection: LayoutDirection,
    inset: Float = 0f,
): List<Rect> {
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val gridWidth = itemSize.width * columnCount

    val startCellX = visualColumn(
        column = rangeInfo.startCoordinates.x,
        columnCount = columnCount,
        layoutDirection = layoutDirection,
    ) * itemSize.width
    val endCellX = visualColumn(
        column = rangeInfo.endCoordinates.x,
        columnCount = columnCount,
        layoutDirection = layoutDirection,
    ) * itemSize.width

    val startX = when {
        rangeInfo.isStartInGrid -> startCellX + itemSize.width / 2f
        isRtl -> startCellX + itemSize.width
        else -> startCellX
    }
    val endX = when {
        rangeInfo.isEndInGrid -> endCellX + itemSize.width / 2f
        isRtl -> endCellX
        else -> endCellX + itemSize.width
    }

    val rowHeight = itemSize.height + rowsSpacerHeightPx
    val startRow = rangeInfo.startCoordinates.y
    val endRow = rangeInfo.endCoordinates.y
    val startY = startRow * rowHeight
    val endY = endRow * rowHeight

    if (startRow == endRow) {
        return listOf(
            Rect(
                left = minOf(a = startX, b = endX),
                top = startY,
                right = maxOf(a = startX, b = endX),
                bottom = startY + itemSize.height,
            ).withInset(inset),
        )
    }

    val rects = mutableListOf<Rect>()

    rects += if (isRtl) {
        Rect(
            left = 0f,
            top = startY,
            right = startX,
            bottom = startY + itemSize.height,
        )
    } else {
        Rect(
            left = startX,
            top = startY,
            right = gridWidth,
            bottom = startY + itemSize.height,
        )
    }

    for (row in startRow + 1 until endRow) {
        val top = row * rowHeight
        rects += Rect(
            left = 0f,
            top = top,
            right = gridWidth,
            bottom = top + itemSize.height,
        )
    }

    rects += if (isRtl) {
        Rect(
            left = endX,
            top = endY,
            right = gridWidth,
            bottom = endY + itemSize.height,
        )
    } else {
        Rect(
            left = 0f,
            top = endY,
            right = endX,
            bottom = endY + itemSize.height,
        )
    }

    return rects.map { it.withInset(inset) }
}

private fun Rect.withInset(inset: Float): Rect {
    if (inset <= 0f) return this
    val newWidth = maxOf(a = 1f, b = width - inset * 2f)
    val newHeight = maxOf(a = 1f, b = height - inset * 2f)
    val dx = (width - newWidth) / 2f
    val dy = (height - newHeight) / 2f
    return Rect(
        left = left + dx,
        top = top + dy,
        right = right - dx,
        bottom = bottom - dy,
    )
}

private fun visualColumn(
    column: Int,
    columnCount: Int,
    layoutDirection: LayoutDirection,
): Int = if (layoutDirection == LayoutDirection.Rtl) {
    columnCount - 1 - column
} else {
    column
}
