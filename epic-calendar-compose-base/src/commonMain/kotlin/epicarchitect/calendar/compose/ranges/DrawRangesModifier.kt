package epicarchitect.calendar.compose.ranges

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.Density
import epicarchitect.calendar.EpicRangeInfo
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig

internal fun Modifier.drawBaseRanges(
    config: BaseMonthCalendarConfig,
    rangeInfoList: List<EpicRangeInfo>,
    color: Color
): Modifier {
    if (rangeInfoList.isEmpty() || color == Color.Unspecified) return this

    return drawWithCache {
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
        val itemShapeOutline = config.dayOfMonthShape.createOutline(
            itemSize,
            layoutDirection,
            Density(density)
        )
        val displayDaysOfWeek = config.displayDaysOfWeek
        val rangeInfoListSnapshot = rangeInfoList

        onDrawBehind {
            inset(
                top = contentPaddingTop.toPx().let {
                    if (displayDaysOfWeek.not()) it
                    else it + dayOfWeekHeightPx + rowsSpacerHeightPx
                },
                bottom = contentPaddingBottom.toPx(),
                left = contentPaddingLeft.toPx(),
                right = contentPaddingRight.toPx()
            ) {
                rangeInfoListSnapshot.forEach { info ->
                    drawBaseRange(
                        rangeInfo = info,
                        color = color,
                        itemSize = itemSize,
                        itemContainerWidthPx = size.width / 7f,
                        rowsSpacerHeightPx = rowsSpacerHeightPx,
                        itemShapeOutline = itemShapeOutline
                    )
                }
            }
        }
    }
}
