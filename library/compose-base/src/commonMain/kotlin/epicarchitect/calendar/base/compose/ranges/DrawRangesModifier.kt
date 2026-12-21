package epicarchitect.calendar.base.compose.ranges

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.Density
import epicarchitect.calendar.base.EpicRangeInfo
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig

internal fun Modifier.drawBaseRanges(
    config: BaseMonthCalendarConfig,
    rangeInfoList: List<EpicRangeInfo>,
    color: Color?
): Modifier {
    if (rangeInfoList.isEmpty() || color == null) return this

    return drawWithCache {
        val contentPaddingTopPx = config.contentPadding.calculateTopPadding().toPx()
        val contentPaddingLeftPx = config.contentPadding.calculateLeftPadding(layoutDirection).toPx()
        val contentPaddingRightPx = config.contentPadding.calculateRightPadding(layoutDirection).toPx()
        val contentPaddingBottomPx = config.contentPadding.calculateBottomPadding().toPx()
        val dayOfWeekHeightPx = config.dayOfWeekViewHeight.toPx()
        val dayOfMonthViewHeightPx = config.dayOfMonthViewHeight.toPx()
        val rowsSpacerHeightPx = config.rowsSpacerHeight.toPx()
        val itemSize = Size(
            width = (size.width - contentPaddingLeftPx - contentPaddingRightPx) / 7f,
            height = dayOfMonthViewHeightPx
        )
        val itemShapeOutline = config.dayOfMonthShape.createOutline(
            itemSize,
            layoutDirection,
            Density(density)
        )
        val displayDaysOfWeek = config.displayDaysOfWeek
        val rangeInfoListSnapshot = rangeInfoList

        onDrawBehind {
            inset(
                top = if (displayDaysOfWeek) {
                    contentPaddingTopPx + dayOfWeekHeightPx + rowsSpacerHeightPx
                } else {
                    contentPaddingTopPx
                },
                bottom = contentPaddingBottomPx,
                left = contentPaddingLeftPx,
                right = contentPaddingRightPx
            ) {
                rangeInfoListSnapshot.forEach { info ->
                    drawBaseRange(
                        rangeInfo = info,
                        color = color,
                        itemSize = itemSize,
                        rowsSpacerHeightPx = rowsSpacerHeightPx,
                        itemShapeOutline = itemShapeOutline
                    )
                }
            }
        }
    }
}
