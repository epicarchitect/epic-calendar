package epicarchitect.calendar.base

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.monthsUntil
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

internal class EpicCalendarPageMapping(
    val dateRange: ClosedRange<LocalDate>,
    val mode: EpicCalendarMode,
    val firstDayOfWeek: DayOfWeek,
) {
    val pageCount: Int

    init {
        require(dateRange.start <= dateRange.endInclusive) {
            "dateRange start must be <= endInclusive"
        }

        pageCount = when (mode) {
            EpicCalendarMode.Month -> {
                dateRange.start.yearMonth.monthsUntil(dateRange.endInclusive.yearMonth) + 1
            }

            is EpicCalendarMode.Weeks -> {
                val start = weekStart(dateRange.start)
                val end = weekStart(dateRange.endInclusive)
                val weeks = start.daysUntil(end) / EpicCalendarConstants.DayOfWeekAmount + 1
                (weeks + mode.count - 1) / mode.count
            }

            is EpicCalendarMode.Days -> {
                val days = dateRange.start.daysUntil(dateRange.endInclusive) + 1
                (days - 1) / mode.count + 1
            }
        }
    }

    fun pageAt(
        index: Int,
        fixedSixWeekGrid: Boolean,
    ): EpicCalendarPage {
        val page = calculateEpicCalendarPage(
            pageDate = pageDateAt(index),
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
            fixedSixWeekGrid = fixedSixWeekGrid,
        )
        return EpicCalendarPage(
            currentRange = clipToDateRange(page.currentRange),
            rows = page.rows,
        )
    }

    fun currentRangeAt(index: Int): ClosedRange<LocalDate> = clipToDateRange(
        calculateEpicCalendarPageRange(
            pageDate = pageDateAt(index),
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
        ),
    )

    private fun clipToDateRange(range: ClosedRange<LocalDate>): ClosedRange<LocalDate> {
        val clippedStart = maxOf(
            a = range.start,
            b = dateRange.start,
        )
        val clippedEnd = minOf(
            a = range.endInclusive,
            b = dateRange.endInclusive,
        )
        return clippedStart..clippedEnd
    }

    fun pageKey(index: Int): Long = if (index in 0 until pageCount) {
        pageDateAt(index).toEpochDays()
    } else {
        InvalidPageKeyBase + index
    }

    fun indexOf(date: LocalDate): Int? {
        if (date < dateRange.start || date > dateRange.endInclusive) return null

        return when (mode) {
            EpicCalendarMode.Month -> dateRange.start.yearMonth.monthsUntil(date.yearMonth)

            is EpicCalendarMode.Weeks -> {
                val start = weekStart(dateRange.start)
                val weeks = start.daysUntil(weekStart(date)) / EpicCalendarConstants.DayOfWeekAmount
                weeks / mode.count
            }

            is EpicCalendarMode.Days -> dateRange.start.daysUntil(date) / mode.count
        }
    }

    fun focusedDateForPageMove(
        focusedDate: LocalDate,
        fromPageIndex: Int,
        toPageIndex: Int,
    ): LocalDate {
        val fromPage = calculateEpicCalendarPage(
            pageDate = pageDateAt(fromPageIndex),
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
            fixedSixWeekGrid = false,
        )
        val toPage = calculateEpicCalendarPage(
            pageDate = pageDateAt(toPageIndex),
            mode = mode,
            firstDayOfWeek = firstDayOfWeek,
            fixedSixWeekGrid = false,
        )
        val offset = fromPage.currentRange.start.daysUntil(focusedDate).coerceAtLeast(0)
        val targetDate = toPage.currentRange.start.plus(
            value = offset,
            unit = DateTimeUnit.DAY,
        )
        val targetRangeStart = if (toPage.currentRange.start > dateRange.start) {
            toPage.currentRange.start
        } else {
            dateRange.start
        }
        val targetRangeEnd = if (toPage.currentRange.endInclusive < dateRange.endInclusive) {
            toPage.currentRange.endInclusive
        } else {
            dateRange.endInclusive
        }

        return targetDate.coerceIn(targetRangeStart..targetRangeEnd)
    }

    internal fun pageDateAt(index: Int): LocalDate {
        require(index in 0 until pageCount) {
            "page index $index is outside 0 until $pageCount"
        }

        return when (mode) {
            EpicCalendarMode.Month -> {
                dateRange.start.yearMonth.plus(
                    value = index,
                    unit = DateTimeUnit.MONTH,
                ).onDay(1)
            }

            is EpicCalendarMode.Weeks -> dateRange.start.plus(
                value = index * mode.count * EpicCalendarConstants.DayOfWeekAmount,
                unit = DateTimeUnit.DAY,
            )

            is EpicCalendarMode.Days -> dateRange.start.plus(
                value = index * mode.count,
                unit = DateTimeUnit.DAY,
            )
        }
    }

    private fun weekStart(date: LocalDate): LocalDate = date.minus(
        value = date.dayOfWeek.index(firstDayOfWeek),
        unit = DateTimeUnit.DAY,
    )
}

private const val InvalidPageKeyBase = Long.MIN_VALUE
