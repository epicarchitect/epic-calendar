package epicarchitect.calendar.base.compose.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.nextZoomMode
import epicarchitect.calendar.base.zoomRank

@Composable
internal fun <T> ModeZoomTransition(
    target: T,
    modeOf: (T) -> EpicCalendarMode,
    zoom: BaseCalendarZoom,
    onModeChange: (EpicCalendarMode, gesturePosition: Offset, size: IntSize) -> Unit,
    content: @Composable (T) -> Unit,
) {
    val currentMode = rememberUpdatedState(modeOf(target))
    val currentOnModeChange = rememberUpdatedState(onModeChange)
    var zoomOrigin by remember { mutableStateOf(TransformOrigin.Center) }
    val gestureModifier = zoomGestureModifier(
        zoom = zoom,
        currentMode = { currentMode.value },
        onModeChange = { mode, centroid, size -> currentOnModeChange.value(mode, centroid, size) },
        onZoomOrigin = { zoomOrigin = it },
    )

    AnimatedContent(
        targetState = target,
        modifier = gestureModifier,
        transitionSpec = {
            val zoomIn = modeOf(targetState).zoomRank() > modeOf(initialState).zoomRank()
            val animationSpec = tween<Float>(durationMillis = ZoomDurationMillis)
            val enterScale = if (zoomIn) ZoomInEnterScale else ZoomOutEnterScale
            val exitScale = if (zoomIn) ZoomInExitScale else ZoomOutExitScale
            val transformOrigin = zoomOrigin

            val enter = fadeIn(animationSpec = animationSpec) + scaleIn(
                animationSpec = animationSpec,
                initialScale = enterScale,
                transformOrigin = transformOrigin,
            )
            val exit = fadeOut(animationSpec = animationSpec) + scaleOut(
                animationSpec = animationSpec,
                targetScale = exitScale,
                transformOrigin = transformOrigin,
            )

            enter togetherWith exit
        },
        contentKey = modeOf,
    ) { targetState ->
        content(targetState)
    }
}

private fun zoomGestureModifier(
    zoom: BaseCalendarZoom,
    currentMode: () -> EpicCalendarMode,
    onModeChange: (EpicCalendarMode, Offset, IntSize) -> Unit,
    onZoomOrigin: (TransformOrigin) -> Unit,
): Modifier = if (zoom.pinchEnabled && zoom.modes.size > 1) {
    Modifier.pointerInput(zoom) {
        awaitEachGesture {
            awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial,
            )
            detectPinchGesture { zoomIn, centroid ->
                if (centroid != Offset.Unspecified && size.width > 0 && size.height > 0) {
                    onZoomOrigin(
                        TransformOrigin(
                            pivotFractionX = (centroid.x / size.width).coerceIn(
                                minimumValue = 0f,
                                maximumValue = 1f,
                            ),
                            pivotFractionY = (centroid.y / size.height).coerceIn(
                                minimumValue = 0f,
                                maximumValue = 1f,
                            ),
                        ),
                    )
                }
                nextZoomMode(
                    current = currentMode(),
                    zoomIn = zoomIn,
                    modes = zoom.modes,
                )?.let { mode ->
                    onModeChange(mode, centroid, size)
                }
            }
            onZoomOrigin(TransformOrigin.Center)
        }
    }
} else {
    Modifier
}

private suspend fun AwaitPointerEventScope.detectPinchGesture(onPinch: (zoomIn: Boolean, centroid: Offset) -> Unit) {
    var accumulatedZoom = 1f
    var pinching = false

    do {
        val event = awaitPointerEvent(PointerEventPass.Initial)
        val pressedCount = event.changes.count { it.pressed }

        if (pressedCount >= 2) {
            pinching = true
            accumulatedZoom *= event.calculateZoom()
            val zoomIn = accumulatedZoom >= ZoomInThreshold
            val zoomOut = accumulatedZoom <= ZoomOutThreshold
            if (zoomIn || zoomOut) {
                accumulatedZoom = 1f
                onPinch(zoomIn, event.calculateCentroid(useCurrent = true))
            }
        } else {
            accumulatedZoom = 1f
        }

        if (pinching) {
            event.changes.forEach { it.consume() }
        }
    } while (event.changes.any { it.pressed })
}

private const val ZoomDurationMillis = 260
private const val ZoomInEnterScale = 0.8f
private const val ZoomInExitScale = 1.2f
private const val ZoomOutEnterScale = 1.2f
private const val ZoomOutExitScale = 0.8f
private const val ZoomInThreshold = 1.2f
private const val ZoomOutThreshold = 0.8f
