package epicarchitect.calendar.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import kotlin.js.Date

private fun firstDayOfWeekNumber(localeTag: String): dynamic = js(
    """
    (function() {
        if (typeof Intl === 'undefined' || !Intl.Locale) {
            return undefined;
        }
        var locale = new Intl.Locale(localeTag);
        var info = locale.weekInfo ||
            (typeof locale.getWeekInfo === 'function' ? locale.getWeekInfo() : undefined);
        return info ? info.firstDay : undefined;
    })()
    """,
)

actual fun DayOfWeek.localized(locale: Locale): String = Date(year = 2023, month = 4, day = ordinal + 1).toLocaleString(
    locale.toLanguageTag(),
    dateLocaleOptions {
        weekday = "short"
    },
)

actual fun firstDayOfWeek(locale: Locale): DayOfWeek {
    val isoDayNumber = firstDayOfWeekNumber(locale.toLanguageTag()) as? Int
        ?: error("Failed to resolve first day of week")

    return DayOfWeek.entries.first { it.isoDayNumber == isoDayNumber }
}
