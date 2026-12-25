package io.github.epicarchitect.calendar.compose.sample.rangesTesting

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal fun testRanges(today: LocalDate): List<ClosedRange<LocalDate>> {
    val firstDay = today.yearMonth.firstDay
    return listOf(
        firstDay.let { it..it },
        firstDay.let {
            it.plus(value = 1, unit = DateTimeUnit.DAY)..it.plus(value = 3, unit = DateTimeUnit.DAY)
        },
        firstDay.let {
            it.plus(value = 13, unit = DateTimeUnit.DAY)..it.plus(value = 55, unit = DateTimeUnit.DAY)
        },
    )
}
