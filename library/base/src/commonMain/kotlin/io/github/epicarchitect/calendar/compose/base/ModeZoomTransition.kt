package io.github.epicarchitect.calendar.compose.base

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

@Composable
internal fun <T> ModeZoomTransition(
    target: T,
    modeOf: (T) -> CalendarMode,
    zoom: BaseCalendarZoom?,
    content: @Composable (T) -> Unit,
) {
    val currentContent = rememberUpdatedState(content)
    val contentSlot = remember {
        movableContentOf<T> { targetState -> currentContent.value(targetState) }
    }

    if (zoom == null) {
        contentSlot(target)
        return
    }

    AnimatedContent(
        targetState = target,
        transitionSpec = {
            val zoomIn = modeOf(targetState).zoomRank() > modeOf(initialState).zoomRank()
            if (zoomIn) zoom.zoomInTransition else zoom.zoomOutTransition
        },
        contentKey = modeOf,
    ) { targetState ->
        contentSlot(targetState)
    }
}
