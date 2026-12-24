package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class EpicCalendarPageMappingTest {

    @Test
    fun monthMappingHasPageCountPageAtAndIndexOfInverse() {
        val dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31)
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(12, mapping.pageCount)
        (0 until mapping.pageCount).forEach { index ->
            val page = mapping.pageAt(
                index = index,
                fixedSixWeekGrid = true,
            )

            assertEquals(index, mapping.indexOf(page.currentRange.start))
            assertEquals(index, mapping.indexOf(page.currentRange.endInclusive))
        }
        assertEquals(
            LocalDate(2024, 4, 1),
            mapping.pageAt(
                index = 3,
                fixedSixWeekGrid = true,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 4, 30),
            mapping.pageAt(
                index = 3,
                fixedSixWeekGrid = true,
            ).currentRange.endInclusive,
        )
        assertNull(mapping.indexOf(LocalDate(2023, 12, 31)))
        assertNull(mapping.indexOf(LocalDate(2025, 1, 1)))
    }

    @Test
    fun monthMappingHandlesPartialDateRange() {
        val dateRange = LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10)
        val mapping = EpicCalendarPageMapping(
            dateRange = dateRange,
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(3, mapping.pageCount)
        assertEquals(
            LocalDate(2024, 2, 15),
            mapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 29),
            mapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 4, 1),
            mapping.pageAt(
                index = 2,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 4, 10),
            mapping.pageAt(
                index = 2,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(0, mapping.indexOf(LocalDate(2024, 2, 15)))
        assertEquals(1, mapping.indexOf(LocalDate(2024, 3, 15)))
        assertEquals(2, mapping.indexOf(LocalDate(2024, 4, 10)))
        assertNull(mapping.indexOf(LocalDate(2024, 2, 14)))
        assertNull(mapping.indexOf(LocalDate(2024, 4, 11)))
    }

    @Test
    fun weeksOneMappingHasInverseIndexForFullAndPartialRanges() {
        val fullDateRange = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 18)
        val fullMapping = EpicCalendarPageMapping(
            dateRange = fullDateRange,
            mode = EpicCalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(2, fullMapping.pageCount)
        (0 until fullMapping.pageCount).forEach { index ->
            val page = fullMapping.pageAt(
                index = index,
                fixedSixWeekGrid = false,
            )

            assertEquals(index, fullMapping.indexOf(page.currentRange.start))
            assertEquals(index, fullMapping.indexOf(page.currentRange.endInclusive))
        }
        assertEquals(
            LocalDate(2024, 2, 5),
            fullMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 11),
            fullMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 12),
            fullMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 18),
            fullMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )

        val partialDateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val partialMapping = EpicCalendarPageMapping(
            dateRange = partialDateRange,
            mode = EpicCalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(2, partialMapping.pageCount)
        assertEquals(
            LocalDate(2024, 2, 7),
            partialMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 11),
            partialMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 12),
            partialMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 13),
            partialMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(0, partialMapping.indexOf(LocalDate(2024, 2, 7)))
        assertEquals(0, partialMapping.indexOf(LocalDate(2024, 2, 11)))
        assertEquals(1, partialMapping.indexOf(LocalDate(2024, 2, 12)))
        assertEquals(1, partialMapping.indexOf(LocalDate(2024, 2, 13)))
        assertNull(partialMapping.indexOf(LocalDate(2024, 2, 5)))
        assertNull(partialMapping.indexOf(LocalDate(2024, 2, 18)))
    }

    @Test
    fun weeksTwoMappingHasInverseIndexForFullAndPartialRanges() {
        val fullDateRange = LocalDate(2024, 2, 5)..LocalDate(2024, 3, 3)
        val fullMapping = EpicCalendarPageMapping(
            dateRange = fullDateRange,
            mode = EpicCalendarMode.Weeks(2),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(2, fullMapping.pageCount)
        (0 until fullMapping.pageCount).forEach { index ->
            val page = fullMapping.pageAt(
                index = index,
                fixedSixWeekGrid = false,
            )

            assertEquals(index, fullMapping.indexOf(page.currentRange.start))
            assertEquals(index, fullMapping.indexOf(page.currentRange.endInclusive))
        }
        assertEquals(
            LocalDate(2024, 2, 5),
            fullMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 18),
            fullMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 19),
            fullMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 3, 3),
            fullMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )

        val partialDateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 3, 1)
        val partialMapping = EpicCalendarPageMapping(
            dateRange = partialDateRange,
            mode = EpicCalendarMode.Weeks(2),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(2, partialMapping.pageCount)
        assertEquals(
            LocalDate(2024, 2, 7),
            partialMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 18),
            partialMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 19),
            partialMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 3, 1),
            partialMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(0, partialMapping.indexOf(LocalDate(2024, 2, 7)))
        assertEquals(0, partialMapping.indexOf(LocalDate(2024, 2, 18)))
        assertEquals(1, partialMapping.indexOf(LocalDate(2024, 2, 19)))
        assertEquals(1, partialMapping.indexOf(LocalDate(2024, 3, 1)))
        assertNull(partialMapping.indexOf(LocalDate(2024, 2, 5)))
        assertNull(partialMapping.indexOf(LocalDate(2024, 3, 2)))
    }

    @Test
    fun daysThreeMappingHasInverseIndexForFullRange() {
        val fullDateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 15)
        val fullMapping = EpicCalendarPageMapping(
            dateRange = fullDateRange,
            mode = EpicCalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(3, fullMapping.pageCount)
        (0 until fullMapping.pageCount).forEach { index ->
            val page = fullMapping.pageAt(
                index = index,
                fixedSixWeekGrid = false,
            )

            assertEquals(index, fullMapping.indexOf(page.currentRange.start))
            assertEquals(index, fullMapping.indexOf(page.currentRange.endInclusive))
        }
        assertEquals(
            LocalDate(2024, 2, 7),
            fullMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 9),
            fullMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 10),
            fullMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 12),
            fullMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 13),
            fullMapping.pageAt(
                index = 2,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 15),
            fullMapping.pageAt(
                index = 2,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
    }

    @Test
    fun daysThreePartialMappingHasExplicitPagesAndIndex() {
        val partialDateRange = LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13)
        val partialMapping = EpicCalendarPageMapping(
            dateRange = partialDateRange,
            mode = EpicCalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(3, partialMapping.pageCount)
        assertEquals(
            LocalDate(2024, 2, 7),
            partialMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 9),
            partialMapping.pageAt(
                index = 0,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 10),
            partialMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 12),
            partialMapping.pageAt(
                index = 1,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(
            LocalDate(2024, 2, 13),
            partialMapping.pageAt(
                index = 2,
                fixedSixWeekGrid = false,
            ).currentRange.start,
        )
        assertEquals(
            LocalDate(2024, 2, 13),
            partialMapping.pageAt(
                index = 2,
                fixedSixWeekGrid = false,
            ).currentRange.endInclusive,
        )
        assertEquals(0, partialMapping.indexOf(LocalDate(2024, 2, 7)))
        assertEquals(0, partialMapping.indexOf(LocalDate(2024, 2, 9)))
        assertEquals(1, partialMapping.indexOf(LocalDate(2024, 2, 10)))
        assertEquals(1, partialMapping.indexOf(LocalDate(2024, 2, 12)))
        assertEquals(2, partialMapping.indexOf(LocalDate(2024, 2, 13)))
        assertNull(partialMapping.indexOf(LocalDate(2024, 2, 6)))
        assertNull(partialMapping.indexOf(LocalDate(2024, 2, 14)))
    }

    @Test
    fun currentRangeAtMatchesPageAtForAllModesAndPartialRanges() {
        val dateRanges = listOf(
            LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10),
            LocalDate(2024, 2, 7)..LocalDate(2024, 2, 13),
        )
        val modes = listOf(
            EpicCalendarMode.Month,
            EpicCalendarMode.Weeks(1),
            EpicCalendarMode.Weeks(2),
            EpicCalendarMode.Days(1),
            EpicCalendarMode.Days(3),
            EpicCalendarMode.Days(7),
        )
        val mappings = dateRanges.flatMap { dateRange ->
            modes.map { mode ->
                EpicCalendarPageMapping(
                    dateRange = dateRange,
                    mode = mode,
                    firstDayOfWeek = DayOfWeek.MONDAY,
                )
            }
        }

        mappings.forEach { mapping ->
            (0 until mapping.pageCount).forEach { index ->
                assertEquals(
                    expected = mapping.pageAt(
                        index = index,
                        fixedSixWeekGrid = false,
                    ).currentRange,
                    actual = mapping.currentRangeAt(index),
                    message = "dateRange=${mapping.dateRange} mode=${mapping.mode} index=$index",
                )
            }
        }
    }

    @Test
    fun reversedDateRangeIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            EpicCalendarPageMapping(
                dateRange = LocalDate(2024, 2, 10)..LocalDate(2024, 2, 1),
                mode = EpicCalendarMode.Month,
                firstDayOfWeek = DayOfWeek.MONDAY,
            )
        }
    }

    @Test
    fun focusedDateForPageMovePreservesDayOffset() {
        val monthMapping = EpicCalendarPageMapping(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(
            LocalDate(2024, 3, 10),
            monthMapping.focusedDateForPageMove(
                focusedDate = LocalDate(2024, 2, 10),
                fromPageIndex = 1,
                toPageIndex = 2,
            ),
        )

        val weeksMapping = EpicCalendarPageMapping(
            dateRange = LocalDate(2024, 2, 5)..LocalDate(2024, 2, 18),
            mode = EpicCalendarMode.Weeks(1),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(
            LocalDate(2024, 2, 15),
            weeksMapping.focusedDateForPageMove(
                focusedDate = LocalDate(2024, 2, 8),
                fromPageIndex = 0,
                toPageIndex = 1,
            ),
        )
    }

    @Test
    fun focusedDateForPageMovePreservesRawMonthOffsetForPartialDateRange() {
        val mapping = EpicCalendarPageMapping(
            dateRange = LocalDate(2024, 2, 15)..LocalDate(2024, 4, 10),
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(
            LocalDate(2024, 3, 20),
            mapping.focusedDateForPageMove(
                focusedDate = LocalDate(2024, 2, 20),
                fromPageIndex = 0,
                toPageIndex = 1,
            ),
        )
    }

    @Test
    fun focusedDateForPageMoveClampsToTargetCurrentRangeEnd() {
        val mapping = EpicCalendarPageMapping(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 12, 31),
            mode = EpicCalendarMode.Month,
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(
            LocalDate(2024, 2, 29),
            mapping.focusedDateForPageMove(
                focusedDate = LocalDate(2024, 1, 31),
                fromPageIndex = 0,
                toPageIndex = 1,
            ),
        )
    }

    @Test
    fun pageKeyIsSafeForTransientOutOfRangeIndexes() {
        val mapping = EpicCalendarPageMapping(
            dateRange = LocalDate(2024, 1, 1)..LocalDate(2024, 3, 31),
            mode = EpicCalendarMode.Days(3),
            firstDayOfWeek = DayOfWeek.MONDAY,
        )

        assertEquals(31, mapping.pageCount)
        val validKey = mapping.pageKey(index = 0)
        val beforeRangeKey = mapping.pageKey(index = -1)
        val afterRangeKey = mapping.pageKey(index = mapping.pageCount)

        assertNotEquals(validKey, beforeRangeKey)
        assertNotEquals(validKey, afterRangeKey)
        assertNotEquals(beforeRangeKey, afterRangeKey)
    }
}
