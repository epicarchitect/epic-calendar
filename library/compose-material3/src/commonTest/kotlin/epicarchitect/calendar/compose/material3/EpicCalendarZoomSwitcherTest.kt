package epicarchitect.calendar.compose.material3

import androidx.compose.ui.text.intl.Locale
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.defaultBaseCalendarZoom
import kotlin.test.Test
import kotlin.test.assertEquals

class EpicCalendarZoomSwitcherTest {

    @Test
    fun switcherKeepsSelectedModeOutsideZoomLadder() {
        val zoom = defaultBaseCalendarZoom().copy(
            modes = listOf(
                EpicCalendarMode.Month,
                EpicCalendarMode.Weeks(1),
            ),
        )

        assertEquals(
            expected = listOf(
                EpicCalendarMode.Days(1),
                EpicCalendarMode.Month,
                EpicCalendarMode.Weeks(1),
            ),
            actual = zoomSwitcherModes(zoom, EpicCalendarMode.Days(1)),
        )
    }

    @Test
    fun switcherUsesZoomLadderWhenSelectedModeIsIncluded() {
        val zoom = defaultBaseCalendarZoom()

        assertEquals(
            expected = zoom.modes,
            actual = zoomSwitcherModes(zoom, EpicCalendarMode.Weeks(2)),
        )
    }

    @Test
    fun defaultLabelsUseLocaleWithEnglishFallback() {
        assertEquals(
            expected = "Month",
            actual = EpicCalendarZoomSwitcherDefaults.label(EpicCalendarMode.Month, Locale("en")),
        )
        assertEquals(
            expected = "Месяц",
            actual = EpicCalendarZoomSwitcherDefaults.label(EpicCalendarMode.Month, Locale("ru")),
        )
        assertEquals(
            expected = "2 weeks",
            actual = EpicCalendarZoomSwitcherDefaults.label(EpicCalendarMode.Weeks(2), Locale("fr")),
        )
        assertEquals(
            expected = "5 дней",
            actual = EpicCalendarZoomSwitcherDefaults.label(EpicCalendarMode.Days(5), Locale("ru")),
        )
    }
}
