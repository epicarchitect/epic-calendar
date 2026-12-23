package epicarchitect.calendar.base.compose.calendar

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.LocalDate

data class BaseCalendarRanges(
    val values: List<ClosedRange<LocalDate>>,
    val color: Color,
) {
    init {
        values.forEach { range ->
            require(range.start <= range.endInclusive) {
                "range start must be <= endInclusive"
            }
        }
    }
}
