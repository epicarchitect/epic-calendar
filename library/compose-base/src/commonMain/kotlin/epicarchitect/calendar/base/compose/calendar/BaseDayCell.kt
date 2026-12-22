package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Immutable
data class BaseDayCell(
    val date: LocalDate,
    val isInCurrentRange: Boolean,
    val isToday: Boolean,
)

typealias BaseDayContent = @Composable BoxScope.(BaseDayCell) -> Unit
typealias BaseDayOfWeekContent = @Composable BoxScope.(DayOfWeek) -> Unit
