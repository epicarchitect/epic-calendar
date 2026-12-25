package io.github.epicarchitect.calendar.compose.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber

expect fun DayOfWeek.localized(locale: Locale): String

expect fun firstDayOfWeek(locale: Locale): DayOfWeek

fun DayOfWeek.index(firstDayOfWeek: DayOfWeek): Int =
    (isoDayNumber - firstDayOfWeek.isoDayNumber + CalendarConstants.DayOfWeekAmount) %
        CalendarConstants.DayOfWeekAmount

internal fun firstDayOfWeekOrFallback(isoDayNumber: Int?): DayOfWeek =
    DayOfWeek.entries.firstOrNull { it.isoDayNumber == isoDayNumber } ?: DayOfWeek.MONDAY
