package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.LayoutDirection
import epicarchitect.calendar.base.EpicRangeInfo

internal fun DrawScope.drawBaseRange(
    rangeInfo: EpicRangeInfo,
    color: Color,
    itemSize: Size,
    rowsSpacerHeightPx: Float,
    columnCount: Int,
    layoutDirection: LayoutDirection,
    itemShapeOutline: Outline,
) {
    calculateBaseRangeRects(
        rangeInfo = rangeInfo,
        itemSize = itemSize,
        rowsSpacerHeightPx = rowsSpacerHeightPx,
        columnCount = columnCount,
        layoutDirection = layoutDirection,
    ).forEach { rect ->
        drawRect(
            color = color,
            topLeft = rect.topLeft,
            size = rect.size,
        )
    }

    val rowHeight = itemSize.height + rowsSpacerHeightPx

    if (rangeInfo.isStartInGrid) {
        translate(
            left = visualColumn(
                column = rangeInfo.startCoordinates.x,
                columnCount = columnCount,
                layoutDirection = layoutDirection,
            ) * itemSize.width,
            top = rangeInfo.startCoordinates.y * rowHeight,
        ) {
            drawOutline(
                outline = itemShapeOutline,
                color = color,
            )
        }
    }

    if (rangeInfo.isEndInGrid) {
        translate(
            left = visualColumn(
                column = rangeInfo.endCoordinates.x,
                columnCount = columnCount,
                layoutDirection = layoutDirection,
            ) * itemSize.width,
            top = rangeInfo.endCoordinates.y * rowHeight,
        ) {
            drawOutline(
                outline = itemShapeOutline,
                color = color,
            )
        }
    }
}

internal fun calculateBaseRangeRects(
    rangeInfo: EpicRangeInfo,
    itemSize: Size,
    rowsSpacerHeightPx: Float,
    columnCount: Int,
    layoutDirection: LayoutDirection,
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
            ),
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

    return rects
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
