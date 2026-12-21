package epicarchitect.calendar.base.compose.month

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import epicarchitect.calendar.base.EpicCalendarGridInfo
import epicarchitect.calendar.base.EpicRangeInfo
import epicarchitect.calendar.base.calculateEpicRangeInfo
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.state.BaseMonthCalendarState
import epicarchitect.calendar.base.compose.month.state.rememberBaseMonthCalendarState
import epicarchitect.calendar.base.compose.ranges.drawBaseRanges
import epicarchitect.calendar.base.contains
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

@Composable
fun BaseMonthCalendar(
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    state: BaseMonthCalendarState = rememberBaseMonthCalendarState(),
    ranges: List<ClosedRange<LocalDate>> = emptyList(),
    rangeColor: Color? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
    onDayOfWeekClick: ((DayOfWeek) -> Unit)? = null,
) {
    val config = state.config
    val gridInfo = state.dateGridInfo
    val rangeInfoList = remember(
        ranges,
        gridInfo,
        config.displayDaysOfAdjacentMonths,
        config.daysOfWeek,
    ) {
        calculateRangeInfoList(
            ranges = ranges,
            config = config,
            gridInfo = gridInfo,
        )
    }

    Column(
        modifier = modifier
            .drawBaseRanges(
                config = config,
                rangeInfoList = rangeInfoList,
                color = rangeColor,
            )
            .then(Modifier.padding(config.contentPadding)),
        verticalArrangement = Arrangement.spacedBy(config.rowsSpacerHeight),
    ) {
        if (config.displayDaysOfWeek) {
            BaseMonthCalendarDaysOfWeek(
                config = config,
                onDayOfWeekClick = onDayOfWeekClick,
                dayOfWeekContent = dayOfWeekContent,
            )
        }

        gridInfo.dateMatrix.forEach { rowDates ->
            BaseMonthCalendarWeekRow(
                rowDates = rowDates,
                currentMonth = state.currentMonth,
                today = state.today,
                config = config,
                onDayClick = onDayClick,
                dayContent = dayContent,
            )
        }
    }
}

private fun calculateRangeInfoList(
    ranges: List<ClosedRange<LocalDate>>,
    config: BaseMonthCalendarConfig,
    gridInfo: EpicCalendarGridInfo,
): List<EpicRangeInfo> {
    val firstDayOfWeek = config.daysOfWeek.first()
    return ranges.mapNotNull {
        calculateEpicRangeInfo(
            displayDaysOfAdjacentMonths = config.displayDaysOfAdjacentMonths,
            gridInfo = gridInfo,
            startDate = it.start,
            endDate = it.endInclusive,
            firstDayOfWeek = firstDayOfWeek,
        )
    }
}

@Composable
private fun BaseMonthCalendarDaysOfWeek(
    config: BaseMonthCalendarConfig,
    onDayOfWeekClick: ((DayOfWeek) -> Unit)?,
    dayOfWeekContent: BaseDayOfWeekContent,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        config.daysOfWeek.forEach { dayOfWeek ->
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                val clickModifier = if (onDayOfWeekClick == null) {
                    Modifier
                } else {
                    Modifier.clickable {
                        onDayOfWeekClick(dayOfWeek)
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(config.dayOfWeekShape)
                        .height(config.dayOfWeekViewHeight)
                        .fillMaxWidth()
                        .then(clickModifier),
                    contentAlignment = Alignment.Center,
                ) {
                    dayOfWeekContent(dayOfWeek)
                }
            }
        }
    }
}

@Composable
private fun BaseMonthCalendarWeekRow(
    rowDates: List<LocalDate>,
    currentMonth: YearMonth,
    today: LocalDate,
    config: BaseMonthCalendarConfig,
    onDayClick: ((LocalDate) -> Unit)?,
    dayContent: BaseDayContent,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        rowDates.forEach { date ->
            val isInCurrentMonth = date in currentMonth
            val isToday = date == today

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (config.displayDaysOfAdjacentMonths || isInCurrentMonth) {
                    val clickModifier = if (onDayClick == null) {
                        Modifier
                    } else {
                        Modifier.clickable {
                            onDayClick(date)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(config.dayOfMonthShape)
                            .height(config.dayOfMonthViewHeight)
                            .fillMaxWidth()
                            .then(clickModifier),
                        contentAlignment = Alignment.Center,
                    ) {
                        dayContent(
                            BaseDayCell(
                                date = date,
                                isInCurrentMonth = isInCurrentMonth,
                                isToday = isToday,
                            ),
                        )
                    }
                }
            }
        }
    }
}
