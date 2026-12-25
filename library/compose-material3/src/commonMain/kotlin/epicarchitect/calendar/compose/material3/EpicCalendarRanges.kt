package epicarchitect.calendar.compose.material3

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendarPageGeometry
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

data class EpicCalendarRanges(
    val values: List<ClosedRange<LocalDate>>,
    val color: Color,
    val shape: Shape? = null,
    val inset: Dp = 0.dp,
) {
    init {
        values.forEach { range ->
            require(range.start <= range.endInclusive) {
                "range start must be <= endInclusive"
            }
        }
        require(inset >= 0.dp) { "inset must be >= 0.dp" }
    }
}

typealias EpicCalendarRangesProvider = (ClosedRange<LocalDate>) -> List<EpicCalendarRanges>

internal data class EpicRangeGeometry(
    val rects: List<Rect>,
    val outlineOffsets: List<Offset>,
)

internal fun BaseCalendarPageGeometry.rangeGeometry(range: ClosedRange<LocalDate>): EpicRangeGeometry? {
    require(range.start <= range.endInclusive) {
        "range startDate must be <= endDate"
    }

    val visible = if (displayOutsideDays) pageDateRange else currentRange
    if (range.start > visible.endInclusive || range.endInclusive < visible.start) return null

    val clippedStart = maxOf(a = range.start, b = visible.start)
    val clippedEnd = minOf(a = range.endInclusive, b = visible.endInclusive)
    val startCell = requireNotNull(cellRect(clippedStart)) { "start date is outside page" }
    val endCell = requireNotNull(cellRect(clippedEnd)) { "end date is outside page" }
    val isStartInGrid = range.start >= visible.start
    val isEndInGrid = range.endInclusive <= visible.endInclusive
    val startX = startEdgeX(cell = startCell, isInGrid = isStartInGrid)
    val endX = endEdgeX(cell = endCell, isInGrid = isEndInGrid)
    val rects = if (startCell.top == endCell.top) {
        listOf(
            Rect(
                left = minOf(a = startX, b = endX),
                top = startCell.top,
                right = maxOf(a = startX, b = endX),
                bottom = startCell.bottom,
            ),
        )
    } else {
        multiRowRects(
            startCell = startCell,
            endCell = endCell,
            startX = startX,
            endX = endX,
            startRow = pageDateRange.start.daysUntil(clippedStart) / columnCount,
            endRow = pageDateRange.start.daysUntil(clippedEnd) / columnCount,
        )
    }

    return EpicRangeGeometry(
        rects = rects,
        outlineOffsets = buildList {
            if (isStartInGrid) add(startCell.topLeft)
            if (isEndInGrid) add(endCell.topLeft)
        },
    )
}

private fun BaseCalendarPageGeometry.startEdgeX(
    cell: Rect,
    isInGrid: Boolean,
): Float {
    val offset = when {
        isInGrid -> itemSize.width / 2f
        layoutDirection == LayoutDirection.Rtl -> itemSize.width
        else -> 0f
    }
    return cell.left + offset
}

private fun BaseCalendarPageGeometry.endEdgeX(
    cell: Rect,
    isInGrid: Boolean,
): Float {
    val offset = when {
        isInGrid -> itemSize.width / 2f
        layoutDirection == LayoutDirection.Rtl -> 0f
        else -> itemSize.width
    }
    return cell.left + offset
}

private fun BaseCalendarPageGeometry.multiRowRects(
    startCell: Rect,
    endCell: Rect,
    startX: Float,
    endX: Float,
    startRow: Int,
    endRow: Int,
): List<Rect> {
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val gridWidth = itemSize.width * columnCount
    val firstCell = requireNotNull(cellRect(dates.first())) { "page dates are empty" }
    val gridLeft = if (isRtl) firstCell.right - gridWidth else firstCell.left
    val gridRight = gridLeft + gridWidth
    val rowHeight = itemSize.height + rowsSpacerHeight
    return buildList {
        add(
            if (isRtl) {
                Rect(
                    left = gridLeft,
                    top = startCell.top,
                    right = startX,
                    bottom = startCell.bottom,
                )
            } else {
                Rect(
                    left = startX,
                    top = startCell.top,
                    right = gridRight,
                    bottom = startCell.bottom,
                )
            },
        )
        for (row in startRow + 1 until endRow) {
            val top = firstCell.top + row * rowHeight
            add(
                Rect(
                    left = gridLeft,
                    top = top,
                    right = gridRight,
                    bottom = top + itemSize.height,
                ),
            )
        }
        add(
            if (isRtl) {
                Rect(
                    left = endX,
                    top = endCell.top,
                    right = gridRight,
                    bottom = endCell.bottom,
                )
            } else {
                Rect(
                    left = gridLeft,
                    top = endCell.top,
                    right = endX,
                    bottom = endCell.bottom,
                )
            },
        )
    }
}
