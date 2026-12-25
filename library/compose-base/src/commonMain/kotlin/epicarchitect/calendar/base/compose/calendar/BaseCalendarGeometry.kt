package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import epicarchitect.calendar.base.EpicCalendarPage
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus

typealias BaseCalendarBackgroundContent = @Composable BoxScope.(BaseCalendarPageGeometry) -> Unit

@Suppress("LongParameterList")
@Immutable
class BaseCalendarPageGeometry(
    val pageDateRange: ClosedRange<LocalDate>,
    val currentRange: ClosedRange<LocalDate>,
    val columnCount: Int,
    val itemSize: Size,
    val rowsSpacerHeight: Float,
    val layoutDirection: LayoutDirection,
    val displayOutsideDays: Boolean,
    private val gridOrigin: Offset,
) {
    val dates: List<LocalDate> = List(
        size = pageDateRange.start.daysUntil(pageDateRange.endInclusive) + 1,
    ) { offset ->
        pageDateRange.start.plus(
            value = offset,
            unit = DateTimeUnit.DAY,
        )
    }

    private val rowHeight: Float
        get() = itemSize.height + rowsSpacerHeight

    fun cellRect(date: LocalDate): Rect? {
        if (date < pageDateRange.start || date > pageDateRange.endInclusive) return null

        val offset = pageDateRange.start.daysUntil(date)
        val topLeft = Offset(
            x = gridOrigin.x + visualColumn(column = offset % columnCount) * itemSize.width,
            y = gridOrigin.y + (offset / columnCount) * rowHeight,
        )
        return Rect(
            left = topLeft.x,
            top = topLeft.y,
            right = topLeft.x + itemSize.width,
            bottom = topLeft.y + itemSize.height,
        )
    }

    private fun visualColumn(column: Int): Int = if (layoutDirection == LayoutDirection.Rtl) {
        columnCount - 1 - column
    } else {
        column
    }
}

internal fun createBaseCalendarPageGeometry(
    page: EpicCalendarPage,
    config: BaseCalendarConfig,
    widthPx: Int,
    density: Density,
    layoutDirection: LayoutDirection,
): BaseCalendarPageGeometry {
    val contentPaddingLeftPx = with(density) {
        config.contentPadding.calculateLeftPadding(layoutDirection).toPx()
    }
    val contentPaddingRightPx = with(density) {
        config.contentPadding.calculateRightPadding(layoutDirection).toPx()
    }
    val contentPaddingTopPx = with(density) {
        config.contentPadding.calculateTopPadding().toPx()
    }
    val dayOfWeekHeightPx = with(density) { config.dayOfWeekViewHeight.toPx() }
    val dayViewHeightPx = with(density) { config.dayViewHeight.toPx() }
    val rowsSpacerHeightPx = with(density) { config.rowsSpacerHeight.toPx() }
    val itemSize = Size(
        width = (widthPx - contentPaddingLeftPx - contentPaddingRightPx) / page.columnCount.toFloat(),
        height = dayViewHeightPx,
    )
    val gridOrigin = Offset(
        x = contentPaddingLeftPx,
        y = if (config.displayDaysOfWeek) {
            contentPaddingTopPx + dayOfWeekHeightPx + rowsSpacerHeightPx
        } else {
            contentPaddingTopPx
        },
    )

    return BaseCalendarPageGeometry(
        pageDateRange = page.firstDate..page.lastDate,
        currentRange = page.currentRange,
        columnCount = page.columnCount,
        itemSize = itemSize,
        rowsSpacerHeight = rowsSpacerHeightPx,
        layoutDirection = layoutDirection,
        displayOutsideDays = config.displayOutsideDays,
        gridOrigin = gridOrigin,
    )
}
