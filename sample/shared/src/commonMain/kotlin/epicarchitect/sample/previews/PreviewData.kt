package epicarchitect.sample.previews

import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRanges
import epicarchitect.calendar.base.compose.calendar.BaseCalendarRangesProvider
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.Month

internal val previewFocusedDate = LocalDate(year = 2026, month = Month.DECEMBER, day = 1)
internal val previewToday = LocalDate(year = 2026, month = 12, day = 20)
internal val previewNow = LocalDateTime(date = previewToday, time = LocalTime(hour = 0, minute = 0))
private val previewDateRangeStart = LocalDate(year = 2026, month = Month.JUNE, day = 1)
private val previewDateRangeEnd = LocalDate(year = 2027, month = Month.MAY, day = 31)
internal val previewDateRange = previewDateRangeStart..previewDateRangeEnd

internal val previewRanges = listOf(
    LocalDate(year = 2026, month = 12, day = 1)..LocalDate(year = 2026, month = 12, day = 1),
    LocalDate(year = 2026, month = 12, day = 3)..LocalDate(year = 2026, month = 12, day = 5),
    LocalDate(year = 2026, month = 12, day = 14)..LocalDate(year = 2027, month = 1, day = 10),
)

internal fun previewRangesProvider(color: Color): BaseCalendarRangesProvider = {
    listOf(
        BaseCalendarRanges(
            values = previewRanges,
            color = color,
        ),
    )
}
