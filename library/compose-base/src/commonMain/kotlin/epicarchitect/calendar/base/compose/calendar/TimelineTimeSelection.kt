package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

@Composable
internal fun rememberTimelineSelectionSpans(
    timeSelection: BaseTimeSelectionState?,
    dates: List<LocalDate>,
    config: BaseTimelineConfig,
): Map<LocalDate, TimelineSelectionSpan> {
    val selection = timeSelection?.selection
    return remember(selection, dates, config.startMinute, config.endMinute) {
        if (selection == null) {
            emptyMap()
        } else {
            dates.mapNotNull { date ->
                selection.clippedSpan(
                    date = date,
                    windowStartMinute = config.startMinute,
                    windowEndMinute = config.endMinute,
                )?.let { date to it }
            }.toMap()
        }
    }
}

internal fun Modifier.timelineSelection(
    timeSelection: BaseTimeSelectionState?,
    dates: List<LocalDate>,
    dateRange: ClosedRange<LocalDate>,
    config: BaseTimelineConfig,
    layoutDirection: LayoutDirection,
): Modifier = if (timeSelection == null) {
    this
} else {
    pointerInput(dates, dateRange, config, timeSelection, layoutDirection) {
        var anchorDate: LocalDate? = null
        var anchorMinute = 0
        val hourHeightPx = config.hourHeight.toPx()

        detectDragGesturesAfterLongPress(
            onDragStart = { offset ->
                val position = offset.toTimelinePosition(
                    width = size.width.toFloat(),
                    dates = dates,
                    config = config,
                    snapMinutes = timeSelection.snapMinutes,
                    hourHeightPx = hourHeightPx,
                    layoutDirection = layoutDirection,
                )
                anchorDate = position.date.takeIf { it in dateRange }
                if (anchorDate != null) {
                    anchorMinute = position.minute
                    val span = resolveTimelineSelectionSpan(
                        anchorMinute = anchorMinute,
                        minute = anchorMinute,
                        snapMinutes = timeSelection.snapMinutes,
                        startMinute = config.startMinute,
                        endMinute = config.endMinute,
                    )
                    timeSelection.setSelection(
                        start = dateTimeAt(date = position.date, minute = span.startMinute),
                        endExclusive = dateTimeAt(date = position.date, minute = span.endMinute),
                    )
                }
            },
            onDrag = { change, _ ->
                change.consume()
                val date = anchorDate ?: return@detectDragGesturesAfterLongPress
                val minute = snappedMinuteAt(
                    y = change.position.y,
                    hourHeightPx = hourHeightPx,
                    config = config,
                    snapMinutes = timeSelection.snapMinutes,
                )
                val span = resolveTimelineSelectionSpan(
                    anchorMinute = anchorMinute,
                    minute = minute,
                    snapMinutes = timeSelection.snapMinutes,
                    startMinute = config.startMinute,
                    endMinute = config.endMinute,
                )
                timeSelection.setSelection(
                    start = dateTimeAt(date = date, minute = span.startMinute),
                    endExclusive = dateTimeAt(date = date, minute = span.endMinute),
                )
            },
        )
    }
}

private data class TimelinePosition(
    val date: LocalDate,
    val minute: Int,
)

internal fun resolveTimelineSelectionSpan(
    anchorMinute: Int,
    minute: Int,
    snapMinutes: Int,
    startMinute: Int,
    endMinute: Int,
): TimelineSelectionSpan {
    val maxStart = endMinute - snapMinutes
    val start = minOf(
        a = anchorMinute,
        b = minute,
    ).coerceIn(
        minimumValue = startMinute,
        maximumValue = maxStart,
    )
    val end = maxOf(
        a = anchorMinute,
        b = minute,
    )
        .coerceAtLeast(start + snapMinutes)
        .coerceAtMost(endMinute)
    return TimelineSelectionSpan(startMinute = start, endMinute = end)
}

private fun BaseTimeSelection.clippedSpan(
    date: LocalDate,
    windowStartMinute: Int,
    windowEndMinute: Int,
): TimelineSelectionSpan? {
    val dayStart = LocalDateTime(date = date, time = LocalTime(hour = 0, minute = 0))
    val dayEnd = LocalDateTime(
        date = date.plus(value = 1, unit = DateTimeUnit.DAY),
        time = LocalTime(hour = 0, minute = 0),
    )
    val clippedStart = if (start > dayStart) start else dayStart
    val clippedEnd = if (endExclusive < dayEnd) endExclusive else dayEnd
    if (clippedEnd <= clippedStart) return null

    val startMinute = clippedStart.minuteOfDay(date).coerceAtLeast(windowStartMinute)
    val endMinute = clippedEnd.minuteOfDay(date).coerceAtMost(windowEndMinute)
    return if (endMinute > startMinute) {
        TimelineSelectionSpan(startMinute = startMinute, endMinute = endMinute)
    } else {
        null
    }
}

private fun LocalDateTime.minuteOfDay(date: LocalDate): Int = when {
    this.date < date -> 0
    this.date > date -> MinutesPerDay
    else -> hour * MinutesPerHour + minute
}

private fun Offset.toTimelinePosition(
    width: Float,
    dates: List<LocalDate>,
    config: BaseTimelineConfig,
    snapMinutes: Int,
    hourHeightPx: Float,
    layoutDirection: LayoutDirection,
): TimelinePosition {
    val visualIndex = ((x / width) * dates.size)
        .toInt()
        .coerceIn(minimumValue = 0, maximumValue = dates.lastIndex)
    val index = if (layoutDirection == LayoutDirection.Rtl) {
        dates.lastIndex - visualIndex
    } else {
        visualIndex
    }
    return TimelinePosition(
        date = dates[index],
        minute = snappedMinuteAt(
            y = y,
            hourHeightPx = hourHeightPx,
            config = config,
            snapMinutes = snapMinutes,
        ),
    )
}

private fun snappedMinuteAt(
    y: Float,
    hourHeightPx: Float,
    config: BaseTimelineConfig,
    snapMinutes: Int,
): Int {
    val rawMinute = config.startMinute + (y / (hourHeightPx / MinutesPerHour.toFloat())).toInt()
    val clampedMinute = rawMinute.coerceIn(minimumValue = config.startMinute, maximumValue = config.endMinute)
    val snappedMinute = ((clampedMinute - config.startMinute + snapMinutes / 2) / snapMinutes) * snapMinutes
    return (config.startMinute + snappedMinute).coerceIn(
        minimumValue = config.startMinute,
        maximumValue = config.endMinute,
    )
}

private fun dateTimeAt(
    date: LocalDate,
    minute: Int,
): LocalDateTime = if (minute >= MinutesPerDay) {
    LocalDateTime(
        date = date.plus(value = 1, unit = DateTimeUnit.DAY),
        time = LocalTime(hour = 0, minute = 0),
    )
} else {
    LocalDateTime(
        date = date,
        time = LocalTime(hour = minute / MinutesPerHour, minute = minute % MinutesPerHour),
    )
}

private const val MinutesPerHour = 60
private const val MinutesPerDay = 24 * MinutesPerHour
