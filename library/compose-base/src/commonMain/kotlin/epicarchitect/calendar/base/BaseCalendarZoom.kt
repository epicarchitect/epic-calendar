package epicarchitect.calendar.base

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing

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

fun defaultBaseCalendarZoom(): BaseCalendarZoom = BaseCalendarZoom(
    modes = DefaultZoomModes,
    animationDurationMillis = DefaultZoomAnimationDurationMillis,
    animationEasing = DefaultZoomAnimationEasing,
    animationScale = DefaultZoomAnimationScale,
)

private val DefaultZoomModes = listOf(
    EpicCalendarMode.Month,
    EpicCalendarMode.Weeks(2),
    EpicCalendarMode.Weeks(1),
    EpicCalendarMode.Days(3),
    EpicCalendarMode.Days(1),
)

internal fun EpicCalendarMode.zoomRank(): Float = when (this) {
    EpicCalendarMode.Month -> 0f
    is EpicCalendarMode.Weeks -> 1f + 1f / count
    is EpicCalendarMode.Days -> 3f + 1f / count
}

private const val DefaultZoomAnimationDurationMillis = 360
private const val DefaultZoomAnimationScale = 0.1f
private val DefaultZoomAnimationEasing: Easing = FastOutSlowInEasing
