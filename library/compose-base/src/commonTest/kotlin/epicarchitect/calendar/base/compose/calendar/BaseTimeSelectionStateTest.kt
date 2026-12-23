package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.graphics.Color
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class BaseTimeSelectionStateTest {

    @Test
    fun selectionCanBeSetAndCleared() {
        val state = BaseTimeSelectionState()
        val start = LocalDateTime(LocalDate(2026, 12, 22), LocalTime(9, 0))
        val end = LocalDateTime(LocalDate(2026, 12, 22), LocalTime(10, 30))

        state.setSelection(start = start, endExclusive = end)

        assertEquals(start, state.selection?.start)
        assertEquals(end, state.selection?.endExclusive)

        state.clear()

        assertNull(state.selection)
    }

    @Test
    fun selectionRejectsEmptyRange() {
        assertFailsWith<IllegalArgumentException> {
            BaseTimeSelection(
                start = LocalDateTime(LocalDate(2026, 12, 22), LocalTime(9, 0)),
                endExclusive = LocalDateTime(LocalDate(2026, 12, 22), LocalTime(9, 0)),
            )
        }
    }

    @Test
    fun snapMinutesMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            BaseTimeSelectionState(snapMinutes = 0)
        }
    }

    @Test
    fun timelineRejectsSnapLargerThanVisibleWindow() {
        assertFailsWith<IllegalArgumentException> {
            BaseCalendarTimeline(
                events = { emptyList() },
                timeLabelContent = {},
                config = defaultBaseTimelineConfig().copy(
                    startHour = 9,
                    endHour = 10,
                ),
                timeScrollState = ScrollState(0),
                initialScrollTime = LocalTime(9, 0),
                timeSelection = BaseTimeSelectionState(snapMinutes = 120),
                selectionColor = Color.Transparent,
            )
        }
    }

    @Test
    fun selectionSpanKeepsSnapLengthAtWindowEnd() {
        assertEquals(
            expected = MinuteSpan(start = 570, end = 660),
            actual = resolveTimelineSelectionSpan(
                anchorMinute = 600,
                minute = 600,
                snapMinutes = 90,
                startMinute = 540,
                endMinute = 660,
            ),
        )
        assertEquals(
            expected = MinuteSpan(start = 570, end = 660),
            actual = resolveTimelineSelectionSpan(
                anchorMinute = 660,
                minute = 660,
                snapMinutes = 90,
                startMinute = 540,
                endMinute = 660,
            ),
        )
        assertEquals(
            expected = MinuteSpan(start = 540, end = 630),
            actual = resolveTimelineSelectionSpan(
                anchorMinute = 540,
                minute = 600,
                snapMinutes = 90,
                startMinute = 540,
                endMinute = 660,
            ),
        )
    }

    @Test
    fun selectionSpanFitsWindowWithEqualSnapAndWindow() {
        assertEquals(
            expected = MinuteSpan(start = 540, end = 600),
            actual = resolveTimelineSelectionSpan(
                anchorMinute = 600,
                minute = 600,
                snapMinutes = 60,
                startMinute = 540,
                endMinute = 600,
            ),
        )
    }
}
