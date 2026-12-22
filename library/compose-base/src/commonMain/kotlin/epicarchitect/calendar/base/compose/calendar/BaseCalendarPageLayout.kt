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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import epicarchitect.calendar.base.EpicCalendarPage
import epicarchitect.calendar.base.calculateEpicRangeInfo
import epicarchitect.calendar.base.compose.ranges.drawBaseRanges
import kotlinx.datetime.LocalDate

@Composable
internal fun BaseCalendarPageLayout(
    page: EpicCalendarPage,
    config: BaseCalendarConfig,
    today: LocalDate,
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    ranges: BaseCalendarRanges? = null,
    onDayClick: ((LocalDate) -> Unit)? = null,
) {
    val rangeInfoList = remember(ranges?.values, page, config.displayOutsideDays) {
        ranges?.values.orEmpty().mapNotNull {
            calculateEpicRangeInfo(
                displayOutsideDays = config.displayOutsideDays,
                page = page,
                startDate = it.start,
                endDate = it.endInclusive,
            )
        }
    }

    Column(
        modifier = modifier
            .drawBaseRanges(
                config = config,
                columnCount = page.columnCount,
                rangeInfoList = rangeInfoList,
                color = ranges?.color,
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
                today = today,
                config = config,
                onDayClick = onDayClick,
                dayContent = dayContent,
            )
        }
    }
}

internal fun EpicCalendarPage.dateAt(
    position: Offset,
    layoutWidth: Float,
    config: BaseCalendarConfig,
    density: Density,
    layoutDirection: LayoutDirection,
): LocalDate {
    val paddingLeft = with(density) {
        config.contentPadding.calculateLeftPadding(layoutDirection).toPx()
    }
    val paddingRight = with(density) {
        config.contentPadding.calculateRightPadding(layoutDirection).toPx()
    }
    val contentWidth = layoutWidth - paddingLeft - paddingRight
    val visualColumn = ((position.x - paddingLeft) / contentWidth * columnCount)
        .toInt()
        .coerceIn(minimumValue = 0, maximumValue = columnCount - 1)
    val column = if (layoutDirection == LayoutDirection.Rtl) {
        columnCount - 1 - visualColumn
    } else {
        visualColumn
    }

    val rowsTop = with(density) {
        val paddingTop = config.contentPadding.calculateTopPadding().toPx()
        val headerHeight = if (config.displayDaysOfWeek) {
            config.dayOfWeekViewHeight.toPx() + config.rowsSpacerHeight.toPx()
        } else {
            0f
        }
        paddingTop + headerHeight
    }
    val rowStep = with(density) {
        (config.dayViewHeight + config.rowsSpacerHeight).toPx()
    }
    val row = ((position.y - rowsTop) / rowStep)
        .toInt()
        .coerceIn(minimumValue = 0, maximumValue = rows.lastIndex)

    return rows[row][column]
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
    today: LocalDate,
    config: BaseCalendarConfig,
    onDayClick: ((LocalDate) -> Unit)?,
    dayContent: BaseDayContent,
    modifier: Modifier = Modifier,
) {
    key(date) {
        val isVisible = config.displayOutsideDays || isInCurrentRange
        val cellModifier = if (isVisible) {
            val clickModifier = if (onDayClick == null) {
                Modifier
            } else {
                Modifier.clickable {
                    onDayClick(date)
                }
            }
            modifier
                .clip(config.dayShape)
                .height(config.dayViewHeight)
                .fillMaxWidth()
                .then(clickModifier)
        } else {
            modifier
        }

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
