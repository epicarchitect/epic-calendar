package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DateTimeTest {

    @Test
    fun containsMatchesOnlyOwnMonth() {
        val february = YearMonth(2024, Month.FEBRUARY)

        assertTrue(LocalDate(2024, 2, 1) in february)
        assertTrue(LocalDate(2024, 2, 29) in february)
        assertFalse(LocalDate(2024, 1, 31) in february)
        assertFalse(LocalDate(2024, 3, 1) in february)
        assertFalse(LocalDate(2023, 2, 28) in february)
    }
}
