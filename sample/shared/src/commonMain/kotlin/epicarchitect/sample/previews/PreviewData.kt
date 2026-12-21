package epicarchitect.sample.previews

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth

internal val previewMonth = YearMonth(year = 2026, month = Month.DECEMBER)
internal val previewToday = LocalDate(year = 2026, month = 12, day = 20)
internal val previewMonthRange =
    YearMonth(year = 2026, month = Month.JUNE)..YearMonth(year = 2027, month = Month.MAY)

internal val previewRanges = listOf(
    LocalDate(year = 2026, month = 12, day = 1)..LocalDate(year = 2026, month = 12, day = 1),
    LocalDate(year = 2026, month = 12, day = 3)..LocalDate(year = 2026, month = 12, day = 5),
    LocalDate(year = 2026, month = 12, day = 14)..LocalDate(year = 2027, month = 1, day = 10),
)
