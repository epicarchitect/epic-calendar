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
        mode = EpicCalendarMode.Month,
        firstDayOfWeek = firstDayOfWeek,
        fixedSixWeekGrid = fixedSixWeekGrid,
    )

    is EpicCalendarMode.Weeks -> weeksPage(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )

    is EpicCalendarMode.Days -> daysPage(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )
}

internal fun calculateEpicCalendarPageRange(
    pageDate: LocalDate,
    mode: EpicCalendarMode,
    firstDayOfWeek: DayOfWeek,
): ClosedRange<LocalDate> = when (mode) {
    EpicCalendarMode.Month -> {
        val month = pageDate.yearMonth
        month.onDay(1)..month.onDay(month.numberOfDays)
    }

    is EpicCalendarMode.Weeks -> {
        val firstDate = pageDate.minus(
            value = pageDate.dayOfWeek.index(firstDayOfWeek),
            unit = DateTimeUnit.DAY,
        )
        firstDate..firstDate.plus(
            value = mode.count * EpicCalendarConstants.DayOfWeekAmount - 1,
            unit = DateTimeUnit.DAY,
        )
    }

    is EpicCalendarMode.Days -> pageDate..pageDate.plus(
        value = mode.count - 1,
        unit = DateTimeUnit.DAY,
    )
}

private fun monthPage(
    pageDate: LocalDate,
    mode: EpicCalendarMode.Month,
    firstDayOfWeek: DayOfWeek,
    fixedSixWeekGrid: Boolean,
): EpicCalendarPage {
    val currentRange = calculateEpicCalendarPageRange(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )
    val monthFirstDate = currentRange.start
    val leadingDays = monthFirstDate.dayOfWeek.index(firstDayOfWeek)
    val monthCellCount = leadingDays + pageDate.yearMonth.numberOfDays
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
        currentRange = currentRange,
        firstDate = firstDate,
        cellCount = rowCount * EpicCalendarConstants.DayOfWeekAmount,
        columnCount = EpicCalendarConstants.DayOfWeekAmount,
    )
}

private fun weeksPage(
    pageDate: LocalDate,
    mode: EpicCalendarMode.Weeks,
    firstDayOfWeek: DayOfWeek,
): EpicCalendarPage {
    val currentRange = calculateEpicCalendarPageRange(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )
    val cellCount = mode.count * EpicCalendarConstants.DayOfWeekAmount

    return page(
        currentRange = currentRange,
        firstDate = currentRange.start,
        cellCount = cellCount,
        columnCount = EpicCalendarConstants.DayOfWeekAmount,
    )
}

private fun daysPage(
    pageDate: LocalDate,
    mode: EpicCalendarMode.Days,
    firstDayOfWeek: DayOfWeek,
): EpicCalendarPage {
    val currentRange = calculateEpicCalendarPageRange(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )

    return page(
        currentRange = currentRange,
        firstDate = pageDate,
        cellCount = mode.count,
        columnCount = mode.count,
    )
}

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
