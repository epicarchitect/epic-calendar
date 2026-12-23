package epicarchitect.calendar.base

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

internal fun calculateEpicRangeInfo(
    displayOutsideDays: Boolean,
    page: EpicCalendarPage,
    startDate: LocalDate,
    endDate: LocalDate,
): EpicRangeInfo? {
    require(startDate <= endDate) {
        "range startDate must be <= endDate"
    }

    val visibleStartDate = if (displayOutsideDays) page.firstDate else page.currentRange.start
    val visibleEndDate = if (displayOutsideDays) page.lastDate else page.currentRange.endInclusive

    if (startDate > visibleEndDate || endDate < visibleStartDate) return null

    val isStartInGrid = startDate >= visibleStartDate
    val isEndInGrid = endDate <= visibleEndDate
    val clippedStartDate = if (startDate > visibleStartDate) startDate else visibleStartDate
    val clippedEndDate = if (endDate < visibleEndDate) endDate else visibleEndDate
    val startOffset = page.firstDate.daysUntil(clippedStartDate)
    val endOffset = page.firstDate.daysUntil(clippedEndDate)

    return EpicRangeInfo(
        startCoordinates = gridCoordinatesAt(
            offset = startOffset,
            columnCount = page.columnCount,
        ),
        endCoordinates = gridCoordinatesAt(
            offset = endOffset,
            columnCount = page.columnCount,
        ),
        isStartInGrid = isStartInGrid,
        isEndInGrid = isEndInGrid,
    )
}

private fun gridCoordinatesAt(
    offset: Int,
    columnCount: Int,
): EpicGridCoordinates = EpicGridCoordinates(
    x = offset % columnCount,
    y = offset / columnCount,
)
