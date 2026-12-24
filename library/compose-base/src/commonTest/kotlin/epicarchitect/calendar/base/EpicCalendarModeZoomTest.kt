package epicarchitect.calendar.base

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class EpicCalendarModeZoomTest {

    @Test
    fun zoomRankOrdersModesFromMonthToSingleDay() {
        assertTrue(EpicCalendarMode.Month.zoomRank() < EpicCalendarMode.Weeks(2).zoomRank())
        assertTrue(EpicCalendarMode.Weeks(2).zoomRank() < EpicCalendarMode.Weeks(1).zoomRank())
        assertTrue(EpicCalendarMode.Weeks(1).zoomRank() < EpicCalendarMode.Days(3).zoomRank())
        assertTrue(EpicCalendarMode.Days(3).zoomRank() < EpicCalendarMode.Days(1).zoomRank())
    }

    @Test
    fun zoomConfigRequiresValidModes() {
        assertFailsWith<IllegalArgumentException> {
            testZoom(modes = emptyList())
        }
        assertFailsWith<IllegalArgumentException> {
            testZoom(modes = listOf(EpicCalendarMode.Month, EpicCalendarMode.Month))
        }
    }
}

private fun testZoom(modes: List<EpicCalendarMode> = listOf(EpicCalendarMode.Month)): BaseCalendarZoom =
    BaseCalendarZoom(
        modes = modes,
        zoomInTransition = fadeIn() togetherWith fadeOut(),
        zoomOutTransition = fadeIn() togetherWith fadeOut(),
    )
