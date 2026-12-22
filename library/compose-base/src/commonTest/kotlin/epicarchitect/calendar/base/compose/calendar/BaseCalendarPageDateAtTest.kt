package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.calculateEpicCalendarPage
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class BaseCalendarPageDateAtTest {

    @Test
    fun dateAtMapsPointToRowAndColumn() {
        val page = februaryPage(fixedSixWeekGrid = false)
        val config = defaultBaseCalendarConfig()

        assertEquals(
            expected = page.rows[1][2],
            actual = page.dateAt(
                position = Offset(x = 250f, y = 100f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            expected = page.rows[0][0],
            actual = page.dateAt(
                position = Offset(x = 0f, y = 44f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            expected = page.rows[4][6],
            actual = page.dateAt(
                position = Offset(x = 699f, y = 263f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun dateAtClampsPointsOutsideGrid() {
        val page = februaryPage(fixedSixWeekGrid = false)
        val config = defaultBaseCalendarConfig()

        assertEquals(
            expected = page.firstDate,
            actual = page.dateAt(
                position = Offset(x = -50f, y = -10f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            expected = page.lastDate,
            actual = page.dateAt(
                position = Offset(x = 2000f, y = 2000f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun dateAtSkipsDayOfWeekHeaderWhenItIsHidden() {
        val page = februaryPage(fixedSixWeekGrid = false)
        val config = defaultBaseCalendarConfig().copy(displayDaysOfWeek = false)

        assertEquals(
            expected = page.rows[0][0],
            actual = page.dateAt(
                position = Offset(x = 0f, y = 43f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            expected = page.rows[1][0],
            actual = page.dateAt(
                position = Offset(x = 0f, y = 44f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun dateAtAccountsContentPaddingAndDensity() {
        val page = februaryPage(fixedSixWeekGrid = false)
        val config = defaultBaseCalendarConfig().copy(
            contentPadding = PaddingValues(start = 10.dp, top = 20.dp, end = 20.dp, bottom = 0.dp),
        )
        val columnWidth = (700f - 10f - 20f) / 7f

        assertEquals(
            expected = page.rows[2][3],
            actual = page.dateAt(
                position = Offset(x = 10f + columnWidth * 3 + columnWidth / 2f, y = 172f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )

        val defaultConfig = defaultBaseCalendarConfig()
        assertEquals(
            expected = page.rows[2][4],
            actual = page.dateAt(
                position = Offset(x = 900f, y = 304f),
                layoutWidth = 1400f,
                config = defaultConfig,
                density = Density(2f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun dateAtMirrorsColumnsInRtl() {
        val page = februaryPage(fixedSixWeekGrid = false)
        val config = defaultBaseCalendarConfig()

        assertEquals(
            expected = page.rows[0][6],
            actual = page.dateAt(
                position = Offset(x = 50f, y = 50f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            expected = page.rows[0][0],
            actual = page.dateAt(
                position = Offset(x = 650f, y = 50f),
                layoutWidth = 700f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
    }

    private fun februaryPage(fixedSixWeekGrid: Boolean) = calculateEpicCalendarPage(
        pageDate = LocalDate(2024, 2, 15),
        mode = EpicCalendarMode.Month,
        firstDayOfWeek = DayOfWeek.MONDAY,
        fixedSixWeekGrid = fixedSixWeekGrid,
    )
}
