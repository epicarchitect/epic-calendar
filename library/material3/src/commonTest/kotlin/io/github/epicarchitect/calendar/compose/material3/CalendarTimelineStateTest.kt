package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarTimelineStateTest {

    @Test
    fun scrollTimeStartsFromInitialScrollTime() {
        val state = state(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 8, minute = 30),
        )

        assertEquals(
            expected = LocalTime(hour = 8, minute = 30),
            actual = state.scrollTime,
        )
    }

    @Test
    fun scrollTimeInitialValueIsClampedToVisibleWindow() {
        val config = testTimelineConfig().copy(
            startHour = 6,
            endHour = 22,
        )

        assertEquals(
            expected = LocalTime(hour = 6, minute = 0),
            actual = state(
                config = config,
                initialScrollTime = LocalTime(hour = 5, minute = 0),
            ).scrollTime,
        )
        assertEquals(
            expected = LocalTime(hour = 22, minute = 0),
            actual = state(
                config = config,
                initialScrollTime = LocalTime(hour = 23, minute = 0),
            ).scrollTime,
        )
    }

    @Test
    fun scrollTimeSetterMovesAndClampsWithinVisibleWindow() {
        val state = state(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 8, minute = 0),
        )

        state.scrollTime = LocalTime(hour = 10, minute = 15)
        assertEquals(
            expected = LocalTime(hour = 10, minute = 15),
            actual = state.scrollTime,
        )

        state.scrollTime = LocalTime(hour = 23, minute = 0)
        assertEquals(
            expected = LocalTime(hour = 22, minute = 0),
            actual = state.scrollTime,
        )

        state.scrollTime = LocalTime(hour = 5, minute = 0)
        assertEquals(
            expected = LocalTime(hour = 6, minute = 0),
            actual = state.scrollTime,
        )
    }

    @Test
    fun scrollMinuteMapsToPageOffsetByRowHeight() {
        val state = state(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 8, minute = 0),
        )
        state.scrollMinute = 570f

        assertEquals(
            expected = 224,
            actual = state.scrollOffsetPx(
                minute = state.scrollMinute,
                hourHeightPx = 64f,
            ),
        )
        assertEquals(
            expected = 336,
            actual = state.scrollOffsetPx(
                minute = state.scrollMinute,
                hourHeightPx = 96f,
            ),
        )
        assertEquals(
            expected = LocalTime(hour = 9, minute = 30),
            actual = state.scrollTime,
        )
    }

    @Test
    fun configUpdateKeepsScrollTimeAndClampsToNewWindow() {
        val state = state(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 20, minute = 0),
        )

        state.config = testTimelineConfig().copy(
            startHour = 8,
            endHour = 12,
        )

        assertEquals(
            expected = LocalTime(hour = 12, minute = 0),
            actual = state.scrollTime,
        )
    }

    @Test
    fun saverRestoresScrollMinute() {
        val config = testTimelineConfig().copy(
            startHour = 6,
            endHour = 22,
        )
        val saver = calendarTimelineStateSaver(
            config = config,
            initialScrollTime = LocalTime(hour = 8, minute = 0),
        )
        val scope = object : SaverScope {
            override fun canBeSaved(value: Any): Boolean = true
        }
        val saved = requireNotNull(
            with(saver) {
                scope.save(
                    CalendarTimelineState(
                        config = config,
                        initialScrollTime = LocalTime(hour = 8, minute = 0),
                    ).apply {
                        scrollMinute = 570f
                    },
                )
            },
        )
        val restored = requireNotNull(saver.restore(saved))

        assertEquals(
            expected = 570f,
            actual = restored.scrollMinute,
        )
        assertEquals(
            expected = LocalTime(hour = 9, minute = 30),
            actual = restored.scrollTime,
        )
        assertNull(saver.restore("not-a-minute"))
    }

    private fun state(
        config: TimelineConfig,
        initialScrollTime: LocalTime,
    ): CalendarTimelineState = CalendarTimelineState(
        config = config,
        initialScrollTime = initialScrollTime,
    )
}

private fun testTimelineConfig(): TimelineConfig = TimelineConfig(
    hourHeight = 64.dp,
    timeAxisWidth = 52.dp,
    eventGap = 2.dp,
    eventShape = RoundedCornerShape(8.dp),
    startHour = 0,
    endHour = 24,
)
