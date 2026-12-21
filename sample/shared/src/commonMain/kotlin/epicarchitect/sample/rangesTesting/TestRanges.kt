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
        it.plus(1, DateTimeUnit.DAY)..it.plus(3, DateTimeUnit.DAY)
    },
    currentMonth.firstDay.let {
        it.plus(13, DateTimeUnit.DAY)..it.plus(55, DateTimeUnit.DAY)
    }
)
