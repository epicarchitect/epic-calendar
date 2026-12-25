package epicarchitect.calendar.compose.material3

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class EpicAllDayEventTest {

    private val date = LocalDate(2026, 3, 10)
    private val nextDate = LocalDate(2026, 3, 11)

    @Test
    fun allDayEventStoresDatesWithoutTime() {
        val item = EpicAllDayEvent(
            startDate = date,
            endDateExclusive = nextDate,
            key = "all-day",
            title = "All day",
            subtitle = "Details",
        )

        assertEquals(expected = date, actual = item.startDate)
        assertEquals(expected = nextDate, actual = item.endDateExclusive)
        assertEquals(expected = "all-day", actual = item.key)
        assertEquals(expected = "All day", actual = item.title)
        assertEquals(expected = "Details", actual = item.subtitle)
    }

    @Test
    fun allDayEventSubtitleDefaultsToNull() {
        val item = EpicAllDayEvent(
            startDate = date,
            endDateExclusive = nextDate,
            key = "all-day",
            title = "All day",
        )

        assertNull(actual = item.subtitle)
    }

    @Test
    fun allDayEventWithEndNotAfterStartIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            EpicAllDayEvent(
                startDate = date,
                endDateExclusive = date,
                key = "all-day",
                title = "All day",
            )
        }
        assertFailsWith<IllegalArgumentException> {
            EpicAllDayEvent(
                startDate = nextDate,
                endDateExclusive = date,
                key = "all-day",
                title = "All day",
            )
        }
    }
}
