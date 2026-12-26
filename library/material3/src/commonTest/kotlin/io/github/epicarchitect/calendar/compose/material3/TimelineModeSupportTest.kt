package io.github.epicarchitect.calendar.compose.material3

import io.github.epicarchitect.calendar.compose.base.CalendarMode
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimelineModeSupportTest {

    @Test
    fun monthModeIsNotSupported() {
        assertFalse(supportsTimeline(CalendarMode.Month))
    }

    @Test
    fun dayModesFromOneToSevenAreSupported() {
        (1..7).forEach { count ->
            assertTrue(supportsTimeline(CalendarMode.Days(count)))
        }
    }

    @Test
    fun singleWeekModeIsSupported() {
        assertTrue(supportsTimeline(CalendarMode.Weeks(1)))
    }

    @Test
    fun multiWeekModeIsNotSupported() {
        assertFalse(supportsTimeline(CalendarMode.Weeks(2)))
    }
}
