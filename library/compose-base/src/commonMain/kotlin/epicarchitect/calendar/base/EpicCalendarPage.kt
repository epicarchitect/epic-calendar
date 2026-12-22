package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate

class EpicCalendarPage internal constructor(
    val currentRange: ClosedRange<LocalDate>,
    val rows: List<List<LocalDate>>,
) {
    val firstDate: LocalDate get() = rows.first().first()

    val lastDate: LocalDate get() = rows.last().last()

    val columnCount: Int get() = rows.first().size
}
