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
import epicarchitect.calendar.base.EpicGridCoordinates
import epicarchitect.calendar.base.EpicRangeInfo
import epicarchitect.calendar.base.calculateEpicRangeInfo
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

typealias BaseCalendarBackgroundContent = @Composable BoxScope.(BaseCalendarPageGeometry) -> Unit

@Immutable
class BaseCalendarPageGeometry internal constructor(
    private val page: EpicCalendarPage,
    private val displayOutsideDays: Boolean,
    val itemSize: Size,
    val rowsSpacerHeight: Float,
    val layoutDirection: LayoutDirection,
    private val gridOrigin: Offset,
) {
    val pageDateRange: ClosedRange<LocalDate> = page.firstDate..page.lastDate
    val dates: List<LocalDate> = page.rows.flatten()
    val columnCount: Int = page.columnCount

    private val rowHeight: Float
        get() = itemSize.height + rowsSpacerHeight

    fun cellRect(date: LocalDate): Rect? {
        if (date < pageDateRange.start || date > pageDateRange.endInclusive) return null

        val offset = pageDateRange.start.daysUntil(date)
        val topLeft = cellTopLeft(
            EpicGridCoordinates(
                x = offset % columnCount,
                y = offset / columnCount,
            ),
        )
        return Rect(
            left = topLeft.x,
            top = topLeft.y,
            right = topLeft.x + itemSize.width,
            bottom = topLeft.y + itemSize.height,
        )
    }

    fun rangeGeometry(range: ClosedRange<LocalDate>): BaseCalendarRangeGeometry? {
        val rangeInfo = calculateEpicRangeInfo(
            displayOutsideDays = displayOutsideDays,
            page = page,
            startDate = range.start,
            endDate = range.endInclusive,
        ) ?: return null

        return BaseCalendarRangeGeometry(
            rects = calculateRangeRects(rangeInfo),
            outlineOffsets = buildList {
                if (rangeInfo.isStartInGrid) add(cellTopLeft(rangeInfo.startCoordinates))
                if (rangeInfo.isEndInGrid) add(cellTopLeft(rangeInfo.endCoordinates))
            },
        )
    }

    private fun cellTopLeft(coordinates: EpicGridCoordinates): Offset = Offset(
        x = gridOrigin.x + visualColumn(coordinates.x) * itemSize.width,
        y = gridOrigin.y + coordinates.y * rowHeight,
    )

    private fun calculateRangeRects(rangeInfo: EpicRangeInfo): List<Rect> {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val startX = startEdgeX(rangeInfo = rangeInfo, isRtl = isRtl)
        val endX = endEdgeX(rangeInfo = rangeInfo, isRtl = isRtl)
        val startY = rangeInfo.startCoordinates.y * rowHeight
        val endY = rangeInfo.endCoordinates.y * rowHeight

        val relativeRects = if (rangeInfo.startCoordinates.y == rangeInfo.endCoordinates.y) {
            listOf(singleRowRect(startX = startX, endX = endX, top = startY))
        } else {
            multiRowRects(
                rangeInfo = rangeInfo,
                startX = startX,
                endX = endX,
                startY = startY,
                endY = endY,
                isRtl = isRtl,
            )
        }

        return relativeRects.map { rect ->
            Rect(
                left = rect.left + gridOrigin.x,
                top = rect.top + gridOrigin.y,
                right = rect.right + gridOrigin.x,
                bottom = rect.bottom + gridOrigin.y,
            )
        }
    }

    private fun startEdgeX(
        rangeInfo: EpicRangeInfo,
        isRtl: Boolean,
    ): Float {
        val cellX = visualColumn(rangeInfo.startCoordinates.x) * itemSize.width
        return cellX + when {
            rangeInfo.isStartInGrid -> itemSize.width / 2f
            isRtl -> itemSize.width
            else -> 0f
        }
    }

    private fun endEdgeX(
        rangeInfo: EpicRangeInfo,
        isRtl: Boolean,
    ): Float {
        val cellX = visualColumn(rangeInfo.endCoordinates.x) * itemSize.width
        return cellX + when {
            rangeInfo.isEndInGrid -> itemSize.width / 2f
            isRtl -> 0f
            else -> itemSize.width
        }
    }

    private fun singleRowRect(
        startX: Float,
        endX: Float,
        top: Float,
    ): Rect = Rect(
        left = minOf(a = startX, b = endX),
        top = top,
        right = maxOf(a = startX, b = endX),
        bottom = top + itemSize.height,
    )

    private fun multiRowRects(
        rangeInfo: EpicRangeInfo,
        startX: Float,
        endX: Float,
        startY: Float,
        endY: Float,
        isRtl: Boolean,
    ): List<Rect> {
        val gridWidth = itemSize.width * columnCount
        return buildList {
            add(
                if (isRtl) {
                    Rect(
                        left = 0f,
                        top = startY,
                        right = startX,
                        bottom = startY + itemSize.height,
                    )
                } else {
                    Rect(
                        left = startX,
                        top = startY,
                        right = gridWidth,
                        bottom = startY + itemSize.height,
                    )
                },
            )
            for (row in rangeInfo.startCoordinates.y + 1 until rangeInfo.endCoordinates.y) {
                val top = row * rowHeight
                add(
                    Rect(
                        left = 0f,
                        top = top,
                        right = gridWidth,
                        bottom = top + itemSize.height,
                    ),
                )
            }
            add(
                if (isRtl) {
                    Rect(
                        left = endX,
                        top = endY,
                        right = gridWidth,
                        bottom = endY + itemSize.height,
                    )
                } else {
                    Rect(
                        left = 0f,
                        top = endY,
                        right = endX,
                        bottom = endY + itemSize.height,
                    )
                },
            )
        }
    }

    private fun visualColumn(column: Int): Int = if (layoutDirection == LayoutDirection.Rtl) {
        columnCount - 1 - column
    } else {
        column
    }
}

@Immutable
data class BaseCalendarRangeGeometry(
    val rects: List<Rect>,
    val outlineOffsets: List<Offset>,
)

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
        page = page,
        displayOutsideDays = config.displayOutsideDays,
        itemSize = itemSize,
        rowsSpacerHeight = rowsSpacerHeightPx,
        layoutDirection = layoutDirection,
        gridOrigin = gridOrigin,
    )
}
