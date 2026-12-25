package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertFailsWith

class BaseCalendarConfigTest {

    @Test
    fun rowsSpacerHeightMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            testCalendarConfig().copy(rowsSpacerHeight = (-1).dp)
        }
    }

    @Test
    fun dayOfWeekViewHeightMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            testCalendarConfig().copy(dayOfWeekViewHeight = (-1).dp)
        }
    }

    @Test
    fun dayViewHeightMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            testCalendarConfig().copy(dayViewHeight = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            testCalendarConfig().copy(dayViewHeight = (-1).dp)
        }
    }

    @Test
    fun contentPaddingMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            testCalendarConfig().copy(
                contentPadding = PaddingValues(horizontal = (-1).dp),
            )
        }
        assertFailsWith<IllegalArgumentException> {
            testCalendarConfig().copy(
                contentPadding = PaddingValues(vertical = (-1).dp),
            )
        }
    }
}

private fun testCalendarConfig(): BaseCalendarConfig = BaseCalendarConfig(
    rowsSpacerHeight = 4.dp,
    dayOfWeekViewHeight = 40.dp,
    dayViewHeight = 40.dp,
    dayOfWeekShape = RoundedCornerShape(16.dp),
    dayShape = RectangleShape,
    contentPadding = PaddingValues(0.dp),
    displayOutsideDays = true,
    fixedSixWeekGrid = true,
    displayDaysOfWeek = true,
    userScrollEnabled = true,
    zoom = null,
)
