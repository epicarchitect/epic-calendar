package io.github.epicarchitect.calendar.compose.sample.rangesTesting

import io.github.epicarchitect.calendar.compose.base.todayBySystem
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

val todayMonth: YearMonth = todayBySystem(TimeZoneContext.System.currentTimeZone()).yearMonth
val testRanges = listOf(
    todayMonth.firstDay.let { it..it },
    todayMonth.firstDay.let {
        it.plus(value = 1, unit = DateTimeUnit.DAY)..it.plus(value = 3, unit = DateTimeUnit.DAY)
    },
    todayMonth.firstDay.let {
        it.plus(value = 13, unit = DateTimeUnit.DAY)..it.plus(value = 55, unit = DateTimeUnit.DAY)
    },
)
