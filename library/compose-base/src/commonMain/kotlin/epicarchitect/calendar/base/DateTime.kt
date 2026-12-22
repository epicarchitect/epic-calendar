package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

fun todayBySystem(): LocalDate = todayBySystem(TimeZoneContext.System.currentTimeZone())

fun todayBySystem(timeZone: TimeZone): LocalDate = Clock.System.now().toLocalDateTime(timeZone).date

fun localDateTimeBySystem(): LocalDateTime =
    Clock.System.now().toLocalDateTime(TimeZoneContext.System.currentTimeZone())
