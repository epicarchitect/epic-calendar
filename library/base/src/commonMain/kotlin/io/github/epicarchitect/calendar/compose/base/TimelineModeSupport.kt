package io.github.epicarchitect.calendar.compose.base

val CalendarMode.supportsTimeline: Boolean
    get() = when (this) {
        is CalendarMode.Days -> true
        is CalendarMode.Weeks -> count == 1
        CalendarMode.Month -> false
    }
