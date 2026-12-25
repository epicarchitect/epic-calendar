package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal fun calculateCalendarPage(
    dateRange: ClosedRange<LocalDate>,
    mode: CalendarMode,
    firstDayOfWeek: DayOfWeek,
    index: Int,
    fixedSixWeekGrid: Boolean,
): CalendarPage {
    val pageDate = pageStart(
        mode = mode,
        index = index,
        dateRange = dateRange,
        firstDayOfWeek = firstDayOfWeek,
    )
    val page = when (mode) {
        CalendarMode.Month -> monthPage(
            pageDate = pageDate,
            mode = CalendarMode.Month,
            firstDayOfWeek = firstDayOfWeek,
            fixedSixWeekGrid = fixedSixWeekGrid,
        )

        is CalendarMode.Weeks -> weeksPage(
            pageDate = pageDate,
            mode = mode,
        )

        is CalendarMode.Days -> daysPage(
            pageDate = pageDate,
            mode = mode,
        )
    }
    return CalendarPage(
        currentRange = clipToDateRange(range = page.currentRange, dateRange = dateRange),
        rows = page.rows,
    )
}

internal fun calculateCalendarPageRange(
    dateRange: ClosedRange<LocalDate>,
    mode: CalendarMode,
    firstDayOfWeek: DayOfWeek,
    index: Int,
): ClosedRange<LocalDate> = clipToDateRange(
    range = rawPageRange(
        pageDate = pageStart(
            mode = mode,
            index = index,
            dateRange = dateRange,
            firstDayOfWeek = firstDayOfWeek,
        ),
        mode = mode,
    ),
    dateRange = dateRange,
)

private fun rawPageRange(
    pageDate: LocalDate,
    mode: CalendarMode,
): ClosedRange<LocalDate> = when (mode) {
    CalendarMode.Month -> {
        val month = pageDate.yearMonth
        month.onDay(1)..month.onDay(month.numberOfDays)
    }

    is CalendarMode.Weeks -> pageDate..pageDate.plus(
        value = mode.count * CalendarConstants.DayOfWeekAmount - 1,
        unit = DateTimeUnit.DAY,
    )

    is CalendarMode.Days -> pageDate..pageDate.plus(
        value = mode.count - 1,
        unit = DateTimeUnit.DAY,
    )
}

private fun clipToDateRange(
    range: ClosedRange<LocalDate>,
    dateRange: ClosedRange<LocalDate>,
): ClosedRange<LocalDate> = maxOf(
    a = range.start,
    b = dateRange.start,
)..minOf(
    a = range.endInclusive,
    b = dateRange.endInclusive,
)

private fun monthPage(
    pageDate: LocalDate,
    mode: CalendarMode.Month,
    firstDayOfWeek: DayOfWeek,
    fixedSixWeekGrid: Boolean,
): CalendarPage {
    val currentRange = rawPageRange(
        pageDate = pageDate,
        mode = mode,
    )
    val monthFirstDate = currentRange.start
    val leadingDays = dayOfWeekIndex(
        dayOfWeek = monthFirstDate.dayOfWeek,
        firstDayOfWeek = firstDayOfWeek,
    )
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
): CalendarPage {
    val currentRange = rawPageRange(
        pageDate = pageDate,
        mode = mode,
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
): CalendarPage {
    val currentRange = rawPageRange(
        pageDate = pageDate,
        mode = mode,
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
