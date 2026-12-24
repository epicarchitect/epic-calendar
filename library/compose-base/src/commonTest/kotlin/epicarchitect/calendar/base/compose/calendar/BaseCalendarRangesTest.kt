package epicarchitect.calendar.base.compose.calendar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

    @Test
    fun negativeInsetThrows() {
        assertFailsWith<IllegalArgumentException> {
            BaseCalendarRanges(
                values = listOf(LocalDate(2024, 2, 5)..LocalDate(2024, 2, 10)),
                color = Color.Blue,
                inset = (-1).dp,
            )
        }
    }
}
