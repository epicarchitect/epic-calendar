package epicarchitect.calendar.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal fun calculateEpicCalendarPage(
    pageDate: LocalDate,
    mode: EpicCalendarMode,
    firstDayOfWeek: DayOfWeek,
    fixedSixWeekGrid: Boolean,
): EpicCalendarPage = when (mode) {
    EpicCalendarMode.Month -> monthPage(
        pageDate = pageDate,
        firstDayOfWeek = firstDayOfWeek,
        fixedSixWeekGrid = fixedSixWeekGrid,
    )

    is EpicCalendarMode.Weeks -> weeksPage(
        pageDate = pageDate,
        count = mode.count,
        firstDayOfWeek = firstDayOfWeek,
    )

    is EpicCalendarMode.Days -> daysPage(
        pageDate = pageDate,
        count = mode.count,
    )
}

private fun monthPage(
    pageDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    fixedSixWeekGrid: Boolean,
): EpicCalendarPage {
    val month = pageDate.yearMonth
    val monthFirstDate = month.onDay(1)
    val monthLastDate = month.onDay(month.numberOfDays)
    val leadingDays = monthFirstDate.dayOfWeek.index(firstDayOfWeek)
    val monthCellCount = leadingDays + month.numberOfDays
    val rowCount = if (fixedSixWeekGrid) {
        EpicCalendarConstants.FixedMonthRowAmount
    } else {
        (monthCellCount + EpicCalendarConstants.DayOfWeekAmount - 1) /
            EpicCalendarConstants.DayOfWeekAmount
    }
    val firstDate = monthFirstDate.minus(
        value = leadingDays,
        unit = DateTimeUnit.DAY,
    )

    return page(
        currentRange = monthFirstDate..monthLastDate,
        firstDate = firstDate,
        cellCount = rowCount * EpicCalendarConstants.DayOfWeekAmount,
        columnCount = EpicCalendarConstants.DayOfWeekAmount,
    )
}

private fun weeksPage(
    pageDate: LocalDate,
    count: Int,
    firstDayOfWeek: DayOfWeek,
): EpicCalendarPage {
    val firstDate = pageDate.minus(
        value = pageDate.dayOfWeek.index(firstDayOfWeek),
        unit = DateTimeUnit.DAY,
    )
    val cellCount = count * EpicCalendarConstants.DayOfWeekAmount
    val lastDate = firstDate.plus(
        value = cellCount - 1,
        unit = DateTimeUnit.DAY,
    )

    return page(
        currentRange = firstDate..lastDate,
        firstDate = firstDate,
        cellCount = cellCount,
        columnCount = EpicCalendarConstants.DayOfWeekAmount,
    )
}

private fun daysPage(
    pageDate: LocalDate,
    count: Int,
): EpicCalendarPage = page(
    currentRange = pageDate..pageDate.plus(
        value = count - 1,
        unit = DateTimeUnit.DAY,
    ),
    firstDate = pageDate,
    cellCount = count,
    columnCount = count,
)

private fun page(
    currentRange: ClosedRange<LocalDate>,
    firstDate: LocalDate,
    cellCount: Int,
    columnCount: Int,
): EpicCalendarPage = EpicCalendarPage(
    currentRange = currentRange,
    rows = List(cellCount / columnCount) { row ->
        List(columnCount) { column ->
            firstDate.plus(
                value = row * columnCount + column,
                unit = DateTimeUnit.DAY,
            )
        }
    },
)
