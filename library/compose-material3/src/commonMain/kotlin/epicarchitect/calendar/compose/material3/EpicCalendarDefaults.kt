package epicarchitect.calendar.compose.material3

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.BaseCalendarZoom
import epicarchitect.calendar.base.EpicCalendarMode
import epicarchitect.calendar.base.compose.calendar.BaseCalendarConfig
import epicarchitect.calendar.base.compose.calendar.BaseDayCell
import epicarchitect.calendar.base.compose.calendar.BaseDayContent
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.localized
import epicarchitect.calendar.base.rememberLocalDateTime
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

object EpicCalendarDefaults {

    fun config(
        rowsSpacerHeight: Dp = 4.dp,
        dayOfWeekViewHeight: Dp = 40.dp,
        dayViewHeight: Dp = 40.dp,
        dayOfWeekShape: Shape = RoundedCornerShape(16.dp),
        dayShape: Shape = RoundedCornerShape(16.dp),
        contentPadding: PaddingValues = PaddingValues(0.dp),
        displayOutsideDays: Boolean = true,
        fixedSixWeekGrid: Boolean = true,
        displayDaysOfWeek: Boolean = true,
    ): BaseCalendarConfig = BaseCalendarConfig(
        rowsSpacerHeight = rowsSpacerHeight,
        dayOfWeekViewHeight = dayOfWeekViewHeight,
        dayViewHeight = dayViewHeight,
        dayOfWeekShape = dayOfWeekShape,
        dayShape = dayShape,
        contentPadding = contentPadding,
        displayOutsideDays = displayOutsideDays,
        fixedSixWeekGrid = fixedSixWeekGrid,
        displayDaysOfWeek = displayDaysOfWeek,
    )

    fun zoom(
        modes: List<EpicCalendarMode> = DefaultZoomModes,
        animationDurationMillis: Int = DefaultZoomAnimationDurationMillis,
        animationEasing: Easing = DefaultZoomAnimationEasing,
        animationScale: Float = DefaultZoomAnimationScale,
    ): BaseCalendarZoom = BaseCalendarZoom(
        modes = modes,
        animationDurationMillis = animationDurationMillis,
        animationEasing = animationEasing,
        animationScale = animationScale,
    )

    fun dateRange(today: LocalDate): ClosedRange<LocalDate> = today.minus(
        value = DefaultDateRangeYears,
        unit = DateTimeUnit.YEAR,
    )..today.plus(
        value = DefaultDateRangeYears,
        unit = DateTimeUnit.YEAR,
    )

    @Composable
    fun dayContent(
        selection: BaseDatePickerState? = null,
        selectionColors: EpicSelectionColors = EpicSelectionDefaults.colors(),
        today: LocalDate = rememberLocalDateTime().date,
        dateRange: ClosedRange<LocalDate>? = null,
        onClick: ((LocalDate) -> Unit)? = null,
    ): BaseDayContent {
        val currentOnClick = rememberUpdatedState(onClick)
        val hasOnClick = onClick != null
        return remember(selection, selectionColors, today, dateRange, hasOnClick) {
            { cell ->
                val inDateRange = dateRange == null || cell.date in dateRange
                val cellOnClick: (() -> Unit)? = if (inDateRange && (selection != null || hasOnClick)) {
                    {
                        selection?.toggleDateSelection(cell.date)
                        currentOnClick.value?.invoke(cell.date)
                    }
                } else {
                    null
                }
                if (selection == null) {
                    DayContent(
                        cell = cell,
                        isToday = cell.date == today,
                        onClick = cellOnClick,
                    )
                } else {
                    EpicSelectionDefaults.DayContent(
                        cell = cell,
                        state = selection,
                        selectionColors = selectionColors,
                        isToday = cell.date == today,
                        onClick = cellOnClick,
                    )
                }
            }
        }
    }

    @Composable
    fun DayContent(
        cell: BaseDayCell,
        modifier: Modifier = Modifier,
        textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
        outsideDaysAlpha: Float = 0.5f,
        isToday: Boolean = false,
        todayContentColor: Color = MaterialTheme.colorScheme.primary,
        onClick: (() -> Unit)? = null,
    ) {
        val alpha = if (cell.isInCurrentRange) 1.0f else outsideDaysAlpha
        val color = if (isToday) todayContentColor else contentColor
        if (onClick == null) {
            Text(
                modifier = modifier.alpha(alpha),
                text = cell.date.day.toString(),
                style = textStyle,
                color = color,
            )
        } else {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    modifier = Modifier.alpha(alpha),
                    text = cell.date.day.toString(),
                    style = textStyle,
                    color = color,
                )
            }
        }
    }

    @Composable
    fun DayOfWeekContent(
        dayOfWeek: DayOfWeek,
        modifier: Modifier = Modifier,
        locale: Locale = LocalLocale.current,
        textStyle: TextStyle = MaterialTheme.typography.labelMedium,
        contentColor: Color = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(
            modifier = modifier,
            text = dayOfWeek.localized(locale),
            style = textStyle,
            color = contentColor,
        )
    }
}

private val DefaultZoomModes = listOf(
    EpicCalendarMode.Month,
    EpicCalendarMode.Weeks(2),
    EpicCalendarMode.Weeks(1),
    EpicCalendarMode.Days(3),
    EpicCalendarMode.Days(1),
)

private const val DefaultZoomAnimationDurationMillis = 360
private const val DefaultZoomAnimationScale = 0.1f
private val DefaultZoomAnimationEasing: Easing = FastOutSlowInEasing

private const val DefaultDateRangeYears = 100
