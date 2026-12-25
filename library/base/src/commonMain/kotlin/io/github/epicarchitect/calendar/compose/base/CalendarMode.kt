package io.github.epicarchitect.calendar.compose.base

sealed interface CalendarMode {
    data object Month : CalendarMode

    data class Weeks(val count: Int) : CalendarMode {
        init {
            require(count >= 1) { "count must be >= 1, but was $count" }
            require(count <= CalendarConstants.MaxPageCellAmount / CalendarConstants.DayOfWeekAmount) {
                "count is too large: $count"
            }
        }
    }

    data class Days(val count: Int) : CalendarMode {
        init {
            require(count >= 1) { "count must be >= 1, but was $count" }
            require(count <= CalendarConstants.DayOfWeekAmount) {
                "count is too large: $count"
            }
        }
    }
}
