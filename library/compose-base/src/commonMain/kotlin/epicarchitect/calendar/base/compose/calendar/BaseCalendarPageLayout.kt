package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import epicarchitect.calendar.base.EpicCalendarPage
import kotlinx.datetime.LocalDate

@Composable
internal fun BaseCalendarPageLayout(
    page: EpicCalendarPage,
    config: BaseCalendarConfig,
    dayContent: BaseDayContent,
    dayOfWeekContent: BaseDayOfWeekContent,
    modifier: Modifier = Modifier,
    backgroundContent: BaseCalendarBackgroundContent? = null,
) {
    BoxWithConstraints(modifier = modifier) {
        val layoutDirection = LocalLayoutDirection.current
        val density = LocalDensity.current
        val geometry = remember(page, config, constraints.maxWidth, density, layoutDirection) {
            createBaseCalendarPageGeometry(
                page = page,
                config = config,
                widthPx = constraints.maxWidth,
                density = density,
                layoutDirection = layoutDirection,
            )
        }
        backgroundContent?.invoke(this, geometry)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(config.contentPadding),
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
                    config = config,
                    dayContent = dayContent,
                )
            }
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
    config: BaseCalendarConfig,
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
                config = config,
                modifier = Modifier.weight(1f),
                dayContent = dayContent,
            )
        }
    }
}

@Composable
private fun BaseCalendarDay(
    date: LocalDate,
    isInCurrentRange: Boolean,
    config: BaseCalendarConfig,
    dayContent: BaseDayContent,
    modifier: Modifier = Modifier,
) {
    key(date) {
        val isVisible = config.displayOutsideDays || isInCurrentRange
        val cellModifier = modifier
            .clip(config.dayShape)
            .height(config.dayViewHeight)
            .fillMaxWidth()

        Box(
            modifier = cellModifier,
            contentAlignment = Alignment.Center,
        ) {
            if (isVisible) {
                dayContent(
                    BaseDayCell(
                        date = date,
                        isInCurrentRange = isInCurrentRange,
                    ),
                )
            }
        }
    }
}
