package io.github.epicarchitect.calendar.compose.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import kotlin.js.Date

private fun firstDayOfWeekNumber(localeTag: String): dynamic = js(
    """
    (function() {
        try {
            if (typeof Intl === 'undefined' || !Intl.Locale) {
                return undefined;
            }
            var locale = new Intl.Locale(localeTag);
            var info = locale.weekInfo ||
                (typeof locale.getWeekInfo === 'function' ? locale.getWeekInfo() : undefined);
            return info ? info.firstDay : undefined;
        } catch (e) {
            return undefined;
        }
    })()
    """,
)

actual fun DayOfWeek.localized(locale: Locale): String = Date(year = 2023, month = 4, day = ordinal + 1).toLocaleString(
    locale.toLanguageTag(),
    dateLocaleOptions {
        weekday = "short"
    },
)

actual fun firstDayOfWeek(locale: Locale): DayOfWeek =
    firstDayOfWeekOrFallback(firstDayOfWeekNumber(locale.toLanguageTag()) as? Int)
