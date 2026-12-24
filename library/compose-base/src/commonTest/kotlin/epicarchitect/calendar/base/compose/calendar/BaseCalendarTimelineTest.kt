package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class BaseCalendarTimelineTest {

    @Test
    fun scrollTimeStartsFromInitialScrollTime() {
        val timeline = timeline(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 8, minute = 30),
        )

        assertEquals(
            expected = LocalTime(hour = 8, minute = 30),
            actual = timeline.scrollTime,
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
            actual = timeline(
                config = config,
                initialScrollTime = LocalTime(hour = 5, minute = 0),
            ).scrollTime,
        )
        assertEquals(
            expected = LocalTime(hour = 22, minute = 0),
            actual = timeline(
                config = config,
                initialScrollTime = LocalTime(hour = 23, minute = 0),
            ).scrollTime,
        )
    }

    @Test
    fun scrollTimeSetterMovesAndClampsWithinVisibleWindow() {
        val timeline = timeline(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 8, minute = 0),
        )

        timeline.scrollTime = LocalTime(hour = 10, minute = 15)
        assertEquals(
            expected = LocalTime(hour = 10, minute = 15),
            actual = timeline.scrollTime,
        )

        timeline.scrollTime = LocalTime(hour = 23, minute = 0)
        assertEquals(
            expected = LocalTime(hour = 22, minute = 0),
            actual = timeline.scrollTime,
        )

        timeline.scrollTime = LocalTime(hour = 5, minute = 0)
        assertEquals(
            expected = LocalTime(hour = 6, minute = 0),
            actual = timeline.scrollTime,
        )
    }

    @Test
    fun scrollMinuteMapsToPageOffsetByRowHeight() {
        val timeline = timeline(
            config = testTimelineConfig().copy(
                startHour = 6,
                endHour = 22,
            ),
            initialScrollTime = LocalTime(hour = 8, minute = 0),
        )
        timeline.scrollMinute = 570f

        assertEquals(
            expected = 224,
            actual = timeline.scrollOffsetPx(
                minute = timeline.scrollMinute,
                hourHeightPx = 64f,
            ),
        )
        assertEquals(
            expected = 336,
            actual = timeline.scrollOffsetPx(
                minute = timeline.scrollMinute,
                hourHeightPx = 96f,
            ),
        )
        assertEquals(
            expected = LocalTime(hour = 9, minute = 30),
            actual = timeline.scrollTime,
        )
    }

    private fun timeline(
        config: BaseTimelineConfig,
        initialScrollTime: LocalTime,
    ): BaseCalendarTimeline = BaseCalendarTimeline(
        events = { emptyList() },
        timeLabelContent = {},
        config = config,
        initialScrollTime = initialScrollTime,
        timeSelection = null,
        selectionContent = null,
    )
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
