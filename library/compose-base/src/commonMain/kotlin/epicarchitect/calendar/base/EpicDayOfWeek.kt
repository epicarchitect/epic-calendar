package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber

expect fun DayOfWeek.localizedBySystem(): String

expect fun firstDayOfWeekBySystem(): DayOfWeek

fun daysOfWeekSortedBy(firstDayOfWeek: DayOfWeek) = DayOfWeek.values().let {
    val n = it.size - firstDayOfWeek.ordinal
    it.takeLast(n) + it.dropLast(n)
}

fun DayOfWeek.index(firstDayOfWeek: DayOfWeek): Int =
    (isoDayNumber - firstDayOfWeek.isoDayNumber + EpicCalendarConstants.DayOfWeekAmount) %
        EpicCalendarConstants.DayOfWeekAmount
