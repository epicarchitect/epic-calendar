package epicarchitect.calendar.base.compose.calendar

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class BaseTimelinePageDateAtTest {

    @Test
    fun timelineDateAtMapsPointToDayColumn() {
        val dates = weekDates()
        val config = defaultBaseTimelineConfig()

        assertEquals(
            expected = LocalDate(2024, 1, 11),
            actual = dates.timelineDateAt(
                x = 190.57f,
                layoutWidth = 352f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            expected = LocalDate(2024, 1, 8),
            actual = dates.timelineDateAt(
                x = 10f,
                layoutWidth = 352f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
        assertEquals(
            expected = LocalDate(2024, 1, 14),
            actual = dates.timelineDateAt(
                x = 340f,
                layoutWidth = 352f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    @Test
    fun timelineDateAtMapsColumnsForRtlAndDensity() {
        val dates = weekDates()
        val config = defaultBaseTimelineConfig()

        assertEquals(
            expected = LocalDate(2024, 1, 14),
            actual = dates.timelineDateAt(
                x = 10f,
                layoutWidth = 352f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            expected = LocalDate(2024, 1, 8),
            actual = dates.timelineDateAt(
                x = 290f,
                layoutWidth = 352f,
                config = config,
                density = Density(1f),
                layoutDirection = LayoutDirection.Rtl,
            ),
        )
        assertEquals(
            expected = LocalDate(2024, 1, 10),
            actual = dates.timelineDateAt(
                x = 104f + 600f / 7f * 2f + 10f,
                layoutWidth = 704f,
                config = config,
                density = Density(2f),
                layoutDirection = LayoutDirection.Ltr,
            ),
        )
    }

    private fun weekDates(): List<LocalDate> = (8..14).map { day ->
        LocalDate(2024, 1, day)
    }
}
