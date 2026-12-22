package epicarchitect.calendar.base

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EpicCalendarModeZoomTest {

    private val modes = defaultBaseCalendarZoom().modes

    @Test
    fun zoomRankOrdersModesFromMonthToSingleDay() {
        assertTrue(EpicCalendarMode.Month.zoomRank() < EpicCalendarMode.Weeks(2).zoomRank())
        assertTrue(EpicCalendarMode.Weeks(2).zoomRank() < EpicCalendarMode.Weeks(1).zoomRank())
        assertTrue(EpicCalendarMode.Weeks(1).zoomRank() < EpicCalendarMode.Days(3).zoomRank())
        assertTrue(EpicCalendarMode.Days(3).zoomRank() < EpicCalendarMode.Days(1).zoomRank())
    }

    @Test
    fun nextZoomModeWalksCalendarLadderInBothDirections() {
        assertEquals(EpicCalendarMode.Weeks(2), nextZoomMode(EpicCalendarMode.Month, true, modes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Weeks(2), true, modes))
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Weeks(1), true, modes))
        assertEquals(EpicCalendarMode.Days(1), nextZoomMode(EpicCalendarMode.Days(3), true, modes))
        assertNull(nextZoomMode(EpicCalendarMode.Days(1), true, modes))

        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(1), false, modes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Days(3), false, modes))
        assertEquals(EpicCalendarMode.Weeks(2), nextZoomMode(EpicCalendarMode.Weeks(1), false, modes))
        assertEquals(EpicCalendarMode.Month, nextZoomMode(EpicCalendarMode.Weeks(2), false, modes))
        assertNull(nextZoomMode(EpicCalendarMode.Month, false, modes))
    }

    @Test
    fun nextZoomModeSnapsCustomCountsToNearestLadderStep() {
        assertEquals(EpicCalendarMode.Weeks(2), nextZoomMode(EpicCalendarMode.Weeks(5), true, modes))
        assertEquals(EpicCalendarMode.Month, nextZoomMode(EpicCalendarMode.Weeks(5), false, modes))
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(5), true, modes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Days(5), false, modes))
        assertEquals(EpicCalendarMode.Days(1), nextZoomMode(EpicCalendarMode.Days(2), true, modes))
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(2), false, modes))
    }
}
