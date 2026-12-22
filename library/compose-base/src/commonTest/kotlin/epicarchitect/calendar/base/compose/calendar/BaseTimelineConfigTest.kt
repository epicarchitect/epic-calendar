package epicarchitect.calendar.base.compose.calendar

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseTimelineConfigTest {

    @Test
    fun defaultConfigHasValidValues() {
        val config = defaultBaseTimelineConfig()

        assertEquals(expected = 64.dp, actual = config.hourHeight)
        assertEquals(expected = 52.dp, actual = config.timeAxisWidth)
        assertEquals(expected = 58.dp, actual = config.dayHeaderHeight)
        assertEquals(expected = 30.dp, actual = config.allDayEventHeight)
        assertEquals(expected = 2.dp, actual = config.eventGap)
        assertEquals(expected = 0, actual = config.startHour)
        assertEquals(expected = 24, actual = config.endHour)
        assertEquals(expected = 0, actual = config.startMinute)
        assertEquals(expected = 1440, actual = config.endMinute)
    }

    @Test
    fun startAndEndMinutesAreDerivedFromHours() {
        val config = defaultBaseTimelineConfig().copy(
            startHour = 6,
            endHour = 22,
        )

        assertEquals(expected = 360, actual = config.startMinute)
        assertEquals(expected = 1320, actual = config.endMinute)
    }

    @Test
    fun hourHeightMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(hourHeight = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(hourHeight = (-1).dp)
        }
    }

    @Test
    fun timeAxisWidthMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(timeAxisWidth = (-1).dp)
        }
    }

    @Test
    fun dayHeaderHeightMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(dayHeaderHeight = (-1).dp)
        }
    }

    @Test
    fun allDayEventHeightMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(allDayEventHeight = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(allDayEventHeight = (-1).dp)
        }
    }

    @Test
    fun eventGapMustBeNonNegative() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(eventGap = (-1).dp)
        }
    }

    @Test
    fun startHourMustBeInRange() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(startHour = -1)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(startHour = 24)
        }
    }

    @Test
    fun endHourMustBeInRange() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(endHour = 0)
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(endHour = 25)
        }
    }

    @Test
    fun startHourMustBeBeforeEndHour() {
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(
                startHour = 12,
                endHour = 12,
            )
        }
        assertFailsWith<IllegalArgumentException> {
            defaultBaseTimelineConfig().copy(
                startHour = 13,
                endHour = 12,
            )
        }
    }
}
