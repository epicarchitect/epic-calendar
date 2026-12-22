package epicarchitect.calendar.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

@OptIn(ExperimentalWasmJsInterop::class)
private fun localizedWeekday(
    localeTag: String,
    isoDayNumber: Int,
): String = js(
    "new Date(2023, 4, isoDayNumber).toLocaleString(localeTag, { weekday: 'short' })",
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun firstDayOfWeekNumber(localeTag: String): String = js(
    """(function() {
        var locale = new Intl.Locale(localeTag);
        var info = locale.weekInfo ||
            (typeof locale.getWeekInfo === 'function' ? locale.getWeekInfo() : undefined);
        if (!info) {
            throw new Error('Failed to resolve first day of week');
        }
        return String(info.firstDay);
    })()""",
)

actual fun DayOfWeek.localized(locale: Locale): String = localizedWeekday(locale.toLanguageTag(), isoDayNumber)

actual fun firstDayOfWeek(locale: Locale): DayOfWeek {
    val isoDayNumber = firstDayOfWeekNumber(locale.toLanguageTag()).toInt()

    return DayOfWeek.entries.first { it.isoDayNumber == isoDayNumber }
}
