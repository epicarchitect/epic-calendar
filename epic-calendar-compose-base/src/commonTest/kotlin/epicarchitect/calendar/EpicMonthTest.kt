package epicarchitect.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EpicMonthTest {

    @Test
    fun containsMatchesOnlyOwnMonth() {
        val february = EpicMonth(2024, Month.FEBRUARY)

        assertTrue(LocalDate(2024, 2, 1) in february)
        assertTrue(LocalDate(2024, 2, 29) in february)
        assertFalse(LocalDate(2024, 1, 31) in february)
        assertFalse(LocalDate(2024, 3, 1) in february)
        assertFalse(LocalDate(2023, 2, 28) in february)
    }

    @Test
    fun numberOfDaysRespectsLeapYears() {
        assertEquals(29, EpicMonth(2024, Month.FEBRUARY).numberOfDays)
        assertEquals(28, EpicMonth(2023, Month.FEBRUARY).numberOfDays)
        assertEquals(28, EpicMonth(1900, Month.FEBRUARY).numberOfDays)
        assertEquals(29, EpicMonth(2000, Month.FEBRUARY).numberOfDays)
        assertEquals(30, EpicMonth(2024, Month.APRIL).numberOfDays)
        assertEquals(31, EpicMonth(2024, Month.JANUARY).numberOfDays)
    }

    @Test
    fun addMonthsHandlesYearBoundaries() {
        assertEquals(
            EpicMonth(2025, Month.JANUARY),
            EpicMonth(2024, Month.DECEMBER).addMonths(1)
        )
        assertEquals(
            EpicMonth(2023, Month.DECEMBER),
            EpicMonth(2024, Month.JANUARY).addMonths(-1)
        )
        assertEquals(
            EpicMonth(2026, Month.MARCH),
            EpicMonth(2024, Month.JANUARY).addMonths(26)
        )
    }

    @Test
    fun addMonthsHandlesMultiYearNegativeSteps() {
        assertEquals(
            EpicMonth(2023, Month.FEBRUARY),
            EpicMonth(2024, Month.MARCH).addMonths(-13)
        )
        assertEquals(
            EpicMonth(2020, Month.DECEMBER),
            EpicMonth(2024, Month.JANUARY).addMonths(-37)
        )
    }

    @Test
    fun addMonthsAndPreviousNextAreConsistent() {
        val month = EpicMonth(2024, Month.JANUARY)

        assertEquals(month.addMonths(-1), month.previous())
        assertEquals(month.addMonths(1), month.next())
        assertEquals(month, month.addMonths(-12).addMonths(12))
    }

    @Test
    fun monthRangeIndexAndSize() {
        val range = EpicMonth(2024, Month.JANUARY)..EpicMonth(2024, Month.DECEMBER)

        assertEquals(12, range.size())
        assertEquals(0, range.indexOf(EpicMonth(2024, Month.JANUARY)))
        assertEquals(11, range.indexOf(EpicMonth(2024, Month.DECEMBER)))
        assertEquals(null, range.indexOf(EpicMonth(2025, Month.JANUARY)))
        assertEquals(EpicMonth(2024, Month.APRIL), range.getByIndex(3))
    }

    @Test
    fun monthRangeIndexAndSizeForReversedRange() {
        val range = EpicMonth(2024, Month.DECEMBER)..EpicMonth(2024, Month.JANUARY)

        assertEquals(12, range.size())
        assertEquals(0, range.indexOf(EpicMonth(2024, Month.DECEMBER)))
        assertEquals(1, range.indexOf(EpicMonth(2024, Month.NOVEMBER)))
        assertEquals(11, range.indexOf(EpicMonth(2024, Month.JANUARY)))
        assertEquals(null, range.indexOf(EpicMonth(2023, Month.DECEMBER)))
        assertEquals(EpicMonth(2024, Month.NOVEMBER), range.getByIndex(1))
    }

    @Test
    fun indexOfAndGetByIndexAreConsistent() {
        listOf(
            EpicMonth(2024, Month.JANUARY)..EpicMonth(2024, Month.DECEMBER),
            EpicMonth(2024, Month.DECEMBER)..EpicMonth(2024, Month.JANUARY)
        ).forEach { range ->
            (0 until range.size()).forEach { index ->
                val month = range.getByIndex(index)
                assertEquals(index, range.indexOf(month))
            }
        }
    }
}
