package epicarchitect.calendar.base.compose.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.TransformOrigin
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
            val scaleSpec = tween<Float>(
                durationMillis = zoom.animationDurationMillis,
                easing = zoom.animationEasing,
            )
            val enterFadeSpec = tween<Float>(
                durationMillis = zoom.animationDurationMillis,
                easing = LinearEasing,
            )
            val exitFadeSpec = tween<Float>(
                durationMillis = zoom.animationDurationMillis * 2 / 3,
                easing = LinearEasing,
            )
            val enterScale = if (zoomIn) {
                1f - zoom.animationScale
            } else {
                1f + zoom.animationScale
            }
            val exitScale = if (zoomIn) {
                1f + zoom.animationScale
            } else {
                1f - zoom.animationScale
            }
            val transformOrigin = TransformOrigin.Center

            val enter = fadeIn(animationSpec = enterFadeSpec) + scaleIn(
                animationSpec = scaleSpec,
                initialScale = enterScale,
                transformOrigin = transformOrigin,
            )
            val exit = fadeOut(animationSpec = exitFadeSpec) + scaleOut(
                animationSpec = scaleSpec,
                targetScale = exitScale,
                transformOrigin = transformOrigin,
            )

            enter togetherWith exit
        },
        contentKey = modeOf,
    ) { targetState ->
        contentSlot(targetState)
    }
}
