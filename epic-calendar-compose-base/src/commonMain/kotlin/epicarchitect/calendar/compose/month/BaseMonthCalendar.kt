package epicarchitect.calendar.compose.month

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.calculateEpicRangeInfo
import epicarchitect.calendar.compose.month.state.BaseMonthCalendarState
import epicarchitect.calendar.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.compose.ranges.drawBaseRanges
import epicarchitect.calendar.epicMonth
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

@Immutable
data class BaseDayCell(
    val date: LocalDate,
    val isInCurrentMonth: Boolean,
    val isToday: Boolean
)

typealias BaseDayContent = @Composable BoxScope.(BaseDayCell) -> Unit
typealias BaseDayOfWeekContent = @Composable BoxScope.(DayOfWeek) -> Unit

@Composable
fun BaseMonthCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    state: BaseMonthCalendarState = rememberBaseMonthCalendarState(),
    ranges: List<ClosedRange<LocalDate>> = emptyList(),
    rangeColor: Color = Color.Unspecified,
    onDayClick: ((LocalDate) -> Unit)? = null,
    onDayOfWeekClick: ((DayOfWeek) -> Unit)? = null
) {
    val config = state.config
    val gridInfo = state.dateGridInfo
    val firstDayOfWeek = config.daysOfWeek.first()

    val rangeInfoList = remember(
        ranges,
        gridInfo,
        config.displayDaysOfAdjacentMonths,
        firstDayOfWeek
    ) {
        ranges.mapNotNull {
            calculateEpicRangeInfo(
                displayDaysOfAdjacentMonths = config.displayDaysOfAdjacentMonths,
                gridInfo = gridInfo,
                startDate = it.start,
                endDate = it.endInclusive,
                firstDayOfWeek = firstDayOfWeek
            )
        }
    }

    Column(
        modifier = modifier
            .then(Modifier.padding(config.contentPadding))
            .drawBaseRanges(
                config = config,
                rangeInfoList = rangeInfoList,
                color = rangeColor
            ),
        verticalArrangement = Arrangement.spacedBy(config.rowsSpacerHeight),
    ) {
        if (config.displayDaysOfWeek) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                config.daysOfWeek.forEach { dayOfWeek ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(config.dayOfWeekShape)
                                .height(config.dayOfWeekViewHeight)
                                .width(config.columnWidth)
                                .let {
                                    if (onDayOfWeekClick == null) it
                                    else it.clickable {
                                        onDayOfWeekClick(dayOfWeek)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            dayOfWeekContent(dayOfWeek)
                        }
                    }
                }
            }
        }

        gridInfo.dateMatrix.forEach { rowDates ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowDates.forEach { date ->
                    val isInCurrentMonth = remember(date, state.currentMonth) {
                        date.epicMonth == state.currentMonth
                    }
                    val isToday = date == state.today

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (config.displayDaysOfAdjacentMonths || isInCurrentMonth) {
                            Box(
                                modifier = Modifier
                                    .clip(config.dayOfMonthShape)
                                    .height(config.dayOfMonthViewHeight)
                                    .width(config.columnWidth)
                                    .let {
                                        if (onDayClick == null) it
                                        else it.clickable {
                                            onDayClick(date)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                val cell = remember(date, isInCurrentMonth, isToday) {
                                    BaseDayCell(
                                        date = date,
                                        isInCurrentMonth = isInCurrentMonth,
                                        isToday = isToday
                                    )
                                }
                                dayContent(cell)
                            }
                        }
                    }
                }
            }
        }
    }
}
