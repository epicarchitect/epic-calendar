package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.LocalDate

/**
 * A calendar page grid.
 *
 * [currentRange] is clipped to the calendar's date range. [rows] keep complete grid cells for
 * alignment, so they may contain dates outside [currentRange] (adjacent month days or edge days of
 * partial weeks/days pages).
 */
internal class CalendarPage(
    val currentRange: ClosedRange<LocalDate>,
    val rows: List<List<LocalDate>>,
) {
    val firstDate: LocalDate get() = rows.first().first()

    val lastDate: LocalDate get() = rows.last().last()

    val columnCount: Int get() = rows.first().size
}
