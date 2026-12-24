package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseTimelineConfigTest {

    @Test
    fun startAndEndMinutesAreDerivedFromHours() {
        val config = testTimelineConfig().copy(
            startHour = 6,
            endHour = 22,
        )

        assertEquals(expected = 360, actual = config.startMinute)
        assertEquals(expected = 1320, actual = config.endMinute)
    }

    @Test
    fun hourHeightMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(hourHeight = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(hourHeight = (-1).dp)
        }
    }

    @Test
    fun timeAxisWidthMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(timeAxisWidth = (-1).dp)
        }
    }

    @Test
    fun allDayEventHeightMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(allDayEventHeight = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(allDayEventHeight = (-1).dp)
        }
    }

    @Test
    fun eventGapMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(eventGap = (-1).dp)
        }
    }

    @Test
    fun startHourMustBeInRange() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(startHour = -1)
        }
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(startHour = 24)
        }
    }

    @Test
    fun endHourMustBeInRange() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(endHour = 0)
        }
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(endHour = 25)
        }
    }

    @Test
    fun startHourMustBeBeforeEndHour() {
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(
                startHour = 12,
                endHour = 12,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            testTimelineConfig().copy(
                startHour = 13,
                endHour = 12,
            )
        }
    }
}

private fun testTimelineConfig(): BaseTimelineConfig = BaseTimelineConfig(
    hourHeight = 64.dp,
    timeAxisWidth = 52.dp,
    allDayEventHeight = 30.dp,
    eventGap = 2.dp,
    eventShape = RoundedCornerShape(8.dp),
    allDayShape = RoundedCornerShape(7.dp),
    gridLineColor = Color.Transparent,
    startHour = 0,
    endHour = 24,
    showAllDayEvents = true,
)
