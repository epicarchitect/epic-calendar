package io.github.epicarchitect.calendar.compose.base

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
        try {
            if (typeof Intl === 'undefined' || !Intl.Locale) {
                return '1';
            }
            var locale = new Intl.Locale(localeTag);
            var info = locale.weekInfo ||
                (typeof locale.getWeekInfo === 'function' ? locale.getWeekInfo() : undefined);
            return info ? String(info.firstDay) : '1';
        } catch (e) {
            return '1';
        }
    })()""",
)

actual fun DayOfWeek.localized(locale: Locale): String = localizedWeekday(locale.toLanguageTag(), isoDayNumber)

actual fun firstDayOfWeek(locale: Locale): DayOfWeek =
    firstDayOfWeekOrFallback(firstDayOfWeekNumber(locale.toLanguageTag()).toIntOrNull())
