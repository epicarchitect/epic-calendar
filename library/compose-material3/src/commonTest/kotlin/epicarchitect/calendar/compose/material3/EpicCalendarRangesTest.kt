package epicarchitect.calendar.compose.material3

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRangeGeometry
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EpicCalendarRangesTest {

    @Test
    fun invertedRangeThrows() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarRanges(
                values = listOf(LocalDate(2024, 2, 10)..LocalDate(2024, 2, 5)),
                color = Color.Blue,
            )
        }
    }

    @Test
    fun negativeInsetThrows() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarRanges(
                values = listOf(LocalDate(2024, 2, 5)..LocalDate(2024, 2, 10)),
                color = Color.Blue,
                inset = (-1).dp,
            )
        }
    }

    @Test
    fun insetShrinksRectsAndOffsetsOutlines() {
        val geometry = BaseCalendarRangeGeometry(
            rects = listOf(Rect(left = 5f, top = 0f, right = 25f, bottom = 20f)),
            outlineOffsets = listOf(Offset(x = 0f, y = 0f), Offset(x = 20f, y = 0f)),
        )

        val insetGeometry = geometry.withInset(2f)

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
        val geometry = BaseCalendarRangeGeometry(
            rects = listOf(Rect(left = 45f, top = 0f, right = 65f, bottom = 20f)),
            outlineOffsets = emptyList(),
        )

        val rect = geometry.withInset(20f).rects.single()

        assertEquals(1f, rect.width)
        assertEquals(1f, rect.height)
        assertEquals(55f, rect.center.x)
        assertEquals(10f, rect.center.y)
    }

    @Test
    fun zeroInsetKeepsGeometryUnchanged() {
        val geometry = BaseCalendarRangeGeometry(
            rects = listOf(Rect(left = 45f, top = 0f, right = 65f, bottom = 20f)),
            outlineOffsets = listOf(Offset(x = 45f, y = 0f)),
        )

        assertEquals(geometry, geometry.withInset(0f))
    }
}
