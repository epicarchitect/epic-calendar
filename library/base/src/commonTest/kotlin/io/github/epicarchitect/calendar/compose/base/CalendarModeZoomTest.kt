package io.github.epicarchitect.calendar.compose.base

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CalendarModeZoomTest {

    @Test
    fun zoomRankOrdersModesFromMonthToSingleDay() {
        assertTrue(CalendarMode.Month.zoomRank() < CalendarMode.Weeks(2).zoomRank())
        assertTrue(CalendarMode.Weeks(2).zoomRank() < CalendarMode.Weeks(1).zoomRank())
        assertTrue(CalendarMode.Weeks(1).zoomRank() < CalendarMode.Days(3).zoomRank())
        assertTrue(CalendarMode.Days(3).zoomRank() < CalendarMode.Days(1).zoomRank())
    }

    @Test
    fun zoomConfigRequiresValidModes() {
        assertFailsWith<IllegalArgumentException> {
            testZoom(modes = emptyList())
        }
        assertFailsWith<IllegalArgumentException> {
            testZoom(modes = listOf(CalendarMode.Month, CalendarMode.Month))
        }
    }
}

private fun testZoom(modes: List<CalendarMode> = listOf(CalendarMode.Month)): BaseCalendarZoom = BaseCalendarZoom(
    modes = modes,
    zoomInTransition = fadeIn() togetherWith fadeOut(),
    zoomOutTransition = fadeIn() togetherWith fadeOut(),
)
