package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class TimeSelectionStateTest {

    @Test
    fun selectionCanBeSetAndCleared() {
        val state = TimeSelectionState(
            initialSelection = null,
            snapMinutes = 15,
        )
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
            TimeSelection(
                start = LocalDateTime(LocalDate(2026, 12, 22), LocalTime(9, 0)),
                endExclusive = LocalDateTime(LocalDate(2026, 12, 22), LocalTime(9, 0)),
            )
        }
    }

    @Test
    fun snapMinutesMustBePositive() {
        assertFailsWith<IllegalArgumentException> {
            TimeSelectionState(
                initialSelection = null,
                snapMinutes = 0,
            )
        }
    }

    @Test
    fun timelineRejectsSnapLargerThanVisibleWindow() {
        assertFailsWith<IllegalArgumentException> {
            CalendarTimeline(
                events = { emptyList() },
                timeLabelContent = {},
                config = testTimelineConfig().copy(
                    startHour = 9,
                    endHour = 10,
                ),
                timeSelection = TimeSelectionState(
                    initialSelection = null,
                    snapMinutes = 120,
                ),
                selectionContent = null,
            )
        }
    }

    @Test
    fun selectionSpanKeepsSnapLengthAtWindowEnd() {
        assertEquals(
            expected = TimeSelectionSpan(startMinute = 570, endMinute = 660),
            actual = resolveTimeSelectionSpan(
                anchorMinute = 600,
                minute = 600,
                snapMinutes = 90,
                startMinute = 540,
                endMinute = 660,
            ),
        )
        assertEquals(
            expected = TimeSelectionSpan(startMinute = 570, endMinute = 660),
            actual = resolveTimeSelectionSpan(
                anchorMinute = 660,
                minute = 660,
                snapMinutes = 90,
                startMinute = 540,
                endMinute = 660,
            ),
        )
        assertEquals(
            expected = TimeSelectionSpan(startMinute = 540, endMinute = 630),
            actual = resolveTimeSelectionSpan(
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
            expected = TimeSelectionSpan(startMinute = 540, endMinute = 600),
            actual = resolveTimeSelectionSpan(
                anchorMinute = 600,
                minute = 600,
                snapMinutes = 60,
                startMinute = 540,
                endMinute = 600,
            ),
        )
    }

    @Test
    fun stateRestoresSelectionAndSnapMinutes() {
        val start = LocalDateTime(LocalDate(2026, 7, 21), LocalTime(9, 0))
        val end = LocalDateTime(LocalDate(2026, 7, 21), LocalTime(10, 30))
        val selected = TimeSelectionState(
            initialSelection = null,
            snapMinutes = 30,
        ).apply {
            setSelection(start = start, endExclusive = end)
        }
        val empty = TimeSelectionState(
            initialSelection = null,
            snapMinutes = 30,
        )

        val selectedRestored = TimeSelectionStateSaver.saveAndRestore(selected)
        val emptyRestored = TimeSelectionStateSaver.saveAndRestore(empty)

        assertEquals(expected = 30, actual = selectedRestored.snapMinutes)
        assertEquals(
            expected = TimeSelection(start = start, endExclusive = end),
            actual = selectedRestored.selection,
        )
        assertEquals(expected = 30, actual = emptyRestored.snapMinutes)
        assertNull(emptyRestored.selection)
    }

    @Test
    fun stateRestoreRejectsMalformedSnapMinutes() {
        assertNull(
            TimeSelectionStateSaver.restore(
                listOf("not-a-number", "not-a-date", "also-not-a-date"),
            ),
        )
    }
}

private fun <T, S : Any> Saver<T, S>.saveAndRestore(value: T): T {
    val scope = object : SaverScope {
        override fun canBeSaved(value: Any): Boolean = true
    }
    val saved = with(this@saveAndRestore) {
        scope.save(value)
    }
    requireNotNull(saved) { "State was not saved" }

    return requireNotNull(this.restore(saved)) { "State was not restored" }
}

private fun testTimelineConfig(): TimelineConfig = TimelineConfig(
    hourHeight = 64.dp,
    timeAxisWidth = 52.dp,
    eventGap = 2.dp,
    eventShape = RoundedCornerShape(8.dp),
    startHour = 0,
    endHour = 24,
)
