package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearMonth

fun calculateEpicRangeInfo(
    displayDaysOfAdjacentMonths: Boolean,
    gridInfo: EpicCalendarGridInfo,
    startDate: LocalDate,
    endDate: LocalDate,
    firstDayOfWeek: DayOfWeek
): EpicRangeInfo? {
    val startDateOfGrid = if (displayDaysOfAdjacentMonths) gridInfo.dateMatrix.first().first()
    else gridInfo.currentMonth.firstDay

    val endDateOfGrid = if (displayDaysOfAdjacentMonths) gridInfo.dateMatrix.last().last()
    else gridInfo.currentMonth.lastDay

    if (startDate > endDateOfGrid || endDate < startDateOfGrid) return null

    val startGridOffset = if (displayDaysOfAdjacentMonths) 0
    else startDateOfGrid.dayOfWeek.index(firstDayOfWeek)

    val isStartInGrid = startDate >= startDateOfGrid
    val isEndInGrid = endDate <= endDateOfGrid

    val startGridItemOffset = if (isStartInGrid) {
        if (displayDaysOfAdjacentMonths) {
            when (startDate.yearMonth) {
                gridInfo.currentMonth -> {
                    gridInfo.currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek) + startDate.day - 1
                }

                gridInfo.previousMonth -> {
                    startDate.dayOfWeek.index(firstDayOfWeek)
                }

                gridInfo.nextMonth -> {
                    gridInfo.currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek) +
                            gridInfo.currentMonth.numberOfDays +
                            startDate.day - 1
                }

                else -> {
                    0
                }
            }
        } else {
            startGridOffset + startDate.day - 1
        }
    } else {
        startGridOffset
    }

    val endGridItemOffset = if (isEndInGrid) {
        if (displayDaysOfAdjacentMonths) {
            when (endDate.yearMonth) {
                gridInfo.currentMonth -> {
                    gridInfo.currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek) + endDate.day - 1
                }

                gridInfo.previousMonth -> {
                    endDate.dayOfWeek.index(firstDayOfWeek)
                }

                gridInfo.nextMonth -> {
                    gridInfo.currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek) +
                            gridInfo.currentMonth.numberOfDays +
                            endDate.day - 1
                }

                else -> {
                    EpicCalendarConstants.GridCellAmount - 1
                }
            }
        } else {
            startGridOffset + endDate.day - 1
        }
    } else {
        if (displayDaysOfAdjacentMonths) EpicCalendarConstants.GridCellAmount - 1
        else startGridOffset + gridInfo.currentMonth.numberOfDays - 1
    }

    val startCoordinates = EpicGridCoordinates(
        x = startGridItemOffset % EpicCalendarConstants.DayOfWeekAmount,
        y = startGridItemOffset / EpicCalendarConstants.DayOfWeekAmount
    )

    val endCoordinates = EpicGridCoordinates(
        x = endGridItemOffset % EpicCalendarConstants.DayOfWeekAmount,
        y = endGridItemOffset / EpicCalendarConstants.DayOfWeekAmount
    )

    return EpicRangeInfo(
        startCoordinates = startCoordinates,
        endCoordinates = endCoordinates,
        isStartInGrid = isStartInGrid,
        isEndInGrid = isEndInGrid
    )
}
