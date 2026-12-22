package epicarchitect.calendar.base

data class BaseCalendarZoom(
    val modes: List<EpicCalendarMode>,
    val pinchEnabled: Boolean,
) {
    init {
        require(modes.isNotEmpty()) {
            "zoom modes must not be empty"
        }
        require(modes.distinct().size == modes.size) {
            "zoom modes must not contain duplicates"
        }
    }
}

fun defaultBaseCalendarZoom(): BaseCalendarZoom = BaseCalendarZoom(
    modes = DefaultZoomModes,
    pinchEnabled = true,
)

private val DefaultZoomModes = listOf(
    EpicCalendarMode.Month,
    EpicCalendarMode.Weeks(2),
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
