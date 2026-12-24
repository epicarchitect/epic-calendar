package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import epicarchitect.calendar.base.EpicCalendarPage
import epicarchitect.calendar.base.calculateEpicRangeInfo
import epicarchitect.calendar.base.compose.ranges.drawBaseRanges
import kotlinx.datetime.LocalDate

@Composable
internal fun BaseCalendarPageLayout(
    page: EpicCalendarPage,
    dateRange: ClosedRange<LocalDate>,
    config: BaseCalendarConfig,
    today: LocalDate,
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    ranges: List<BaseCalendarRanges> = emptyList(),
    onDayClick: ((LocalDate) -> Unit)? = null,
) {
    val rangeLayers = remember(ranges, page, config.displayOutsideDays) {
        ranges.mapNotNull { layer ->
            val rangeInfoList = layer.values.mapNotNull { range ->
                calculateEpicRangeInfo(
                    displayOutsideDays = config.displayOutsideDays,
                    page = page,
                    startDate = range.start,
                    endDate = range.endInclusive,
                )
            }
            if (rangeInfoList.isEmpty()) {
                null
            } else {
                layer.color to rangeInfoList
            }
        }
    }

    Column(
        modifier = modifier
            .drawBaseRanges(
                config = config,
                columnCount = page.columnCount,
                layers = rangeLayers,
            )
            .then(Modifier.padding(config.contentPadding)),
        verticalArrangement = Arrangement.spacedBy(config.rowsSpacerHeight),
    ) {
        if (config.displayDaysOfWeek) {
            BaseCalendarDaysOfWeek(
                columnDates = page.rows.first(),
                config = config,
                dayOfWeekContent = dayOfWeekContent,
            )
        }

        page.rows.forEach { rowDates ->
            BaseCalendarWeekRow(
                rowDates = rowDates,
                currentRange = page.currentRange,
                dateRange = dateRange,
                today = today,
                config = config,
                onDayClick = onDayClick,
                dayContent = dayContent,
            )
        }
    }
}

@Composable
private fun BaseCalendarDaysOfWeek(
    columnDates: List<LocalDate>,
    config: BaseCalendarConfig,
    dayOfWeekContent: BaseDayOfWeekContent,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        columnDates.forEach { date ->
            val dayOfWeek = date.dayOfWeek

            key(dayOfWeek) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(config.dayOfWeekShape)
                        .height(config.dayOfWeekViewHeight)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    dayOfWeekContent(dayOfWeek)
                }
            }
        }
    }
}

@Composable
private fun BaseCalendarWeekRow(
    rowDates: List<LocalDate>,
    currentRange: ClosedRange<LocalDate>,
    dateRange: ClosedRange<LocalDate>,
    today: LocalDate,
    config: BaseCalendarConfig,
    onDayClick: ((LocalDate) -> Unit)?,
    dayContent: BaseDayContent,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        rowDates.forEach { date ->
            BaseCalendarDay(
                date = date,
                isInCurrentRange = date in currentRange,
                isInDateRange = date in dateRange,
                today = today,
                config = config,
                modifier = Modifier.weight(1f),
                onDayClick = onDayClick,
                dayContent = dayContent,
            )
        }
    }
}

@Composable
private fun BaseCalendarDay(
    date: LocalDate,
    isInCurrentRange: Boolean,
    isInDateRange: Boolean,
    today: LocalDate,
    config: BaseCalendarConfig,
    onDayClick: ((LocalDate) -> Unit)?,
    dayContent: BaseDayContent,
    modifier: Modifier = Modifier,
) {
    key(date) {
        val isVisible = config.displayOutsideDays || isInCurrentRange
        val clickModifier = if (isVisible && isInDateRange && onDayClick != null) {
            Modifier.clickable {
                onDayClick(date)
            }
        } else {
            Modifier
        }
        val cellModifier = modifier
            .clip(config.dayShape)
            .height(config.dayViewHeight)
            .fillMaxWidth()
            .then(clickModifier)

        Box(
            modifier = cellModifier,
            contentAlignment = Alignment.Center,
        ) {
            if (isVisible) {
                dayContent(
                    BaseDayCell(
                        date = date,
                        isInCurrentRange = isInCurrentRange,
                        isToday = date == today,
                    ),
                )
            }
        }
    }
}
