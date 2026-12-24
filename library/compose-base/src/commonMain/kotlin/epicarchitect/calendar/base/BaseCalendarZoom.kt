package epicarchitect.calendar.base

import androidx.compose.animation.ContentTransform

data class BaseCalendarZoom(
    val modes: List<EpicCalendarMode>,
    val zoomInTransition: ContentTransform,
    val zoomOutTransition: ContentTransform,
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

internal fun EpicCalendarMode.zoomRank(): Float = when (this) {
    EpicCalendarMode.Month -> 0f
    is EpicCalendarMode.Weeks -> 1f + 1f / count
    is EpicCalendarMode.Days -> 3f + 1f / count
}
