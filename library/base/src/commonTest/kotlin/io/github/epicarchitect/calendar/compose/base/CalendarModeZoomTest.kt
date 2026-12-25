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
        assertTrue(zoomRank(CalendarMode.Month) < zoomRank(CalendarMode.Weeks(2)))
        assertTrue(zoomRank(CalendarMode.Weeks(2)) < zoomRank(CalendarMode.Weeks(1)))
        assertTrue(zoomRank(CalendarMode.Weeks(1)) < zoomRank(CalendarMode.Days(3)))
        assertTrue(zoomRank(CalendarMode.Days(3)) < zoomRank(CalendarMode.Days(1)))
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
