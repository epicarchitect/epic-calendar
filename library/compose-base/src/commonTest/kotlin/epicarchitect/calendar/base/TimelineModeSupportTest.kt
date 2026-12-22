package epicarchitect.calendar.base

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimelineModeSupportTest {

    @Test
    fun monthModeIsNotSupported() {
        assertFalse(EpicCalendarMode.Month.supportsTimeline)
    }

    @Test
    fun dayModesFromOneToSevenAreSupported() {
        (1..7).forEach { count ->
            assertTrue(EpicCalendarMode.Days(count).supportsTimeline)
        }
    }

    @Test
    fun dayModeWithEightDaysIsNotSupported() {
        assertFalse(EpicCalendarMode.Days(8).supportsTimeline)
    }

    @Test
    fun singleWeekModeIsSupported() {
        assertTrue(EpicCalendarMode.Weeks(1).supportsTimeline)
    }

    @Test
    fun multiWeekModeIsNotSupported() {
        assertFalse(EpicCalendarMode.Weeks(2).supportsTimeline)
    }
}
