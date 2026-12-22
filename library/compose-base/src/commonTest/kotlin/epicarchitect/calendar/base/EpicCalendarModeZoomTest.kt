package epicarchitect.calendar.base

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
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
    fun nextZoomModeWalksCalendarLadderInBothDirections() {
        assertEquals(EpicCalendarMode.Weeks(2), nextZoomMode(EpicCalendarMode.Month, true, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Weeks(2), true, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Weeks(1), true, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Days(1), nextZoomMode(EpicCalendarMode.Days(3), true, CalendarZoomModes))
        assertNull(nextZoomMode(EpicCalendarMode.Days(1), true, CalendarZoomModes))

        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(1), false, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Days(3), false, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Weeks(2), nextZoomMode(EpicCalendarMode.Weeks(1), false, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Month, nextZoomMode(EpicCalendarMode.Weeks(2), false, CalendarZoomModes))
        assertNull(nextZoomMode(EpicCalendarMode.Month, false, CalendarZoomModes))
    }

    @Test
    fun nextZoomModeWalksTimelineLadderInBothDirections() {
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Weeks(1), true, TimelineZoomModes))
        assertEquals(EpicCalendarMode.Days(1), nextZoomMode(EpicCalendarMode.Days(3), true, TimelineZoomModes))
        assertNull(nextZoomMode(EpicCalendarMode.Days(1), true, TimelineZoomModes))

        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(1), false, TimelineZoomModes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Days(3), false, TimelineZoomModes))
        assertNull(nextZoomMode(EpicCalendarMode.Weeks(1), false, TimelineZoomModes))
    }

    @Test
    fun nextZoomModeSnapsCustomCountsToNearestLadderStep() {
        assertEquals(EpicCalendarMode.Weeks(2), nextZoomMode(EpicCalendarMode.Weeks(5), true, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Month, nextZoomMode(EpicCalendarMode.Weeks(5), false, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(5), true, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Weeks(1), nextZoomMode(EpicCalendarMode.Days(5), false, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Days(1), nextZoomMode(EpicCalendarMode.Days(2), true, CalendarZoomModes))
        assertEquals(EpicCalendarMode.Days(3), nextZoomMode(EpicCalendarMode.Days(2), false, CalendarZoomModes))
    }
}
