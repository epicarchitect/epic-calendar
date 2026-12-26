package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.epicarchitect.calendar.compose.base.BaseCalendarConfig
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageContent
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageGeometry
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageScope
import io.github.epicarchitect.calendar.compose.base.BaseCalendarTimeline
import io.github.epicarchitect.calendar.compose.base.BaseCalendarTimelineState
import io.github.epicarchitect.calendar.compose.base.BaseCalendarZoom
import io.github.epicarchitect.calendar.compose.base.BaseDatePickerState
import io.github.epicarchitect.calendar.compose.base.BaseDayCell
import io.github.epicarchitect.calendar.compose.base.BaseTimelinePage
import io.github.epicarchitect.calendar.compose.base.CalendarMode
import io.github.epicarchitect.calendar.compose.base.TimelineDayOverlayContent
import io.github.epicarchitect.calendar.compose.base.localized
import io.github.epicarchitect.calendar.compose.base.rememberLocalDateTime
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus

object CalendarDefaults {

    @Suppress("LongParameterList")
    fun config(
        rowsSpacerHeight: Dp = 4.dp,
        dayOfWeekViewHeight: Dp = 40.dp,
        dayViewHeight: Dp = 40.dp,
        dayOfWeekShape: Shape = RoundedCornerShape(16.dp),
        dayShape: Shape = RoundedCornerShape(16.dp),
        contentPadding: PaddingValues = PaddingValues(0.dp),
        displayOutsideDays: Boolean = true,
        fixedSixWeekGrid: Boolean = true,
        displayDaysOfWeek: Boolean = true,
        userScrollEnabled: Boolean = true,
        zoom: BaseCalendarZoom? = null,
    ): BaseCalendarConfig = BaseCalendarConfig(
        rowsSpacerHeight = rowsSpacerHeight,
        dayOfWeekViewHeight = dayOfWeekViewHeight,
        dayViewHeight = dayViewHeight,
        dayOfWeekShape = dayOfWeekShape,
        dayShape = dayShape,
        contentPadding = contentPadding,
        displayOutsideDays = displayOutsideDays,
        fixedSixWeekGrid = fixedSixWeekGrid,
        displayDaysOfWeek = displayDaysOfWeek,
        userScrollEnabled = userScrollEnabled,
        zoom = zoom,
    )

    fun zoom(
        modes: List<CalendarMode> = DefaultZoomModes,
        zoomInTransition: ContentTransform = defaultZoomTransition(
            enterScale = 1f - DefaultZoomAnimationScale,
            exitScale = 1f + DefaultZoomAnimationScale,
        ),
        zoomOutTransition: ContentTransform = defaultZoomTransition(
            enterScale = 1f + DefaultZoomAnimationScale,
            exitScale = 1f - DefaultZoomAnimationScale,
        ),
    ): BaseCalendarZoom = BaseCalendarZoom(
        modes = modes,
        zoomInTransition = zoomInTransition,
        zoomOutTransition = zoomOutTransition,
    )

    fun dateRange(today: LocalDate): ClosedRange<LocalDate> = today.minus(
        value = DefaultDateRangeYears,
        unit = DateTimeUnit.YEAR,
    )..today.plus(
        value = DefaultDateRangeYears,
        unit = DateTimeUnit.YEAR,
    )

    @Composable
    fun PageContent(
        page: BaseCalendarPageScope,
        timeline: BaseCalendarTimeline?,
        timelineState: BaseCalendarTimelineState?,
        contentPadding: PaddingValues,
        now: LocalDateTime,
        showCurrentTime: Boolean,
        currentTimeColor: Color,
        currentTimeThickness: Dp,
    ) {
        if (timeline == null) {
            BaseCalendarPageContent(
                page = page,
            )
            return
        }
        val state = requireNotNull(timelineState) {
            "timelineState must be provided when timeline is not null"
        }
        val timelineConfig = timeline.config
        val timelineOverlay: TimelineDayOverlayContent? = remember(
            now,
            timelineConfig,
            showCurrentTime,
            currentTimeColor,
            currentTimeThickness,
        ) {
            if (!showCurrentTime) {
                null
            } else {
                { date ->
                    TimelineDefaults.CurrentTimeIndicator(
                        date = date,
                        now = now,
                        config = timelineConfig,
                        color = currentTimeColor,
                        thickness = currentTimeThickness,
                    )
                }
            }
        }
        BaseTimelinePage(
            timeline = timeline,
            timelineState = state,
            page = page,
            contentPadding = contentPadding,
            dayOverlay = timelineOverlay,
        )
    }

