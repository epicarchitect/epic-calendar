package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.YearMonth
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

fun todayBySystem(): LocalDate = todayBySystem(TimeZoneContext.System.currentTimeZone())

fun todayBySystem(timeZone: TimeZone): LocalDate = Clock.System.now().toLocalDateTime(timeZone).date

operator fun YearMonth.contains(date: LocalDate): Boolean = date.year == year && date.month == month
