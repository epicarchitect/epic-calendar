package epicarchitect.calendar.base.compose.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.zoomRank

@Composable
internal fun <T> ModeZoomTransition(
    target: T,
    modeOf: (T) -> EpicCalendarMode,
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
