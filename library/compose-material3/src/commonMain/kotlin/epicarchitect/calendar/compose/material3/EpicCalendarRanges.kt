package epicarchitect.calendar.compose.material3

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate

data class EpicCalendarRanges(
    val values: List<ClosedRange<LocalDate>>,
    val color: Color,
    val shape: Shape? = null,
    val inset: Dp = 0.dp,
) {
    init {
        values.forEach { range ->
            require(range.start <= range.endInclusive) {
                "range start must be <= endInclusive"
            }
        }
        require(inset >= 0.dp) { "inset must be >= 0.dp" }
    }
}

typealias EpicCalendarRangesProvider = (ClosedRange<LocalDate>) -> List<EpicCalendarRanges>
