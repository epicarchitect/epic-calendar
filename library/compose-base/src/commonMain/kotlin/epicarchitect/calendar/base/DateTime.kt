package epicarchitect.calendar.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

fun todayBySystem(timeZone: TimeZone): LocalDate = Clock.System.now().toLocalDateTime(timeZone).date

fun localDateTimeBySystem(timeZone: TimeZone): LocalDateTime = Clock.System.now().toLocalDateTime(timeZone)

internal fun LocalDate?.toSaveableDate(): String = this?.toString().orEmpty()

internal fun String.toLocalDateOrNull(): LocalDate? = if (isEmpty()) null else LocalDate.parse(this)

fun defaultBaseCalendarDateRange(today: LocalDate): ClosedRange<LocalDate> = today.minus(
    value = DefaultBaseCalendarRangeYears,
    unit = DateTimeUnit.YEAR,
)..today.plus(
    value = DefaultBaseCalendarRangeYears,
    unit = DateTimeUnit.YEAR,
)

private const val DefaultBaseCalendarRangeYears = 100
