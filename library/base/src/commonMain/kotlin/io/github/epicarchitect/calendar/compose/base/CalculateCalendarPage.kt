package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal fun calculateCalendarPage(
    pageDate: LocalDate,
    mode: CalendarMode,
    firstDayOfWeek: DayOfWeek,
    fixedSixWeekGrid: Boolean,
): CalendarPage = when (mode) {
    CalendarMode.Month -> monthPage(
        pageDate = pageDate,
        mode = CalendarMode.Month,
        firstDayOfWeek = firstDayOfWeek,
        fixedSixWeekGrid = fixedSixWeekGrid,
    )

    is CalendarMode.Weeks -> weeksPage(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )

    is CalendarMode.Days -> daysPage(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )
}

internal fun calculateCalendarPageRange(
    pageDate: LocalDate,
    mode: CalendarMode,
    firstDayOfWeek: DayOfWeek,
): ClosedRange<LocalDate> = when (mode) {
    CalendarMode.Month -> {
        val month = pageDate.yearMonth
        month.onDay(1)..month.onDay(month.numberOfDays)
    }

    is CalendarMode.Weeks -> {
        val firstDate = pageDate.minus(
            value = pageDate.dayOfWeek.index(firstDayOfWeek),
            unit = DateTimeUnit.DAY,
        )
        firstDate..firstDate.plus(
            value = mode.count * CalendarConstants.DayOfWeekAmount - 1,
            unit = DateTimeUnit.DAY,
        )
    }

    is CalendarMode.Days -> pageDate..pageDate.plus(
        value = mode.count - 1,
        unit = DateTimeUnit.DAY,
    )
}

private fun monthPage(
    pageDate: LocalDate,
    mode: CalendarMode.Month,
    firstDayOfWeek: DayOfWeek,
    fixedSixWeekGrid: Boolean,
): CalendarPage {
    val currentRange = calculateCalendarPageRange(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )
    val monthFirstDate = currentRange.start
    val leadingDays = monthFirstDate.dayOfWeek.index(firstDayOfWeek)
    val monthCellCount = leadingDays + pageDate.yearMonth.numberOfDays
    val rowCount = if (fixedSixWeekGrid) {
        CalendarConstants.FixedMonthRowAmount
    } else {
        (monthCellCount + CalendarConstants.DayOfWeekAmount - 1) /
            CalendarConstants.DayOfWeekAmount
    }
    val firstDate = monthFirstDate.minus(
        value = leadingDays,
        unit = DateTimeUnit.DAY,
    )

    return page(
        currentRange = currentRange,
        firstDate = firstDate,
        cellCount = rowCount * CalendarConstants.DayOfWeekAmount,
        columnCount = CalendarConstants.DayOfWeekAmount,
    )
}

private fun weeksPage(
    pageDate: LocalDate,
    mode: CalendarMode.Weeks,
    firstDayOfWeek: DayOfWeek,
): CalendarPage {
    val currentRange = calculateCalendarPageRange(
        pageDate = pageDate,
        mode = mode,
        firstDayOfWeek = firstDayOfWeek,
    )
    val cellCount = mode.count * CalendarConstants.DayOfWeekAmount

    return page(
        currentRange = currentRange,
        firstDate = currentRange.start,
        cellCount = cellCount,
        columnCount = CalendarConstants.DayOfWeekAmount,
    )
}

private fun daysPage(
    pageDate: LocalDate,
    mode: CalendarMode.Days,
    firstDayOfWeek: DayOfWeek,
): CalendarPage {
    val currentRange = calculateCalendarPageRange(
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
): CalendarPage = CalendarPage(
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
