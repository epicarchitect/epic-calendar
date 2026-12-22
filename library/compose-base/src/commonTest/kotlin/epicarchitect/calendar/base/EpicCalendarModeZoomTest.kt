package epicarchitect.calendar.base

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
    fun zoomConfigRequiresValidAnimationSettings() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarZoom().copy(animationDurationMillis = -1)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarZoom().copy(animationScale = -0.1f)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarZoom().copy(animationScale = 1f)
        }
    }
}
