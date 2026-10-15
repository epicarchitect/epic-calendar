package epicarchitect.calendar

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

data class EpicCalendarGridInfo(
    val dateMatrix: List<List<LocalDate>>,
    val currentMonth: EpicMonth,
    val previousMonth: EpicMonth,
    val nextMonth: EpicMonth
)

fun calculateEpicCalendarGridInfo(
    currentMonth: EpicMonth,
    displayDaysOfAdjacentMonths: Boolean,
    daysOfWeek: List<DayOfWeek>,
): EpicCalendarGridInfo {
    require(daysOfWeek.size == EpicCalendarConstants.DayOfWeekAmount) {
        "daysOfWeek must contain all ${EpicCalendarConstants.DayOfWeekAmount} days of week"
    }

    val firstDayOfWeek = daysOfWeek.first()
    val previousMonth = currentMonth.previous()
    val nextMonth = currentMonth.next()

    val lastDaysAmountInPreviousMonth = currentMonth.atStartDay().dayOfWeek.index(firstDayOfWeek)
    val daysAmountInCurrentMonth = currentMonth.numberOfDays

    val firstDaysAmountInNextMonth = if (displayDaysOfAdjacentMonths) {
        EpicCalendarConstants.GridCellAmount - lastDaysAmountInPreviousMonth - daysAmountInCurrentMonth
    } else {
        (EpicCalendarConstants.DayOfWeekAmount -
                (lastDaysAmountInPreviousMonth + daysAmountInCurrentMonth) %
                EpicCalendarConstants.DayOfWeekAmount) %
                EpicCalendarConstants.DayOfWeekAmount
    }

    val dates = ArrayList<LocalDate>(
        lastDaysAmountInPreviousMonth + daysAmountInCurrentMonth + firstDaysAmountInNextMonth
    )

    repeat(lastDaysAmountInPreviousMonth) {
        dates.add(
            previousMonth.atDay(
                previousMonth.numberOfDays + it + 1 - lastDaysAmountInPreviousMonth
            )
        )
    }

    repeat(daysAmountInCurrentMonth) {
        dates.add(
            currentMonth.atDay(it + 1)
        )
    }

    repeat(firstDaysAmountInNextMonth) {
        dates.add(
            nextMonth.atDay(it + 1)
        )
    }

    return EpicCalendarGridInfo(
        dateMatrix = dates.chunked(EpicCalendarConstants.DayOfWeekAmount),
        currentMonth = currentMonth,
        previousMonth = previousMonth,
        nextMonth = nextMonth
    )
}
