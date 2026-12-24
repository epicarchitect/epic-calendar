package epicarchitect.calendar.base

import androidx.compose.animation.core.Easing

data class BaseCalendarZoom(
    val modes: List<EpicCalendarMode>,
    val animationDurationMillis: Int,
    val animationEasing: Easing,
    val animationScale: Float,
) {
    init {
        require(modes.isNotEmpty()) {
            "zoom modes must not be empty"
        }
        require(modes.distinct().size == modes.size) {
            "zoom modes must not contain duplicates"
        }
        require(animationDurationMillis >= 0) {
            "animationDurationMillis must be >= 0"
        }
        require(animationScale >= 0f && animationScale < 1f) {
            "animationScale must be in [0, 1)"
        }
    }
}

internal fun EpicCalendarMode.zoomRank(): Float = when (this) {
    EpicCalendarMode.Month -> 0f
    is EpicCalendarMode.Weeks -> 1f + 1f / count
    is EpicCalendarMode.Days -> 3f + 1f / count
}
