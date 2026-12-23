package epicarchitect.calendar.base

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

fun todayBySystem(timeZone: TimeZone): LocalDate = Clock.System.now().toLocalDateTime(timeZone).date

fun localDateTimeBySystem(timeZone: TimeZone): LocalDateTime = Clock.System.now().toLocalDateTime(timeZone)

@Composable
fun rememberLocalDateTime(timeZone: TimeZone = TimeZoneContext.System.currentTimeZone()): LocalDateTime {
    var current by remember(timeZone) { mutableStateOf(localDateTimeBySystem(timeZone)) }
    LaunchedEffect(timeZone) {
        while (true) {
            current = localDateTimeBySystem(timeZone)
            val millis = Clock.System.now().toEpochMilliseconds()
            delay(MillisPerMinute - millis % MillisPerMinute)
        }
    }
    return current
}

internal fun LocalDate?.toSaveableDate(): String = this?.toString().orEmpty()

internal fun String.toLocalDateOrNull(): LocalDate? = if (isEmpty()) {
    null
} else {
    try {
        LocalDate.parse(this)
    } catch (_: IllegalArgumentException) {
        null
    }
}

internal fun String.toLocalDateTimeOrNull(): LocalDateTime? = if (isEmpty()) {
    null
} else {
    try {
        LocalDateTime.parse(this)
    } catch (_: IllegalArgumentException) {
        null
    }
}

fun defaultBaseCalendarDateRange(today: LocalDate): ClosedRange<LocalDate> = today.minus(
    value = DefaultBaseCalendarRangeYears,
    unit = DateTimeUnit.YEAR,
)..today.plus(
    value = DefaultBaseCalendarRangeYears,
    unit = DateTimeUnit.YEAR,
)

private const val DefaultBaseCalendarRangeYears = 100
private const val MillisPerMinute = 60_000L
