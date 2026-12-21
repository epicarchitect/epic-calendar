package epicarchitect.calendar.base

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minusMonth
import kotlinx.datetime.onDay
import kotlinx.datetime.plusMonth

data class EpicCalendarGridInfo(
    val dateMatrix: List<List<LocalDate>>,
    val currentMonth: YearMonth,
    val previousMonth: YearMonth,
    val nextMonth: YearMonth,
)

fun calculateEpicCalendarGridInfo(
    currentMonth: YearMonth,
    fixedSixWeekGrid: Boolean,
    daysOfWeek: List<DayOfWeek>,
): EpicCalendarGridInfo {
    require(daysOfWeek.size == EpicCalendarConstants.DayOfWeekAmount) {
        "daysOfWeek must contain all ${EpicCalendarConstants.DayOfWeekAmount} days of week"
    }

    val firstDayOfWeek = daysOfWeek.first()
    val previousMonth = currentMonth.minusMonth()
    val nextMonth = currentMonth.plusMonth()

    val lastDaysAmountInPreviousMonth = currentMonth.firstDay.dayOfWeek.index(firstDayOfWeek)
    val daysAmountInCurrentMonth = currentMonth.numberOfDays

    val firstDaysAmountInNextMonth = if (fixedSixWeekGrid) {
        EpicCalendarConstants.GridCellAmount - lastDaysAmountInPreviousMonth - daysAmountInCurrentMonth
    } else {
        (
            EpicCalendarConstants.DayOfWeekAmount -
                (lastDaysAmountInPreviousMonth + daysAmountInCurrentMonth) %
                EpicCalendarConstants.DayOfWeekAmount
            ) %
            EpicCalendarConstants.DayOfWeekAmount
    }

    val dates = ArrayList<LocalDate>(
        lastDaysAmountInPreviousMonth + daysAmountInCurrentMonth + firstDaysAmountInNextMonth,
    )

    repeat(lastDaysAmountInPreviousMonth) {
        dates.add(
            previousMonth.onDay(
                previousMonth.numberOfDays + it + 1 - lastDaysAmountInPreviousMonth,
            ),
        )
    }

    repeat(daysAmountInCurrentMonth) {
        dates.add(
            currentMonth.onDay(it + 1),
        )
    }

    repeat(firstDaysAmountInNextMonth) {
        dates.add(
            nextMonth.onDay(it + 1),
        )
    }

    return EpicCalendarGridInfo(
        dateMatrix = dates.chunked(EpicCalendarConstants.DayOfWeekAmount),
        currentMonth = currentMonth,
        previousMonth = previousMonth,
        nextMonth = nextMonth,
    )
}
