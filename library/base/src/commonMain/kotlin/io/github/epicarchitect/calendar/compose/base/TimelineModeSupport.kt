package io.github.epicarchitect.calendar.compose.base

fun supportsTimeline(mode: CalendarMode): Boolean = when (mode) {
    is CalendarMode.Days -> true
    is CalendarMode.Weeks -> mode.count == 1
    CalendarMode.Month -> false
}
