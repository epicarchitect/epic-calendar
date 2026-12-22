package epicarchitect.calendar.base

internal fun isSupportedTimelineMode(mode: EpicCalendarMode): Boolean = when (mode) {
    is EpicCalendarMode.Days -> mode.count in 1..MaxTimelineDays
    is EpicCalendarMode.Weeks -> mode.count == 1
    EpicCalendarMode.Month -> false
}

private const val MaxTimelineDays = 7
