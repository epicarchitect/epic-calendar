package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertFailsWith

class BaseCalendarConfigTest {

    @Test
    fun rowsSpacerHeightMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarConfig().copy(rowsSpacerHeight = (-1).dp)
        }
    }

    @Test
    fun dayOfWeekViewHeightMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarConfig().copy(dayOfWeekViewHeight = (-1).dp)
        }
    }

    @Test
    fun dayViewHeightMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarConfig().copy(dayViewHeight = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarConfig().copy(dayViewHeight = (-1).dp)
        }
    }

    @Test
    fun contentPaddingMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarConfig().copy(
                contentPadding = PaddingValues(horizontal = (-1).dp),
            )
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseCalendarConfig().copy(
                contentPadding = PaddingValues(vertical = (-1).dp),
            )
        }
    }
}
