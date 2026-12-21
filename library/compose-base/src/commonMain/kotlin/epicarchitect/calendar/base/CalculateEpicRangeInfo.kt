package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearMonth

fun calculateEpicRangeInfo(
    displayDaysOfAdjacentMonths: Boolean,
    gridInfo: EpicCalendarGridInfo,
    startDate: LocalDate,
    endDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
): EpicRangeInfo? {
    val startDateOfGrid = gridInfo.startDateOfGrid(displayDaysOfAdjacentMonths)
    val endDateOfGrid = gridInfo.endDateOfGrid(displayDaysOfAdjacentMonths)

    if (startDate > endDateOfGrid || endDate < startDateOfGrid) return null

    val startGridOffset = if (displayDaysOfAdjacentMonths) {
        0
    } else {
        startDateOfGrid.dayOfWeek.index(firstDayOfWeek)
    }

    val isStartInGrid = startDate >= startDateOfGrid
    val isEndInGrid = endDate <= endDateOfGrid

    val startGridItemOffset = startGridItemOffset(
        displayDaysOfAdjacentMonths = displayDaysOfAdjacentMonths,
        gridInfo = gridInfo,
        startDate = startDate,
        firstDayOfWeek = firstDayOfWeek,
        startGridOffset = startGridOffset,
        isStartInGrid = isStartInGrid,
    )

    val endGridItemOffset = endGridItemOffset(
        displayDaysOfAdjacentMonths = displayDaysOfAdjacentMonths,
        gridInfo = gridInfo,
        endDate = endDate,
        firstDayOfWeek = firstDayOfWeek,
        startGridOffset = startGridOffset,
        isEndInGrid = isEndInGrid,
    )

    return EpicRangeInfo(
        startCoordinates = gridCoordinatesAt(startGridItemOffset),
        endCoordinates = gridCoordinatesAt(endGridItemOffset),
        isStartInGrid = isStartInGrid,
        isEndInGrid = isEndInGrid,
    )
}

private fun EpicCalendarGridInfo.startDateOfGrid(displayDaysOfAdjacentMonths: Boolean): LocalDate =
    if (displayDaysOfAdjacentMonths) {
        dateMatrix.first().first()
    } else {
        currentMonth.firstDay
    }

private fun EpicCalendarGridInfo.endDateOfGrid(displayDaysOfAdjacentMonths: Boolean): LocalDate =
    if (displayDaysOfAdjacentMonths) {
        dateMatrix.last().last()
    } else {
        currentMonth.lastDay
    }

private fun startGridItemOffset(
    displayDaysOfAdjacentMonths: Boolean,
    gridInfo: EpicCalendarGridInfo,
    startDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    startGridOffset: Int,
    isStartInGrid: Boolean,
): Int = when {
    !isStartInGrid -> startGridOffset

    displayDaysOfAdjacentMonths -> gridInfo.dateGridOffset(
        date = startDate,
        firstDayOfWeek = firstDayOfWeek,
        fallback = 0,
    )

    else -> startGridOffset + startDate.day - 1
}

private fun endGridItemOffset(
    displayDaysOfAdjacentMonths: Boolean,
    gridInfo: EpicCalendarGridInfo,
    endDate: LocalDate,
    firstDayOfWeek: DayOfWeek,
    startGridOffset: Int,
    isEndInGrid: Boolean,
): Int = when {
    !isEndInGrid && displayDaysOfAdjacentMonths -> EpicCalendarConstants.GridCellAmount - 1

    !isEndInGrid -> startGridOffset + gridInfo.currentMonth.numberOfDays - 1

    displayDaysOfAdjacentMonths -> gridInfo.dateGridOffset(
        date = endDate,
        firstDayOfWeek = firstDayOfWeek,
        fallback = EpicCalendarConstants.GridCellAmount - 1,
    )

    else -> startGridOffset + endDate.day - 1
}

private fun EpicCalendarGridInfo.dateGridOffset(
    date: LocalDate,
    firstDayOfWeek: DayOfWeek,
    fallback: Int,
): Int = when (date.yearMonth) {
    currentMonth -> {
        currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek) + date.day - 1
    }

    previousMonth -> {
        date.dayOfWeek.index(firstDayOfWeek)
    }

    nextMonth -> {
        currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek) +
            currentMonth.numberOfDays +
            date.day - 1
    }

    else -> {
        fallback
    }
}

private fun gridCoordinatesAt(offset: Int): EpicGridCoordinates = EpicGridCoordinates(
    x = offset % EpicCalendarConstants.DayOfWeekAmount,
    y = offset / EpicCalendarConstants.DayOfWeekAmount,
)
