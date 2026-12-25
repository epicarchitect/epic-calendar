package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal fun pageCount(
    mode: CalendarMode,
    dateRange: ClosedRange<LocalDate>,
    firstDayOfWeek: DayOfWeek,
): Int = pageIndex(
    mode = mode,
    date = dateRange.endInclusive,
    dateRange = dateRange,
    firstDayOfWeek = firstDayOfWeek,
) + 1

internal fun pageIndexOf(
    mode: CalendarMode,
    date: LocalDate,
    dateRange: ClosedRange<LocalDate>,
    firstDayOfWeek: DayOfWeek,
): Int? = if (date in dateRange) {
    pageIndex(
        mode = mode,
        date = date,
        dateRange = dateRange,
        firstDayOfWeek = firstDayOfWeek,
    )
} else {
    null
}

internal fun pageStart(
    mode: CalendarMode,
    index: Int,
    dateRange: ClosedRange<LocalDate>,
    firstDayOfWeek: DayOfWeek,
): LocalDate {
    val pages = pageCount(
        mode = mode,
        dateRange = dateRange,
        firstDayOfWeek = firstDayOfWeek,
    )
    require(index in 0 until pages) {
        "page index $index is outside 0 until $pages"
    }

    return when (mode) {
        CalendarMode.Month -> dateRange.start.yearMonth.plus(
            value = index,
            unit = DateTimeUnit.MONTH,
        ).onDay(1)

        is CalendarMode.Weeks -> weekStart(
            date = dateRange.start,
            firstDayOfWeek = firstDayOfWeek,
        ).plus(
            value = index * mode.count * CalendarConstants.DayOfWeekAmount,
            unit = DateTimeUnit.DAY,
        )

        is CalendarMode.Days -> dateRange.start.plus(
            value = index * mode.count,
            unit = DateTimeUnit.DAY,
        )
    }
}

private fun pageIndex(
    mode: CalendarMode,
    date: LocalDate,
    dateRange: ClosedRange<LocalDate>,
    firstDayOfWeek: DayOfWeek,
): Int = when (mode) {
    CalendarMode.Month -> dateRange.start.yearMonth.monthsUntil(date.yearMonth)

    is CalendarMode.Weeks -> {
        val weeks = weekStart(
            date = dateRange.start,
            firstDayOfWeek = firstDayOfWeek,
        ).daysUntil(
            weekStart(
                date = date,
                firstDayOfWeek = firstDayOfWeek,
            ),
        ) / CalendarConstants.DayOfWeekAmount
        weeks / mode.count
    }

    is CalendarMode.Days -> dateRange.start.daysUntil(date) / mode.count
}

sealed interface CalendarMode {
    data object Month : CalendarMode

    data class Weeks(val count: Int) : CalendarMode {
        init {
            require(count >= 1) { "count must be >= 1, but was $count" }
            require(count <= CalendarConstants.MaxPageCellAmount / CalendarConstants.DayOfWeekAmount) {
                "count is too large: $count"
            }
        }
    }

    data class Days(val count: Int) : CalendarMode {
        init {
            require(count >= 1) { "count must be >= 1, but was $count" }
            require(count <= CalendarConstants.DayOfWeekAmount) {
                "count is too large: $count"
            }
        }
    }
}
