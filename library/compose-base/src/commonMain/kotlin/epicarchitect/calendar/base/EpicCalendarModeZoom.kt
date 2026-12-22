package epicarchitect.calendar.base

internal val CalendarZoomModes = listOf(
    EpicCalendarMode.Month,
    EpicCalendarMode.Weeks(2),
    EpicCalendarMode.Weeks(1),
    EpicCalendarMode.Days(3),
    EpicCalendarMode.Days(1),
)

internal val TimelineZoomModes = listOf(
    EpicCalendarMode.Weeks(1),
    EpicCalendarMode.Days(3),
    EpicCalendarMode.Days(1),
)

internal fun nextZoomMode(
    current: EpicCalendarMode,
    zoomIn: Boolean,
    modes: List<EpicCalendarMode>,
): EpicCalendarMode? {
    val currentRank = current.zoomRank()
    return if (zoomIn) {
        modes.filter { it.zoomRank() > currentRank }
            .minByOrNull { it.zoomRank() }
    } else {
        modes.filter { it.zoomRank() < currentRank }
            .maxByOrNull { it.zoomRank() }
    }
}

internal fun EpicCalendarMode.zoomRank(): Float = when (this) {
    EpicCalendarMode.Month -> 0f
    is EpicCalendarMode.Weeks -> 1f + 1f / count
    is EpicCalendarMode.Days -> 3f + 1f / count
}
