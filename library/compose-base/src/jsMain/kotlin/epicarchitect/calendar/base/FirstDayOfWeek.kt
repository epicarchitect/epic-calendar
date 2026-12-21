package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber
import kotlin.js.Date

private fun navigatorFirstDayOfWeek(): dynamic = js(
    """
    (function() {
        if (typeof Intl === 'undefined' || !Intl.Locale ||
            typeof navigator === 'undefined' || !navigator.language) {
            return undefined;
        }
        var locale = new Intl.Locale(navigator.language);
        var info = locale.weekInfo ||
            (typeof locale.getWeekInfo === 'function' ? locale.getWeekInfo() : undefined);
        return info ? info.firstDay : undefined;
    })()
    """,
)

actual fun DayOfWeek.localizedBySystem(): String = Date(year = 2023, month = 4, day = ordinal + 1).toLocaleString(
    "weekday",
    dateLocaleOptions {
        weekday = "short"
    },
)

actual fun firstDayOfWeekBySystem(): DayOfWeek {
    val isoDayNumber = try {
        navigatorFirstDayOfWeek() as? Int
    } catch (error: Throwable) {
        console.warn("Failed to resolve first day of week", error)
        null
    } ?: return DayOfWeek.MONDAY

    return DayOfWeek.entries.firstOrNull { it.isoDayNumber == isoDayNumber }
        ?: DayOfWeek.MONDAY
}
