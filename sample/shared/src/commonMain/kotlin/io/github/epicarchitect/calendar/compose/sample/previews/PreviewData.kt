package io.github.epicarchitect.calendar.compose.sample.previews

import androidx.compose.ui.graphics.Color
import io.github.epicarchitect.calendar.compose.material3.CalendarRanges
import io.github.epicarchitect.calendar.compose.material3.CalendarRangesProvider
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month

internal val previewFocusedDate = LocalDate(year = 2026, month = Month.DECEMBER, day = 1)
internal val previewToday = LocalDate(year = 2026, month = 12, day = 20)
private val previewDateRangeStart = LocalDate(year = 2026, month = Month.JUNE, day = 1)
private val previewDateRangeEnd = LocalDate(year = 2027, month = Month.MAY, day = 31)
internal val previewDateRange = previewDateRangeStart..previewDateRangeEnd

internal val previewRanges = listOf(
    LocalDate(year = 2026, month = 12, day = 1)..LocalDate(year = 2026, month = 12, day = 1),
    LocalDate(year = 2026, month = 12, day = 3)..LocalDate(year = 2026, month = 12, day = 5),
    LocalDate(year = 2026, month = 12, day = 14)..LocalDate(year = 2027, month = 1, day = 10),
)

internal fun previewRangesProvider(color: Color): CalendarRangesProvider = {
    listOf(
        CalendarRanges(
            values = previewRanges,
            color = color,
        ),
    )
}
