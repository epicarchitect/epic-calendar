package io.github.epicarchitect.calendar.compose.base

import androidx.compose.ui.text.intl.Locale
import kotlinx.datetime.DayOfWeek
import kotlin.test.Test
import kotlin.test.assertEquals

class DayOfWeekTest {

    @Test
    fun indexMatchesIsoWeekOrderFromAnyFirstDayOfWeek() {
        isoWeek.forEachIndexed { firstDayIndex, firstDayOfWeek ->
            val expectedOrder = isoWeek.drop(firstDayIndex) + isoWeek.take(firstDayIndex)

            expectedOrder.forEachIndexed { expectedIndex, day ->
                assertEquals(
                    expected = expectedIndex,
                    actual = day.index(firstDayOfWeek),
                    message = "$day must be at index $expectedIndex when $firstDayOfWeek starts the week",
                )
            }
        }
    }

    @Test
    fun indexReturnsConcreteExpectedValues() {
        assertEquals(0, DayOfWeek.MONDAY.index(DayOfWeek.MONDAY))
        assertEquals(1, DayOfWeek.MONDAY.index(DayOfWeek.SUNDAY))
        assertEquals(6, DayOfWeek.SUNDAY.index(DayOfWeek.MONDAY))
        assertEquals(5, DayOfWeek.SATURDAY.index(DayOfWeek.MONDAY))
        assertEquals(6, DayOfWeek.FRIDAY.index(DayOfWeek.SATURDAY))
        assertEquals(1, DayOfWeek.THURSDAY.index(DayOfWeek.WEDNESDAY))
    }

    @Test
    fun indexOfFirstDayOfWeekIsZero() {
        DayOfWeek.entries.forEach { firstDayOfWeek ->
            assertEquals(0, firstDayOfWeek.index(firstDayOfWeek))
        }
    }

    @Test
    fun firstDayOfWeekUsesProvidedLocale() {
        assertEquals(DayOfWeek.SUNDAY, firstDayOfWeek(Locale("en-US")))
        assertEquals(DayOfWeek.MONDAY, firstDayOfWeek(Locale("ru-RU")))
    }

    @Test
    fun firstDayOfWeekOrFallbackUsesMondayForUnresolvedIsoDayNumber() {
        assertEquals(DayOfWeek.MONDAY, firstDayOfWeekOrFallback(null))
        assertEquals(DayOfWeek.MONDAY, firstDayOfWeekOrFallback(0))
        assertEquals(DayOfWeek.MONDAY, firstDayOfWeekOrFallback(8))
        assertEquals(DayOfWeek.SUNDAY, firstDayOfWeekOrFallback(7))
    }
}

private val isoWeek = listOf(
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
    DayOfWeek.SUNDAY,
)
