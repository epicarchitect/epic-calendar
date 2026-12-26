package io.github.epicarchitect.calendar.compose.material3

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

data class TimelineEventSegment(
    val event: TimelineEvent,
    val eventIndex: Int,
    val date: LocalDate,
    val startMinute: Int,
    val endMinute: Int,
    val column: Int,
    val columnCount: Int,
    val continuesBefore: Boolean,
    val continuesAfter: Boolean,
)

data class TimelineDayLayout(
    val date: LocalDate,
    val timedSegments: List<TimelineEventSegment>,
)

fun calculateTimelineDayLayout(
    date: LocalDate,
    events: List<TimelineEvent>,
    startMinute: Int,
    endMinute: Int,
): TimelineDayLayout {
    require(startMinute in 0 until endMinute) {
        "startMinute must be in 0 until endMinute and endMinute must be <= 1440"
    }
    require(endMinute <= MinutesPerDay) { "endMinute must be <= $MinutesPerDay" }

    val timedSegments = layoutOverlaps(
        segments = events
            .asSequence()
            .withIndex()
            .mapNotNull { (eventIndex, event) ->
                timedSegmentFor(
                    event = event,
                    eventIndex = eventIndex,
                    date = date,
                    windowStartMinute = startMinute,
                    windowEndMinute = endMinute,
                )
            }
            .toList(),
    )

    return TimelineDayLayout(
        date = date,
        timedSegments = timedSegments,
    )
}

private fun timedSegmentFor(
    event: TimelineEvent,
    eventIndex: Int,
    date: LocalDate,
    windowStartMinute: Int,
    windowEndMinute: Int,
): TimelineEventSegment? {
    val clipped = clippedDayMinutes(
        start = event.start,
        endExclusive = event.endExclusive,
        date = date,
        windowStartMinute = windowStartMinute,
        windowEndMinute = windowEndMinute,
    ) ?: return null
    val (startMinute, endMinute) = clipped

    return TimelineEventSegment(
        event = event,
        eventIndex = eventIndex,
        date = date,
        startMinute = startMinute,
        endMinute = endMinute,
        column = 0,
        columnCount = 1,
        continuesBefore = event.start.date < date ||
            event.start.hour * MinutesPerHour + event.start.minute < startMinute,
        continuesAfter = event.endExclusive.date > date ||
            event.endExclusive.hour * MinutesPerHour + event.endExclusive.minute > endMinute,
    )
}

internal fun clippedDayMinutes(
    start: LocalDateTime,
    endExclusive: LocalDateTime,
    date: LocalDate,
    windowStartMinute: Int,
    windowEndMinute: Int,
): Pair<Int, Int>? {
    val dayStart = LocalDateTime(
        date = date,
        time = LocalTime(hour = 0, minute = 0),
    )
    val dayEnd = LocalDateTime(
        date = date.plus(value = 1, unit = DateTimeUnit.DAY),
        time = LocalTime(hour = 0, minute = 0),
    )
    val clippedStart = if (start > dayStart) start else dayStart
    val clippedEnd = if (endExclusive < dayEnd) endExclusive else dayEnd
    if (clippedEnd <= clippedStart) return null

    val startMinute = minuteOfDay(dateTime = clippedStart, date = date)
        .coerceAtLeast(windowStartMinute)
    val endMinute = minuteOfDay(dateTime = clippedEnd, date = date)
        .coerceAtMost(windowEndMinute)
    return if (endMinute > startMinute) {
        startMinute to endMinute
    } else {
        null
    }
}

internal fun minuteOfDay(
    dateTime: LocalDateTime,
    date: LocalDate,
): Int = when {
    dateTime.date < date -> 0
    dateTime.date > date -> MinutesPerDay
    else -> dateTime.hour * MinutesPerHour + dateTime.minute
}

private fun layoutOverlaps(segments: List<TimelineEventSegment>): List<TimelineEventSegment> {
    val sorted = segments.sortedWith(
        compareBy<TimelineEventSegment> { it.startMinute }
            .thenBy { it.endMinute },
    )
    if (sorted.isEmpty()) return emptyList()

    val result = ArrayList<TimelineEventSegment>(sorted.size)
    val cluster = ArrayList<TimelineEventSegment>()
    var clusterEnd = -1

    sorted.forEach { segment ->
        if (cluster.isNotEmpty() && segment.startMinute >= clusterEnd) {
            result.addAll(assignColumns(cluster))
            cluster.clear()
            clusterEnd = -1
        }
        cluster.add(segment)
        if (segment.endMinute > clusterEnd) clusterEnd = segment.endMinute
    }
    result.addAll(assignColumns(cluster))

    return result
}

private fun assignColumns(cluster: List<TimelineEventSegment>): List<TimelineEventSegment> {
    val columnEnds = ArrayList<Int>()
    val assignedColumns = ArrayList<Int>(cluster.size)

    cluster.forEach { segment ->
        var column = columnEnds.indexOfFirst { it <= segment.startMinute }
        if (column == -1) {
            column = columnEnds.size
            columnEnds.add(segment.endMinute)
        } else {
            columnEnds[column] = segment.endMinute
        }
        assignedColumns.add(column)
    }
    val columnCount = columnEnds.size

    return cluster.mapIndexed { index, segment ->
        segment.copy(
            column = assignedColumns[index],
            columnCount = columnCount,
        )
    }
}

private const val MinutesPerHour = 60
private const val MinutesPerDay = 24 * MinutesPerHour
