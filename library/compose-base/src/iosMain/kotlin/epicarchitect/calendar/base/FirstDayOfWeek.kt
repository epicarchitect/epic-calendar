package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import platform.Foundation.NSCalendar

private const val SundayWeekday = 1uL
private const val MondayWeekday = 2uL
private const val TuesdayWeekday = 3uL
private const val WednesdayWeekday = 4uL
private const val ThursdayWeekday = 5uL
private const val FridayWeekday = 6uL
private const val SaturdayWeekday = 7uL

private val iosOrder = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
)

actual fun DayOfWeek.localizedBySystem(): String =
    NSCalendar.currentCalendar.veryShortWeekdaySymbols[iosOrder.indexOf(this)].toString()

actual fun firstDayOfWeekBySystem(): DayOfWeek = when (NSCalendar.currentCalendar.firstWeekday) {
    SundayWeekday -> DayOfWeek.SUNDAY
    MondayWeekday -> DayOfWeek.MONDAY
    TuesdayWeekday -> DayOfWeek.TUESDAY
    WednesdayWeekday -> DayOfWeek.WEDNESDAY
    ThursdayWeekday -> DayOfWeek.THURSDAY
    FridayWeekday -> DayOfWeek.FRIDAY
    SaturdayWeekday -> DayOfWeek.SATURDAY
    else -> DayOfWeek.SUNDAY
}
