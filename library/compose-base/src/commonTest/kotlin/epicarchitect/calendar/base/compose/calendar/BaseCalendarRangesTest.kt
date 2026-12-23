package epicarchitect.calendar.base.compose.calendar

import androidx.compose.ui.graphics.Color
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertFailsWith

class BaseCalendarRangesTest {

    @Test
    fun invertedRangeThrows() {
        assertFailsWith<IllegalArgumentException> {
            BaseCalendarRanges(
                values = listOf(LocalDate(2024, 2, 10)..LocalDate(2024, 2, 5)),
                color = Color.Blue,
            )
        }
    }
}
