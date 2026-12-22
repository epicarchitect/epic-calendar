package epicarchitect.calendar.base

val EpicCalendarMode.supportsTimeline: Boolean
    get() = when (this) {
        is EpicCalendarMode.Days -> count in 1..MaxTimelineDays
        is EpicCalendarMode.Weeks -> count == 1
        EpicCalendarMode.Month -> false
    }

private const val MaxTimelineDays = 7
