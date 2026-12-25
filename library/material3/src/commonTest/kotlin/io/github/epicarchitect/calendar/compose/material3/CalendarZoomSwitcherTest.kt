package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.ui.text.intl.Locale
import io.github.epicarchitect.calendar.compose.base.CalendarMode
import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarZoomSwitcherTest {

    @Test
    fun switcherKeepsSelectedModeOutsideZoomLadder() {
        val zoom = CalendarDefaults.zoom().copy(
            modes = listOf(
                CalendarMode.Month,
                CalendarMode.Weeks(1),
            ),
        )

        assertEquals(
            expected = listOf(
                CalendarMode.Days(1),
                CalendarMode.Month,
                CalendarMode.Weeks(1),
            ),
            actual = zoomSwitcherModes(zoom, CalendarMode.Days(1)),
        )
    }

    @Test
    fun switcherUsesZoomLadderWhenSelectedModeIsIncluded() {
        val zoom = CalendarDefaults.zoom()

        assertEquals(
            expected = zoom.modes,
            actual = zoomSwitcherModes(zoom, CalendarMode.Weeks(2)),
        )
    }

    @Test
    fun defaultLabelsUseLocaleWithEnglishFallback() {
        assertEquals(
            expected = "Month",
            actual = CalendarZoomSwitcherDefaults.label(CalendarMode.Month, Locale("en")),
        )
        assertEquals(
            expected = "Месяц",
            actual = CalendarZoomSwitcherDefaults.label(CalendarMode.Month, Locale("ru")),
        )
        assertEquals(
            expected = "2 weeks",
            actual = CalendarZoomSwitcherDefaults.label(CalendarMode.Weeks(2), Locale("fr")),
        )
        assertEquals(
            expected = "5 дней",
            actual = CalendarZoomSwitcherDefaults.label(CalendarMode.Days(5), Locale("ru")),
        )
    }
}
