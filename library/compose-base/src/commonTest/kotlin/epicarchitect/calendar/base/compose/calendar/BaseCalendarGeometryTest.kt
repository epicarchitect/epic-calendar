package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.EpicCalendarPage
import epicarchitect.calendar.base.calculateEpicCalendarPage
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class BaseCalendarGeometryTest {

    @Test
    fun ltrSingleRowRangeHasRectsAndOutlineOffsets() {
        val range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 7)

        val geometry = baseGeometry().rangeGeometry(range)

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

        val geometry = baseGeometry(layoutDirection = LayoutDirection.Rtl).rangeGeometry(range)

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
        val range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 7)

        val geometry = baseGeometry(
            config = testConfig(
                contentPadding = PaddingValues(start = 4.dp, top = 3.dp, end = 2.dp, bottom = 1.dp),
                displayDaysOfWeek = true,
                rowsSpacerHeight = 2.dp,
            ),
            widthPx = 76,
        ).rangeGeometry(range)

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
    fun cellRectRespectsPaddingHeaderAndLayoutDirection() {
        val config = testConfig(
            contentPadding = PaddingValues(start = 4.dp, top = 3.dp, end = 2.dp, bottom = 1.dp),
            displayDaysOfWeek = true,
            rowsSpacerHeight = 2.dp,
        )
        val page = monthPage()
        val ltr = baseGeometry(config = config, page = page, widthPx = 76)
        val rtl = baseGeometry(
            config = config,
            page = page,
            widthPx = 76,
            layoutDirection = LayoutDirection.Rtl,
        )

        assertEquals(Rect(left = 4f, top = 15f, right = 14f, bottom = 35f), ltr.cellRect(LocalDate(2024, 1, 29)))
        assertEquals(Rect(left = 4f, top = 37f, right = 14f, bottom = 57f), ltr.cellRect(LocalDate(2024, 2, 5)))
        assertEquals(Rect(left = 62f, top = 37f, right = 72f, bottom = 57f), rtl.cellRect(LocalDate(2024, 2, 5)))
        assertNull(ltr.cellRect(LocalDate(2024, 1, 28)))
        assertNull(ltr.cellRect(LocalDate(2024, 3, 11)))
    }

    @Test
    fun rtlMultiRowRangeSpansRows() {
        val range = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 21)

        val geometry = baseGeometry(layoutDirection = LayoutDirection.Rtl).rangeGeometry(range)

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
        val geometry = baseGeometry(
            config = testConfig(displayOutsideDays = false),
        )

        val clippedBoth = geometry.rangeGeometry(
            LocalDate(2024, 1, 30)..LocalDate(2024, 3, 5),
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
        assertEquals(emptyList(), clippedBoth?.outlineOffsets)

        val clippedStart = geometry.rangeGeometry(
            LocalDate(2024, 1, 1)..LocalDate(2024, 2, 7),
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
        val geometry = baseGeometry(
            config = testConfig(displayOutsideDays = false),
        )

        assertNull(geometry.rangeGeometry(LocalDate(2024, 1, 1)..LocalDate(2024, 1, 20)))
        assertNull(geometry.rangeGeometry(LocalDate(2024, 4, 1)..LocalDate(2024, 4, 5)))
    }

    @Test
    fun invertedRangeThrows() {
        assertFailsWith<IllegalArgumentException> {
            baseGeometry().rangeGeometry(LocalDate(2024, 2, 10)..LocalDate(2024, 2, 5))
        }
    }

    @Test
    fun geometryExposesPageMetadata() {
        val geometry = baseGeometry()

        assertEquals(LocalDate(2024, 1, 29)..LocalDate(2024, 3, 10), geometry.pageDateRange)
        assertEquals(42, geometry.dates.size)
        assertEquals(LocalDate(2024, 1, 29), geometry.dates.first())
        assertEquals(LocalDate(2024, 3, 10), geometry.dates.last())
        assertEquals(7, geometry.columnCount)
        assertEquals(Size(width = 10f, height = 20f), geometry.itemSize)
        assertEquals(0f, geometry.rowsSpacerHeight)
        assertEquals(LayoutDirection.Ltr, geometry.layoutDirection)
    }

    private fun baseGeometry(
        config: BaseCalendarConfig = testConfig(),
        page: EpicCalendarPage = monthPage(),
        widthPx: Int = 70,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    ): BaseCalendarPageGeometry = createBaseCalendarPageGeometry(
        page = page,
        config = config,
        widthPx = widthPx,
        density = Density(1f),
        layoutDirection = layoutDirection,
    )

    private fun monthPage(): EpicCalendarPage = calculateEpicCalendarPage(
        pageDate = LocalDate(2024, 2, 15),
        mode = EpicCalendarMode.Month,
        firstDayOfWeek = DayOfWeek.MONDAY,
        fixedSixWeekGrid = true,
    )

    private fun testConfig(
        contentPadding: PaddingValues = PaddingValues(0.dp),
        displayDaysOfWeek: Boolean = false,
        rowsSpacerHeight: Dp = 0.dp,
        displayOutsideDays: Boolean = true,
    ): BaseCalendarConfig = BaseCalendarConfig(
        rowsSpacerHeight = rowsSpacerHeight,
        dayOfWeekViewHeight = 10.dp,
        dayViewHeight = 20.dp,
        dayOfWeekShape = RectangleShape,
        dayShape = RectangleShape,
        contentPadding = contentPadding,
        displayOutsideDays = displayOutsideDays,
        fixedSixWeekGrid = true,
        displayDaysOfWeek = displayDaysOfWeek,
    )
}
