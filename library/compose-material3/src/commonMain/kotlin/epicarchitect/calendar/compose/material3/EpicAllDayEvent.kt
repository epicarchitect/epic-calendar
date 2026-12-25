package epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate

data class EpicAllDayEvent(
    val startDate: LocalDate,
    val endDateExclusive: LocalDate,
    val key: Any,
    val title: String,
    val subtitle: String? = null,
) {
    init {
        require(endDateExclusive > startDate) {
            "all-day event endDateExclusive must be after startDate"
        }
    }
}

typealias EpicAllDayEventContent = @Composable BoxScope.(EpicAllDayEvent, LocalDate) -> Unit
