package io.github.epicarchitect.calendar.compose.base

import androidx.compose.animation.ContentTransform

data class BaseCalendarZoom(
    val modes: List<CalendarMode>,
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

internal fun zoomRank(mode: CalendarMode): Float = when (mode) {
    CalendarMode.Month -> 0f
    is CalendarMode.Weeks -> 1f + 1f / mode.count
    is CalendarMode.Days -> 3f + 1f / mode.count
}
