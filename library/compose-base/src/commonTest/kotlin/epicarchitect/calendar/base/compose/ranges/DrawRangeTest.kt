package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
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
