package epicarchitect.calendar.base

val EpicCalendarMode.supportsTimeline: Boolean
    get() = when (this) {
        is EpicCalendarMode.Days -> true
        is EpicCalendarMode.Weeks -> count == 1
        EpicCalendarMode.Month -> false
    }
