package epicarchitect.calendar.base

import epicarchitect.calendar.base.EpicCalendarMode
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimelineModeSupportTest {

    @Test
    fun monthModeIsNotSupported() {
        assertFalse(isSupportedTimelineMode(EpicCalendarMode.Month))
    }

    @Test
    fun dayModesFromOneToSevenAreSupported() {
        (1..7).forEach { count ->
            assertTrue(isSupportedTimelineMode(EpicCalendarMode.Days(count)))
        }
    }

    @Test
    fun dayModeWithEightDaysIsNotSupported() {
        assertFalse(isSupportedTimelineMode(EpicCalendarMode.Days(8)))
    }

    @Test
    fun singleWeekModeIsSupported() {
        assertTrue(isSupportedTimelineMode(EpicCalendarMode.Weeks(1)))
    }

    @Test
    fun multiWeekModeIsNotSupported() {
        assertFalse(isSupportedTimelineMode(EpicCalendarMode.Weeks(2)))
    }
}
