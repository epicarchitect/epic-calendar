package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EpicRangeInfoTest {

    private val februaryPage = calculateEpicCalendarPage(
        pageDate = LocalDate(2024, 2, 15),
        mode = EpicCalendarMode.Month,
        firstDayOfWeek = DayOfWeek.MONDAY,
        fixedSixWeekGrid = true,
    )

    @Test
    fun displayedOutsideDaysUseLayoutCoordinates() {
        val info = calculateEpicRangeInfo(
            displayOutsideDays = true,
            page = februaryPage,
            startDate = LocalDate(2024, 2, 5),
            endDate = LocalDate(2024, 2, 10),
        )!!

        assertEquals(LocalDate(2024, 1, 29), februaryPage.firstDate)
        assertEquals(EpicGridCoordinates(0, 1), info.startCoordinates)
        assertEquals(EpicGridCoordinates(5, 1), info.endCoordinates)
        assertTrue(info.isStartInGrid)
        assertTrue(info.isEndInGrid)
    }

    @Test
    fun displayedOutsideDaysClipRangeAndSetFlags() {
        val clippedAtStart = calculateEpicRangeInfo(
            displayOutsideDays = true,
            page = februaryPage,
            startDate = LocalDate(2024, 1, 20),
            endDate = LocalDate(2024, 2, 10),
        )!!

        assertEquals(EpicGridCoordinates(0, 0), clippedAtStart.startCoordinates)
        assertEquals(EpicGridCoordinates(5, 1), clippedAtStart.endCoordinates)
        assertFalse(clippedAtStart.isStartInGrid)
        assertTrue(clippedAtStart.isEndInGrid)

        val clippedAtEnd = calculateEpicRangeInfo(
            displayOutsideDays = true,
            page = februaryPage,
            startDate = LocalDate(2024, 2, 20),
            endDate = LocalDate(2024, 3, 20),
        )!!

        assertEquals(EpicGridCoordinates(1, 3), clippedAtEnd.startCoordinates)
        assertEquals(EpicGridCoordinates(6, 5), clippedAtEnd.endCoordinates)
        assertTrue(clippedAtEnd.isStartInGrid)
        assertFalse(clippedAtEnd.isEndInGrid)
    }

    @Test
    fun hiddenOutsideDaysClipToCurrentRangeAndKeepLayoutCoordinates() {
        val insideRange = calculateEpicRangeInfo(
            displayOutsideDays = false,
            page = februaryPage,
            startDate = LocalDate(2024, 2, 5),
            endDate = LocalDate(2024, 2, 10),
        )!!

        assertEquals(EpicGridCoordinates(0, 1), insideRange.startCoordinates)
        assertEquals(EpicGridCoordinates(5, 1), insideRange.endCoordinates)
        assertTrue(insideRange.isStartInGrid)
        assertTrue(insideRange.isEndInGrid)

        val clippedAtStart = calculateEpicRangeInfo(
            displayOutsideDays = false,
            page = februaryPage,
            startDate = LocalDate(2024, 1, 30),
            endDate = LocalDate(2024, 2, 2),
        )!!

        assertEquals(EpicGridCoordinates(3, 0), clippedAtStart.startCoordinates)
        assertEquals(EpicGridCoordinates(4, 0), clippedAtStart.endCoordinates)
        assertFalse(clippedAtStart.isStartInGrid)
        assertTrue(clippedAtStart.isEndInGrid)

        val clippedAtEnd = calculateEpicRangeInfo(
            displayOutsideDays = false,
            page = februaryPage,
            startDate = LocalDate(2024, 2, 28),
            endDate = LocalDate(2024, 3, 2),
        )!!

        assertEquals(EpicGridCoordinates(2, 4), clippedAtEnd.startCoordinates)
        assertEquals(EpicGridCoordinates(3, 4), clippedAtEnd.endCoordinates)
        assertTrue(clippedAtEnd.isStartInGrid)
        assertFalse(clippedAtEnd.isEndInGrid)
    }

    @Test
    fun rangeOutsideVisibleAreaIsNull() {
        assertNull(
            calculateEpicRangeInfo(
                displayOutsideDays = true,
                page = februaryPage,
                startDate = LocalDate(2024, 1, 1),
                endDate = LocalDate(2024, 1, 28),
            ),
        )
        assertNull(
            calculateEpicRangeInfo(
                displayOutsideDays = true,
                page = februaryPage,
                startDate = LocalDate(2024, 3, 11),
                endDate = LocalDate(2024, 3, 20),
            ),
        )
        assertNull(
            calculateEpicRangeInfo(
                displayOutsideDays = false,
                page = februaryPage,
                startDate = LocalDate(2024, 1, 29),
                endDate = LocalDate(2024, 1, 31),
            ),
        )
        assertNull(
            calculateEpicRangeInfo(
                displayOutsideDays = false,
                page = februaryPage,
                startDate = LocalDate(2024, 3, 1),
                endDate = LocalDate(2024, 3, 10),
            ),
        )
    }

    @Test
    fun invertedRangeThrows() {
        assertFailsWith<IllegalArgumentException> {
            calculateEpicRangeInfo(
                displayOutsideDays = true,
                page = februaryPage,
                startDate = LocalDate(2024, 2, 10),
                endDate = LocalDate(2024, 2, 5),
            )
        }
    }

    @Test
    fun threeColumnPageUsesColumnCountForCoordinatesAndClipping() {
        val page = calculateEpicCalendarPage(
            pageDate = LocalDate(2024, 2, 7),
            mode = EpicCalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
            fixedSixWeekGrid = false,
        )

        val inside = calculateEpicRangeInfo(
            displayOutsideDays = true,
            page = page,
            startDate = LocalDate(2024, 2, 7),
            endDate = LocalDate(2024, 2, 9),
        )!!

        assertEquals(EpicGridCoordinates(0, 0), inside.startCoordinates)
        assertEquals(EpicGridCoordinates(2, 0), inside.endCoordinates)
        assertTrue(inside.isStartInGrid)
        assertTrue(inside.isEndInGrid)

        val clippedBothSides = calculateEpicRangeInfo(
            displayOutsideDays = true,
            page = page,
            startDate = LocalDate(2024, 2, 6),
            endDate = LocalDate(2024, 2, 10),
        )!!

        assertEquals(EpicGridCoordinates(0, 0), clippedBothSides.startCoordinates)
        assertEquals(EpicGridCoordinates(2, 0), clippedBothSides.endCoordinates)
        assertFalse(clippedBothSides.isStartInGrid)
        assertFalse(clippedBothSides.isEndInGrid)

        val clippedAtEnd = calculateEpicRangeInfo(
            displayOutsideDays = true,
            page = page,
            startDate = LocalDate(2024, 2, 8),
            endDate = LocalDate(2024, 2, 10),
        )!!

        assertEquals(EpicGridCoordinates(1, 0), clippedAtEnd.startCoordinates)
        assertEquals(EpicGridCoordinates(2, 0), clippedAtEnd.endCoordinates)
        assertTrue(clippedAtEnd.isStartInGrid)
        assertFalse(clippedAtEnd.isEndInGrid)
    }
}
