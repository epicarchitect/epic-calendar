package epicarchitect.calendar.base

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

data class TimelineEvent(
    val start: LocalDateTime,
    val endExclusive: LocalDateTime,
    val isAllDay: Boolean,
) {
    init {
        require(endExclusive > start) { "event endExclusive must be after start" }

        if (isAllDay) {
            require(start.time == LocalTime(hour = 0, minute = 0)) {
                "all-day event start must be at 00:00"
            }
            require(endExclusive.time == LocalTime(hour = 0, minute = 0)) {
                "all-day event endExclusive must be at 00:00"
            }
        }
    }
}
