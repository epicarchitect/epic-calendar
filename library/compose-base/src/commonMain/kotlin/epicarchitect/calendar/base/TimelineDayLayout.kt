package epicarchitect.calendar.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

data class TimelineEventSegment<T>(
    val event: TimelineEvent<T>,
    val date: LocalDate,
    val startMinute: Int,
    val endMinute: Int,
    val column: Int,
    val columnCount: Int,
    val continuesBefore: Boolean,
    val continuesAfter: Boolean,
)

data class TimelineDayLayout<T>(
    val date: LocalDate,
    val allDaySegments: List<TimelineEventSegment<T>>,
    val timedSegments: List<TimelineEventSegment<T>>,
)

fun <T> calculateTimelineDayLayout(
    date: LocalDate,
    events: List<TimelineEvent<T>>,
    startMinute: Int,
    endMinute: Int,
): TimelineDayLayout<T> {
    require(startMinute in 0 until endMinute) {
        "startMinute must be in 0 until endMinute and endMinute must be <= 1440"
    }
    require(endMinute <= MinutesPerDay) { "endMinute must be <= $MinutesPerDay" }

    val allDaySegments = events
        .asSequence()
        .filter { event ->
            event.isAllDay && date >= event.start.date && date < event.endExclusive.date
        }
        .sortedWith(compareBy<TimelineEvent<T>> { it.start }.thenBy { it.id })
        .map { event ->
            TimelineEventSegment(
                event = event,
                date = date,
                startMinute = 0,
                endMinute = MinutesPerDay,
                column = 0,
                columnCount = 1,
                continuesBefore = false,
                continuesAfter = false,
            )
        }
        .toList()
    val timedSegments = layoutOverlaps(
        segments = events
            .asSequence()
            .filterNot { it.isAllDay }
            .mapNotNull { event ->
                event.timedSegmentFor(
                    date = date,
                    windowStartMinute = startMinute,
                    windowEndMinute = endMinute,
                )
            }
            .toList(),
    )

    return TimelineDayLayout(
        date = date,
        allDaySegments = allDaySegments,
        timedSegments = timedSegments,
    )
}

private fun <T> TimelineEvent<T>.timedSegmentFor(
    date: LocalDate,
    windowStartMinute: Int,
    windowEndMinute: Int,
): TimelineEventSegment<T>? {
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

    return if (clippedEnd <= clippedStart) {
        null
    } else {
        val startMinute = clippedStart.minuteOfDay(date)
            .coerceAtLeast(windowStartMinute)
        val endMinute = clippedEnd.minuteOfDay(date)
            .coerceAtMost(windowEndMinute)

        if (endMinute <= startMinute) {
            null
        } else {
            TimelineEventSegment(
                event = this,
                date = date,
                startMinute = startMinute,
                endMinute = endMinute,
                column = 0,
                columnCount = 1,
                continuesBefore = start.date < date ||
                    start.hour * MinutesPerHour + start.minute < startMinute,
                continuesAfter = endExclusive.date > date ||
                    endExclusive.hour * MinutesPerHour + endExclusive.minute > endMinute,
            )
        }
    }
}

private fun LocalDateTime.minuteOfDay(date: LocalDate): Int = when {
    this.date < date -> 0
    this.date > date -> MinutesPerDay
    else -> hour * MinutesPerHour + minute
}

private fun <T> layoutOverlaps(segments: List<TimelineEventSegment<T>>): List<TimelineEventSegment<T>> {
    val sorted = segments.sortedWith(
        compareBy<TimelineEventSegment<T>> { it.startMinute }
            .thenBy { it.endMinute }
            .thenBy { it.event.id },
    )
    if (sorted.isEmpty()) return emptyList()

    val result = ArrayList<TimelineEventSegment<T>>(sorted.size)
    val cluster = ArrayList<TimelineEventSegment<T>>()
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

private fun <T> assignColumns(cluster: List<TimelineEventSegment<T>>): List<TimelineEventSegment<T>> {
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
