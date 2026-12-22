package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber

expect fun DayOfWeek.localizedBySystem(): String

expect fun firstDayOfWeekBySystem(): DayOfWeek

fun DayOfWeek.index(firstDayOfWeek: DayOfWeek): Int =
    (isoDayNumber - firstDayOfWeek.isoDayNumber + EpicCalendarConstants.DayOfWeekAmount) %
        EpicCalendarConstants.DayOfWeekAmount
