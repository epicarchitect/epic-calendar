package epicarchitect.calendar.base.compose.pager.state

import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class BaseCalendarPagerStateTest {

    @Test
    fun monthRangeIndexAndCount() {
        val range = YearMonth(2024, Month.JANUARY)..YearMonth(2024, Month.DECEMBER)

        assertEquals(12, range.monthCount())
        assertEquals(0, range.indexOfMonth(YearMonth(2024, Month.JANUARY)))
        assertEquals(11, range.indexOfMonth(YearMonth(2024, Month.DECEMBER)))
        assertNull(range.indexOfMonth(YearMonth(2025, Month.JANUARY)))
        assertEquals(YearMonth(2024, Month.APRIL), range.monthAt(3))
    }

    @Test
    fun indexOfAndMonthAtAreConsistent() {
        val range = YearMonth(2024, Month.JANUARY)..YearMonth(2024, Month.DECEMBER)

        (0 until range.monthCount()).forEach { index ->
            val month = range.monthAt(index)
            assertEquals(index, range.indexOfMonth(month))
        }
    }

    @Test
    fun reversedMonthRangeIsRejected() {
        val range = YearMonth(2024, Month.DECEMBER)..YearMonth(2024, Month.JANUARY)

        assertFailsWith<IllegalArgumentException> {
            BaseCalendarPagerState(
                monthRange = range,
                pagerState = androidx.compose.foundation.pager.PagerState(pageCount = { 1 }),
                monthConfig = defaultBaseMonthCalendarConfig(),
            )
        }
    }
}
