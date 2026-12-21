package epicarchitect.sample.rangesTesting

import epicarchitect.calendar.base.todayBySystem
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.YearMonth
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

val currentMonth: YearMonth = todayBySystem().yearMonth
val testRanges = listOf(
    currentMonth.firstDay.let { it..it },
    currentMonth.firstDay.let {
        it.plus(value = 1, unit = DateTimeUnit.DAY)..it.plus(value = 3, unit = DateTimeUnit.DAY)
    },
    currentMonth.firstDay.let {
        it.plus(value = 13, unit = DateTimeUnit.DAY)..it.plus(value = 55, unit = DateTimeUnit.DAY)
    },
)
