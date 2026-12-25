package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BaseCalendarGeometryTest {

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

        assertEquals(
            expected = Rect(left = 4f, top = 15f, right = 14f, bottom = 35f),
            actual = ltr.cellRect(LocalDate(2024, 1, 29)),
        )
        assertEquals(
            expected = Rect(left = 4f, top = 37f, right = 14f, bottom = 57f),
            actual = ltr.cellRect(LocalDate(2024, 2, 5)),
        )
        assertEquals(
            expected = Rect(left = 62f, top = 37f, right = 72f, bottom = 57f),
            actual = rtl.cellRect(LocalDate(2024, 2, 5)),
        )
        assertNull(ltr.cellRect(LocalDate(2024, 1, 28)))
        assertNull(ltr.cellRect(LocalDate(2024, 3, 11)))
    }

    @Test
    fun geometryExposesPageMetadata() {
        val geometry = baseGeometry()

        assertEquals(
            expected = LocalDate(2024, 1, 29)..LocalDate(2024, 3, 10),
            actual = geometry.pageDateRange,
        )
        assertEquals(
            expected = LocalDate(2024, 2, 1)..LocalDate(2024, 2, 29),
            actual = geometry.currentRange,
        )
        assertEquals(expected = 42, actual = geometry.dates.size)
        assertEquals(expected = LocalDate(2024, 1, 29), actual = geometry.dates.first())
        assertEquals(expected = LocalDate(2024, 3, 10), actual = geometry.dates.last())
        assertEquals(expected = 7, actual = geometry.columnCount)
        assertEquals(expected = Size(width = 10f, height = 20f), actual = geometry.itemSize)
        assertEquals(expected = 0f, actual = geometry.rowsSpacerHeight)
        assertEquals(expected = LayoutDirection.Ltr, actual = geometry.layoutDirection)
        assertTrue(actual = geometry.displayOutsideDays)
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
