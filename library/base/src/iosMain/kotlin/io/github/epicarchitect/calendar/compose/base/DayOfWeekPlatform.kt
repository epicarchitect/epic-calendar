package io.github.epicarchitect.calendar.compose.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSLocale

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

actual fun DayOfWeek.localized(locale: Locale): String =
    calendarFor(locale).veryShortWeekdaySymbols[iosOrder.indexOf(this)].toString()

actual fun firstDayOfWeek(locale: Locale): DayOfWeek = when (calendarFor(locale).firstWeekday) {
    SundayWeekday -> DayOfWeek.SUNDAY
    MondayWeekday -> DayOfWeek.MONDAY
    TuesdayWeekday -> DayOfWeek.TUESDAY
    WednesdayWeekday -> DayOfWeek.WEDNESDAY
    ThursdayWeekday -> DayOfWeek.THURSDAY
    FridayWeekday -> DayOfWeek.FRIDAY
    SaturdayWeekday -> DayOfWeek.SATURDAY
    else -> DayOfWeek.SUNDAY
}

private fun calendarFor(locale: Locale): NSCalendar = NSCalendar(
    calendarIdentifier = NSCalendarIdentifierGregorian,
).apply {
    this.locale = NSLocale(localeIdentifier = locale.toLanguageTag().replace('-', '_'))
}
