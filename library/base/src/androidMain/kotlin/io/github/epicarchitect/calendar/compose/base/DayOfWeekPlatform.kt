package io.github.epicarchitect.calendar.compose.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.time.DayOfWeek as JavaDayOfWeek
import java.util.Locale as JavaLocale

actual fun firstDayOfWeek(locale: Locale): DayOfWeek = DayOfWeek.valueOf(
    WeekFields.of(
        JavaLocale.forLanguageTag(locale.toLanguageTag()),
    ).firstDayOfWeek.name,
)

actual fun DayOfWeek.localized(locale: Locale): String = JavaDayOfWeek.valueOf(name).getDisplayName(
    TextStyle.SHORT,
    JavaLocale.forLanguageTag(locale.toLanguageTag()),
)
