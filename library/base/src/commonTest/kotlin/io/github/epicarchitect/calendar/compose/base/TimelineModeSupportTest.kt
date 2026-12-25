package io.github.epicarchitect.calendar.compose.base

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TimelineModeSupportTest {

    @Test
    fun monthModeIsNotSupported() {
        assertFalse(CalendarMode.Month.supportsTimeline)
    }

    @Test
    fun dayModesFromOneToSevenAreSupported() {
        (1..7).forEach { count ->
            assertTrue(CalendarMode.Days(count).supportsTimeline)
        }
    }

    @Test
    fun singleWeekModeIsSupported() {
        assertTrue(CalendarMode.Weeks(1).supportsTimeline)
    }

    @Test
    fun multiWeekModeIsNotSupported() {
        assertFalse(CalendarMode.Weeks(2).supportsTimeline)
    }
}
