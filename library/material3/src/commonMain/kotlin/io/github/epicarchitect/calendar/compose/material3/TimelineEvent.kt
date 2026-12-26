package io.github.epicarchitect.calendar.compose.material3

import kotlinx.datetime.LocalDateTime

data class TimelineEvent(
    val start: LocalDateTime,
    val endExclusive: LocalDateTime,
) {
    init {
        require(endExclusive > start) { "event endExclusive must be after start" }
    }
}