    @Composable
    fun RangeLayers(
        ranges: List<CalendarRanges>,
        geometry: BaseCalendarPageGeometry,
        defaultShape: Shape,
        modifier: Modifier = Modifier,
    ) {
        Box(
            modifier = modifier.drawWithCache {
                val layers = ranges.mapNotNull { layer ->
                    val insetPx = layer.inset.toPx()
                    val rangeGeometries = layer.values.mapNotNull { range ->
                        geometry.rangeGeometry(range)?.withInset(insetPx)
                    }
                    if (rangeGeometries.isEmpty()) {
                        null
                    } else {
                        RangeLayerDraw(
                            color = layer.color,
                            rangeGeometries = rangeGeometries,
                            outline = (layer.shape ?: defaultShape).createOutline(
                                size = Size(
                                    width = (geometry.itemSize.width - insetPx * 2f).coerceAtLeast(1f),
                                    height = (geometry.itemSize.height - insetPx * 2f).coerceAtLeast(1f),
                                ),
                                layoutDirection = layoutDirection,
                                density = Density(density),
                            ),
                        )
                    }
                }
                onDrawBehind {
                    layers.forEach { layer ->
                        layer.rangeGeometries.forEach { rangeGeometry ->
                            rangeGeometry.rects.forEach { rect ->
                                drawRect(
                                    color = layer.color,
                                    topLeft = rect.topLeft,
                                    size = rect.size,
                                )
                            }
                            rangeGeometry.outlineOffsets.forEach { offset ->
                                translate(
                                    left = offset.x,
                                    top = offset.y,
                                ) {
                                    drawOutline(
                                        outline = layer.outline,
                                        color = layer.color,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )
    }

    @Suppress("LongParameterList")
    @Composable
    fun DayContent(
        cell: BaseDayCell,
        modifier: Modifier = Modifier,
        selection: BaseDatePickerState? = null,
        selectionColors: SelectionColors = SelectionDefaults.colors(),
        today: LocalDate = rememberLocalDateTime().date,
        dateRange: ClosedRange<LocalDate>? = null,
        onClick: ((LocalDate) -> Unit)? = null,
        textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        outsideDaysAlpha: Float = 0.5f,
        todayContentColor: Color = MaterialTheme.colorScheme.primary,
    ) {
        val currentOnClick = rememberUpdatedState(onClick)
        val inDateRange = dateRange == null || cell.date in dateRange
        val cellOnClick: (() -> Unit)? = if (inDateRange && (selection != null || onClick != null)) {
            {
                selection?.toggleDateSelection(cell.date)
                currentOnClick.value?.invoke(cell.date)
            }
        } else {
            null
        }
        val isToday = cell.date == today
        if (selection != null) {
            SelectionDefaults.DayContent(
                cell = cell,
                state = selection,
                modifier = modifier,
                selectionColors = selectionColors,
                textStyle = textStyle,
                contentColor = contentColor,
                todayContentColor = todayContentColor,
                isToday = isToday,
                onClick = cellOnClick,
            )
            return
        }
        val alpha = if (cell.isInCurrentRange) 1.0f else outsideDaysAlpha
        val color = if (isToday) todayContentColor else contentColor
        if (cellOnClick == null) {
            Text(
                modifier = modifier.alpha(alpha),
                text = cell.date.day.toString(),
                style = textStyle,
                color = color,
            )
            return
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .clickable(onClick = cellOnClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                modifier = Modifier.alpha(alpha),
                text = cell.date.day.toString(),
                style = textStyle,
                color = color,
            )
        }
    }

    @Composable
    fun DayOfWeekContent(
        dayOfWeek: DayOfWeek,
        modifier: Modifier = Modifier,
        locale: Locale = LocalLocale.current,
        textStyle: TextStyle = MaterialTheme.typography.labelMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(
            modifier = modifier,
            text = dayOfWeek.localized(locale),
            style = textStyle,
            color = contentColor,
        )
    }
}

private data class RangeLayerDraw(
    val color: Color,
    val rangeGeometries: List<RangeGeometry>,
    val outline: Outline,
)

internal fun RangeGeometry.withInset(insetPx: Float): RangeGeometry {
    if (insetPx <= 0f) return this
    return RangeGeometry(
        rects = rects.map { it.shrinkByInset(insetPx) },
        outlineOffsets = outlineOffsets.map { offset ->
            Offset(x = offset.x + insetPx, y = offset.y + insetPx)
        },
    )
}

private fun Rect.shrinkByInset(inset: Float): Rect {
    val newWidth = maxOf(a = 1f, b = width - inset * 2f)
    val newHeight = maxOf(a = 1f, b = height - inset * 2f)
    val dx = (width - newWidth) / 2f
    val dy = (height - newHeight) / 2f
    return Rect(
        left = left + dx,
        top = top + dy,
        right = right - dx,
        bottom = bottom - dy,
    )
}

private fun defaultZoomTransition(
    enterScale: Float,
    exitScale: Float,
): ContentTransform {
    val scaleSpec = tween<Float>(
        durationMillis = DefaultZoomAnimationDurationMillis,
        easing = DefaultZoomAnimationEasing,
    )
    val enter = fadeIn(
        animationSpec = tween(
            durationMillis = DefaultZoomAnimationDurationMillis,
            easing = LinearEasing,
        ),
    ) + scaleIn(
        animationSpec = scaleSpec,
        initialScale = enterScale,
        transformOrigin = TransformOrigin.Center,
    )
    val exit = fadeOut(
        animationSpec = tween(
            durationMillis = DefaultZoomAnimationDurationMillis * 2 / 3,
            easing = LinearEasing,
        ),
    ) + scaleOut(
        animationSpec = scaleSpec,
        targetScale = exitScale,
        transformOrigin = TransformOrigin.Center,
    )
    return enter togetherWith exit
}

private val DefaultZoomModes = listOf(
    CalendarMode.Month,
    CalendarMode.Weeks(2),
    CalendarMode.Weeks(1),
    CalendarMode.Days(3),
    CalendarMode.Days(1),
)

private const val DefaultZoomAnimationDurationMillis = 360
private const val DefaultZoomAnimationScale = 0.1f
private val DefaultZoomAnimationEasing: Easing = FastOutSlowInEasing

private const val DefaultDateRangeYears = 100
