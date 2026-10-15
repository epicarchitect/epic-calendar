package epicarchitect.calendar.compose.ranges

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import epicarchitect.calendar.EpicRangeInfo
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig

internal fun Modifier.drawBaseRanges(
    config: BaseMonthCalendarConfig,
    rangeInfoList: List<EpicRangeInfo>,
    color: Color
): Modifier {
    if (rangeInfoList.isEmpty() || color == Color.Unspecified) return this

    return drawBehind {
        val contentPadding = config.contentPadding
        val contentPaddingTop = contentPadding.calculateTopPadding()
        val contentPaddingLeft = contentPadding.calculateLeftPadding(layoutDirection)
        val contentPaddingRight = contentPadding.calculateRightPadding(layoutDirection)
        val contentPaddingBottom = contentPadding.calculateBottomPadding()
        val dayOfWeekHeightPx = config.dayOfWeekViewHeight.toPx()
        val dayOfMonthViewHeightPx = config.dayOfMonthViewHeight.toPx()
        val rowsSpacerHeightPx = config.rowsSpacerHeight.toPx()
        val columnWidthPx = config.columnWidth.toPx()
        val itemSize = Size(columnWidthPx, dayOfMonthViewHeightPx)

        inset(
            top = contentPaddingTop.toPx().let {
                if (config.displayDaysOfWeek.not()) it
                else it + dayOfWeekHeightPx + rowsSpacerHeightPx
            },
            bottom = contentPaddingBottom.toPx(),
            left = contentPaddingLeft.toPx(),
            right = contentPaddingRight.toPx()
        ) {
            rangeInfoList.forEach { info ->
                drawBaseRange(
                    rangeInfo = info,
                    color = color,
                    itemContainerWidthPx = size.width / 7f,
                    itemSize = itemSize,
                    rowsSpacerHeightPx = rowsSpacerHeightPx,
                    dayOfMonthShape = config.dayOfMonthShape
                )
            }
        }
    }
}
