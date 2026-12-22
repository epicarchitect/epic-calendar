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
) {
    constructor(
        event: TimelineEvent,
        content: TimelineEventItemContent,
    ) : this(
        event = event,
        key = event,
        content = content,
    )
}

@Suppress("LongParameterList")
@Stable
class BaseCalendarTimeline(
    val events: TimelineEventsContent,
    val dayHeaderContent: TimelineDayHeaderContent,
    val timeLabelContent: TimelineTimeLabelContent,
    val config: BaseTimelineConfig,
    val timeScrollState: ScrollState,
    val initialScrollTime: LocalTime,
    val timeSelection: BaseTimeSelectionState?,
    val selectionColor: Color,
)

@Composable
fun rememberBaseCalendarTimeline(
    events: TimelineEventsContent,
    dayHeaderContent: TimelineDayHeaderContent,
    timeLabelContent: TimelineTimeLabelContent,
    config: BaseTimelineConfig = rememberBaseTimelineConfig(),
    initialScrollTime: LocalTime = remember { LocalTime(hour = 8, minute = 0) },
    timeSelection: BaseTimeSelectionState? = null,
    selectionColor: Color = Color(0x33000000),
): BaseCalendarTimeline {
    val timeScrollState = rememberScrollState()
    val density = LocalDensity.current
    var initialScrollApplied by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(timeScrollState, initialScrollTime, config, density) {
        if (initialScrollApplied) return@LaunchedEffect

        val timeMinute = initialScrollTime.hour * MinutesPerHour + initialScrollTime.minute
        val targetMinute = timeMinute
            .coerceIn(config.startMinute..config.endMinute) - config.startMinute
        val hourHeightPx = with(density) { config.hourHeight.toPx() }
        val offsetPx = (hourHeightPx * targetMinute / MinutesPerHour).toInt()
        timeScrollState.scrollTo(offsetPx)
        initialScrollApplied = true
    }

    return remember(
        events,
        dayHeaderContent,
        timeLabelContent,
        config,
        initialScrollTime,
        timeSelection,
        selectionColor,
        timeScrollState,
    ) {
        BaseCalendarTimeline(
            events = events,
            dayHeaderContent = dayHeaderContent,
            timeLabelContent = timeLabelContent,
            config = config,
            timeScrollState = timeScrollState,
            initialScrollTime = initialScrollTime,
            timeSelection = timeSelection,
            selectionColor = selectionColor,
        )
    }
}

private const val MinutesPerHour = 60
