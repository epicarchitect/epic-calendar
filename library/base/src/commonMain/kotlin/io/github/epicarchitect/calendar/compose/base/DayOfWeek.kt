package io.github.epicarchitect.calendar.compose.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus

expect fun DayOfWeek.localized(locale: Locale): String

expect fun firstDayOfWeek(locale: Locale): DayOfWeek

fun dayOfWeekIndex(
    dayOfWeek: DayOfWeek,
    firstDayOfWeek: DayOfWeek,
): Int = (dayOfWeek.isoDayNumber - firstDayOfWeek.isoDayNumber + CalendarConstants.DayOfWeekAmount) %
    CalendarConstants.DayOfWeekAmount

internal fun weekStart(
    date: LocalDate,
    firstDayOfWeek: DayOfWeek,
): LocalDate = date.minus(
    value = dayOfWeekIndex(dayOfWeek = date.dayOfWeek, firstDayOfWeek = firstDayOfWeek),
    unit = DateTimeUnit.DAY,
)

internal fun firstDayOfWeekOrFallback(isoDayNumber: Int?): DayOfWeek =
    DayOfWeek.entries.firstOrNull { it.isoDayNumber == isoDayNumber } ?: DayOfWeek.MONDAY
