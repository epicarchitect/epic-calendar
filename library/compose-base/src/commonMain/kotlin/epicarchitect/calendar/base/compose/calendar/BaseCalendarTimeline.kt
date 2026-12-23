package epicarchitect.calendar.base.compose.calendar

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import epicarchitect.calendar.base.TimelineEvent
import epicarchitect.calendar.base.TimelineEventSegment
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime

typealias TimelineEventsContent = @Composable (ClosedRange<LocalDate>) -> List<TimelineEventItem>

typealias TimelineEventItemContent = @Composable BoxScope.(TimelineEventSegment) -> Unit

class TimelineEventItem(
    val event: TimelineEvent,
    val key: Any,
    val content: TimelineEventItemContent,
)

@Suppress("LongParameterList")
@Stable
class BaseCalendarTimeline(
    val events: TimelineEventsContent,
    val timeLabelContent: TimelineTimeLabelContent,
    val config: BaseTimelineConfig,
    val timeScrollState: ScrollState,
    val initialScrollTime: LocalTime,
    val timeSelection: BaseTimeSelectionState?,
    val selectionColor: Color,
) {
    init {
        val windowMinutes = config.endMinute - config.startMinute
        require(timeSelection == null || timeSelection.snapMinutes <= windowMinutes) {
            "timeSelection.snapMinutes must be <= timeline window ($windowMinutes minutes)"
        }
    }
}

@Composable
fun rememberBaseCalendarTimeline(
    events: TimelineEventsContent,
    timeLabelContent: TimelineTimeLabelContent,
    config: BaseTimelineConfig = rememberBaseTimelineConfig(),
    initialScrollTime: LocalTime = remember { LocalTime(hour = 8, minute = 0) },
    timeSelection: BaseTimeSelectionState? = null,
    selectionColor: Color = Color(0x33000000),
): BaseCalendarTimeline {
    val timeScrollState = rememberScrollState()
    val density = LocalDensity.current
    var appliedScrollKey by rememberSaveable { mutableStateOf<String?>(null) }
    val currentEvents by rememberUpdatedState(events)
    val currentTimeLabelContent by rememberUpdatedState(timeLabelContent)
    val scrollKey = remember(
        initialScrollTime,
        config.startHour,
        config.endHour,
        config.hourHeight,
        density,
    ) {
        listOf(
            initialScrollTime.toString(),
            config.startHour.toString(),
            config.endHour.toString(),
            config.hourHeight.toString(),
            density.toString(),
        ).joinToString(separator = "|")
    }

    LaunchedEffect(timeScrollState, scrollKey) {
        if (appliedScrollKey == scrollKey) return@LaunchedEffect

        val timeMinute = initialScrollTime.hour * MinutesPerHour + initialScrollTime.minute
        val targetMinute = timeMinute
            .coerceIn(config.startMinute..config.endMinute) - config.startMinute
        val hourHeightPx = with(density) { config.hourHeight.toPx() }
        val offsetPx = (hourHeightPx * targetMinute / MinutesPerHour).toInt()
        timeScrollState.scrollTo(offsetPx)
        appliedScrollKey = scrollKey
    }

    return remember(
        config,
        initialScrollTime,
        timeSelection,
        selectionColor,
        timeScrollState,
    ) {
        BaseCalendarTimeline(
            events = { dateRange -> currentEvents(dateRange) },
            timeLabelContent = { time -> currentTimeLabelContent(time) },
            config = config,
            timeScrollState = timeScrollState,
            initialScrollTime = initialScrollTime,
            timeSelection = timeSelection,
            selectionColor = selectionColor,
        )
    }
}

private const val MinutesPerHour = 60
