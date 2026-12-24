package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import epicarchitect.calendar.base.EpicGridCoordinates
import epicarchitect.calendar.base.EpicRangeInfo
import kotlin.test.Test
import kotlin.test.assertEquals

class DrawRangeTest {

    private val itemSize = Size(width = 10f, height = 20f)

    @Test
    fun ltrSingleRowUnchanged() {
        val rects = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Ltr,
        )

        assertEquals(listOf(Rect(left = 5f, top = 0f, right = 25f, bottom = 20f)), rects)
    }

    @Test
    fun rtlSingleRowMirrorsColumns() {
        val rects = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Rtl,
        )

        assertEquals(listOf(Rect(left = 45f, top = 0f, right = 65f, bottom = 20f)), rects)
    }

    @Test
    fun rtlClippedRangeUsesMirroredEdges() {
        val clippedAtStart = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = false,
                isEndInGrid = true,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Rtl,
        )

        assertEquals(listOf(Rect(left = 45f, top = 0f, right = 70f, bottom = 20f)), clippedAtStart)

        val clippedAtEnd = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 4, y = 0),
                end = EpicGridCoordinates(x = 6, y = 0),
                isStartInGrid = true,
                isEndInGrid = false,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Rtl,
        )

        assertEquals(listOf(Rect(left = 0f, top = 0f, right = 25f, bottom = 20f)), clippedAtEnd)
    }

    @Test
    fun rtlMultiRowSpansRowsCorrectly() {
        val rects = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 3, y = 0),
                end = EpicGridCoordinates(x = 2, y = 2),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Rtl,
        )

        assertEquals(
            listOf(
                Rect(left = 0f, top = 0f, right = 35f, bottom = 20f),
                Rect(left = 0f, top = 20f, right = 70f, bottom = 40f),
                Rect(left = 45f, top = 40f, right = 70f, bottom = 60f),
            ),
            rects,
        )
    }

    @Test
    fun baseRangeDrawCachesRectsAndOutlineOffsets() {
        val color = Color.Red
        val draw = calculateBaseRangeDraw(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 1),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            color = color,
            itemSize = itemSize,
            rowsSpacerHeightPx = 5f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Ltr,
        )

        assertEquals(color, draw.color)
        assertEquals(
            listOf(
                Rect(left = 5f, top = 0f, right = 70f, bottom = 20f),
                Rect(left = 0f, top = 25f, right = 25f, bottom = 45f),
            ),
            draw.rects,
        )
        assertEquals(
            listOf(
                Offset(x = 0f, y = 0f),
                Offset(x = 20f, y = 25f),
            ),
            draw.outlineOffsets,
        )
    }

    @Test
    fun baseRangeDrawSkipsOutlineOffsetsOutsideGrid() {
        val draw = calculateBaseRangeDraw(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = false,
                isEndInGrid = false,
            ),
            color = Color.Blue,
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Rtl,
        )

        assertEquals(
            listOf(Rect(left = 40f, top = 0f, right = 70f, bottom = 20f)),
            draw.rects,
        )
        assertEquals(emptyList(), draw.outlineOffsets)
    }

    @Test
    fun insetShrinksRectsAndOffsetsOutlines() {
        val draw = calculateBaseRangeDraw(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            color = Color.Red,
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Ltr,
            inset = 2f,
        )

        assertEquals(
            listOf(Rect(left = 7f, top = 2f, right = 23f, bottom = 18f)),
            draw.rects,
        )
        assertEquals(
            listOf(
                Offset(x = 2f, y = 2f),
                Offset(x = 22f, y = 2f),
            ),
            draw.outlineOffsets,
        )
    }

    @Test
    fun largeInsetClampsRectSizeToOnePixel() {
        val rects = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Ltr,
            inset = 20f,
        )

        val rect = rects.single()
        assertEquals(1f, rect.width)
        assertEquals(1f, rect.height)
        assertEquals(15f, rect.center.x)
        assertEquals(10f, rect.center.y)
    }

    @Test
    fun rtlInsetMirrorsColumns() {
        val rects = calculateBaseRangeRects(
            rangeInfo = rangeInfo(
                start = EpicGridCoordinates(x = 0, y = 0),
                end = EpicGridCoordinates(x = 2, y = 0),
                isStartInGrid = true,
                isEndInGrid = true,
            ),
            itemSize = itemSize,
            rowsSpacerHeightPx = 0f,
            columnCount = 7,
            layoutDirection = LayoutDirection.Rtl,
            inset = 2f,
        )

        assertEquals(listOf(Rect(left = 47f, top = 2f, right = 63f, bottom = 18f)), rects)
    }

    private fun rangeInfo(
        start: EpicGridCoordinates,
        end: EpicGridCoordinates,
        isStartInGrid: Boolean,
        isEndInGrid: Boolean,
    ) = EpicRangeInfo(
        startCoordinates = start,
        endCoordinates = end,
        isStartInGrid = isStartInGrid,
        isEndInGrid = isEndInGrid,
    )
}
