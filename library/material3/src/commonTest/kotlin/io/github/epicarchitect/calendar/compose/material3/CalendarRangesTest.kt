package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageGeometry
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class CalendarRangesTest {

    @Test
    fun invertedRangeThrows() {
        assertFailsWith<IllegalArgumentException> {
            CalendarRanges(
                values = listOf(LocalDate(2024, 2, 10)..LocalDate(2024, 2, 5)),
                color = Color.Blue,
            )
        }
    }

    @Test
    fun negativeInsetThrows() {
        assertFailsWith<IllegalArgumentException> {
            CalendarRanges(
                values = listOf(LocalDate(2024, 2, 5)..LocalDate(2024, 2, 10)),
                color = Color.Blue,
                inset = (-1).dp,
            )
        }
    }

    @Test
    fun insetShrinksRectsAndOffsetsOutlines() {
        val geometry = RangeGeometry(
            rects = listOf(Rect(left = 5f, top = 0f, right = 25f, bottom = 20f)),
            outlineOffsets = listOf(Offset(x = 0f, y = 0f), Offset(x = 20f, y = 0f)),
        )

        val insetGeometry = withInset(geometry = geometry, insetPx = 2f)

        assertEquals(
            expected = listOf(Rect(left = 7f, top = 2f, right = 23f, bottom = 18f)),
            actual = insetGeometry.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 2f, y = 2f), Offset(x = 22f, y = 2f)),
            actual = insetGeometry.outlineOffsets,
        )
    }

    @Test
    fun largeInsetClampsRectSizeToOnePixel() {
        val geometry = RangeGeometry(
            rects = listOf(Rect(left = 45f, top = 0f, right = 65f, bottom = 20f)),
            outlineOffsets = emptyList(),
        )

        val rect = withInset(geometry = geometry, insetPx = 20f).rects.single()

        assertEquals(expected = 1f, actual = rect.width)
        assertEquals(expected = 1f, actual = rect.height)
        assertEquals(expected = 55f, actual = rect.center.x)
        assertEquals(expected = 10f, actual = rect.center.y)
    }

    @Test
    fun zeroInsetKeepsGeometryUnchanged() {
        val geometry = RangeGeometry(
            rects = listOf(Rect(left = 45f, top = 0f, right = 65f, bottom = 20f)),
            outlineOffsets = listOf(Offset(x = 45f, y = 0f)),
        )

        assertEquals(expected = geometry, actual = withInset(geometry = geometry, insetPx = 0f))
    }

    @Test
    fun ltrSingleRowRangeHasRectsAndOutlineOffsets() {
        val range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 7)

        val geometry = rangeGeometry(geometry = februaryGeometry(), range = range)

        assertEquals(
            expected = listOf(Rect(left = 5f, top = 20f, right = 25f, bottom = 40f)),
            actual = geometry?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 0f, y = 20f), Offset(x = 20f, y = 20f)),
            actual = geometry?.outlineOffsets,
        )
    }

    @Test
    fun rtlSingleRowRangeMirrorsColumns() {
        val range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 7)

        val geometry = rangeGeometry(
            geometry = februaryGeometry(layoutDirection = LayoutDirection.Rtl),
            range = range,
        )

        assertEquals(
            expected = listOf(Rect(left = 45f, top = 20f, right = 65f, bottom = 40f)),
            actual = geometry?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 60f, y = 20f), Offset(x = 40f, y = 20f)),
            actual = geometry?.outlineOffsets,
        )
    }

    @Test
    fun rangeGeometryIncludesContentPaddingAndWeekHeader() {
        val geometry = rangeGeometry(
            geometry = pageGeometry(
                pageDateRange = LocalDate(2024, 1, 29)..LocalDate(2024, 3, 10),
                currentRange = LocalDate(2024, 2, 1)..LocalDate(2024, 2, 29),
                columnCount = 7,
                rowsSpacerHeight = 2f,
                gridOrigin = Offset(x = 4f, y = 15f),
            ),
            range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 7),
        )

        assertEquals(
            expected = listOf(Rect(left = 9f, top = 37f, right = 29f, bottom = 57f)),
            actual = geometry?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 4f, y = 37f), Offset(x = 24f, y = 37f)),
            actual = geometry?.outlineOffsets,
        )
    }

    @Test
    fun rtlMultiRowRangeSpansRows() {
        val range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 21)

        val geometry = rangeGeometry(
            geometry = februaryGeometry(layoutDirection = LayoutDirection.Rtl),
            range = range,
        )

        assertEquals(
            expected = listOf(
                Rect(left = 0f, top = 20f, right = 65f, bottom = 40f),
                Rect(left = 0f, top = 40f, right = 70f, bottom = 60f),
                Rect(left = 45f, top = 60f, right = 70f, bottom = 80f),
            ),
            actual = geometry?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 60f, y = 20f), Offset(x = 40f, y = 60f)),
            actual = geometry?.outlineOffsets,
        )
    }

    @Test
    fun rangeIsClippedWhenOutsideDaysHidden() {
        val geometry = februaryGeometry(displayOutsideDays = false)

        val clippedBoth = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 1, 30)..LocalDate(2024, 3, 5),
        )
        assertEquals(
            expected = listOf(
                Rect(left = 30f, top = 0f, right = 70f, bottom = 20f),
                Rect(left = 0f, top = 20f, right = 70f, bottom = 40f),
                Rect(left = 0f, top = 40f, right = 70f, bottom = 60f),
                Rect(left = 0f, top = 60f, right = 70f, bottom = 80f),
                Rect(left = 0f, top = 80f, right = 40f, bottom = 100f),
            ),
            actual = clippedBoth?.rects,
        )
        assertEquals(expected = emptyList(), actual = clippedBoth?.outlineOffsets)

        val clippedStart = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 1, 1)..LocalDate(2024, 2, 7),
        )
        assertEquals(
            expected = listOf(
                Rect(left = 30f, top = 0f, right = 70f, bottom = 20f),
                Rect(left = 0f, top = 20f, right = 25f, bottom = 40f),
            ),
            actual = clippedStart?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 20f, y = 20f)),
            actual = clippedStart?.outlineOffsets,
        )
    }

    @Test
    fun rangeGeometryReturnsNullWhenOutsideVisibleGrid() {
        val displayed = februaryGeometry(displayOutsideDays = true)
        assertNull(rangeGeometry(geometry = displayed, range = LocalDate(2024, 1, 1)..LocalDate(2024, 1, 28)))
        assertNull(rangeGeometry(geometry = displayed, range = LocalDate(2024, 3, 11)..LocalDate(2024, 3, 20)))

        val hidden = februaryGeometry(displayOutsideDays = false)
        assertNull(rangeGeometry(geometry = hidden, range = LocalDate(2024, 1, 29)..LocalDate(2024, 1, 31)))
        assertNull(rangeGeometry(geometry = hidden, range = LocalDate(2024, 3, 1)..LocalDate(2024, 3, 10)))
        assertNull(rangeGeometry(geometry = hidden, range = LocalDate(2024, 1, 1)..LocalDate(2024, 1, 20)))
        assertNull(rangeGeometry(geometry = hidden, range = LocalDate(2024, 4, 1)..LocalDate(2024, 4, 5)))
    }

    @Test
    fun displayedOutsideDaysUseLayoutCoordinates() {
        val geometry = rangeGeometry(
            geometry = februaryGeometry(displayOutsideDays = true),
            range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 10),
        )

        assertEquals(
            expected = listOf(Rect(left = 5f, top = 20f, right = 55f, bottom = 40f)),
            actual = geometry?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 0f, y = 20f), Offset(x = 50f, y = 20f)),
            actual = geometry?.outlineOffsets,
        )
    }

    @Test
    fun displayedOutsideDaysClipRangeAndSetFlags() {
        val geometry = februaryGeometry(displayOutsideDays = true)

        val clippedAtStart = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 1, 20)..LocalDate(2024, 2, 10),
        )
        assertEquals(
            expected = listOf(
                Rect(left = 0f, top = 0f, right = 70f, bottom = 20f),
                Rect(left = 0f, top = 20f, right = 55f, bottom = 40f),
            ),
            actual = clippedAtStart?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 50f, y = 20f)),
            actual = clippedAtStart?.outlineOffsets,
        )

        val clippedAtEnd = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 2, 20)..LocalDate(2024, 3, 20),
        )
        assertEquals(
            expected = listOf(
                Rect(left = 15f, top = 60f, right = 70f, bottom = 80f),
                Rect(left = 0f, top = 80f, right = 70f, bottom = 100f),
                Rect(left = 0f, top = 100f, right = 70f, bottom = 120f),
            ),
            actual = clippedAtEnd?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 10f, y = 60f)),
            actual = clippedAtEnd?.outlineOffsets,
        )
    }

    @Test
    fun hiddenOutsideDaysClipToCurrentRangeAndKeepLayoutCoordinates() {
        val geometry = februaryGeometry(displayOutsideDays = false)

        val insideRange = rangeGeometry(geometry = geometry, range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 10))
        assertEquals(
            expected = listOf(Rect(left = 5f, top = 20f, right = 55f, bottom = 40f)),
            actual = insideRange?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 0f, y = 20f), Offset(x = 50f, y = 20f)),
            actual = insideRange?.outlineOffsets,
        )

        val clippedAtStart = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 1, 30)..LocalDate(2024, 2, 2),
        )
        assertEquals(
            expected = listOf(Rect(left = 30f, top = 0f, right = 45f, bottom = 20f)),
            actual = clippedAtStart?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 40f, y = 0f)),
            actual = clippedAtStart?.outlineOffsets,
        )

        val clippedAtEnd = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 2, 28)..LocalDate(2024, 3, 2),
        )
        assertEquals(
            expected = listOf(Rect(left = 25f, top = 80f, right = 40f, bottom = 100f)),
            actual = clippedAtEnd?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 20f, y = 80f)),
            actual = clippedAtEnd?.outlineOffsets,
        )
    }

    @Test
    fun threeColumnPageUsesColumnCountForCoordinatesAndClipping() {
        val geometry = pageGeometry(
            pageDateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 9),
            currentRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 9),
            columnCount = 3,
        )

        val inside = rangeGeometry(geometry = geometry, range = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 9))
        assertEquals(
            expected = listOf(Rect(left = 5f, top = 0f, right = 25f, bottom = 20f)),
            actual = inside?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 0f, y = 0f), Offset(x = 20f, y = 0f)),
            actual = inside?.outlineOffsets,
        )

        val clippedBothSides = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 2, 6)..LocalDate(2024, 2, 10),
        )
        assertEquals(
            expected = listOf(Rect(left = 0f, top = 0f, right = 30f, bottom = 20f)),
            actual = clippedBothSides?.rects,
        )
        assertEquals(expected = emptyList(), actual = clippedBothSides?.outlineOffsets)

        val clippedAtEnd = rangeGeometry(
            geometry = geometry,
            range = LocalDate(2024, 2, 8)..LocalDate(2024, 2, 10),
        )
        assertEquals(
            expected = listOf(Rect(left = 15f, top = 0f, right = 30f, bottom = 20f)),
            actual = clippedAtEnd?.rects,
        )
        assertEquals(
            expected = listOf(Offset(x = 10f, y = 0f)),
            actual = clippedAtEnd?.outlineOffsets,
        )
    }

    private fun februaryGeometry(
        displayOutsideDays: Boolean = true,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    ): BaseCalendarPageGeometry = pageGeometry(
        pageDateRange = LocalDate(2024, 1, 29)..LocalDate(2024, 3, 10),
        currentRange = LocalDate(2024, 2, 1)..LocalDate(2024, 2, 29),
        columnCount = 7,
        layoutDirection = layoutDirection,
        displayOutsideDays = displayOutsideDays,
    )

    private fun pageGeometry(
        pageDateRange: ClosedRange<LocalDate>,
        currentRange: ClosedRange<LocalDate>,
        columnCount: Int,
        itemSize: Size = Size(width = 10f, height = 20f),
        rowsSpacerHeight: Float = 0f,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        displayOutsideDays: Boolean = true,
        gridOrigin: Offset = Offset.Zero,
    ): BaseCalendarPageGeometry = BaseCalendarPageGeometry(
        pageDateRange = pageDateRange,
        currentRange = currentRange,
        columnCount = columnCount,
        itemSize = itemSize,
        rowsSpacerHeight = rowsSpacerHeight,
        layoutDirection = layoutDirection,
        displayOutsideDays = displayOutsideDays,
        gridOrigin = gridOrigin,
    )
}
