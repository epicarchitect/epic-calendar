package epicarchitect.calendar.base

sealed interface EpicCalendarMode {
    data object Month : EpicCalendarMode

    data class Weeks(val count: Int) : EpicCalendarMode {
        init {
            require(count >= 1) { "count must be >= 1, but was $count" }
            require(count <= Int.MAX_VALUE / EpicCalendarConstants.DayOfWeekAmount) {
                "count is too large: $count"
            }
        }
    }

    data class Days(val count: Int) : EpicCalendarMode {
        init {
            require(count >= 1) { "count must be >= 1, but was $count" }
        }
    }
}
