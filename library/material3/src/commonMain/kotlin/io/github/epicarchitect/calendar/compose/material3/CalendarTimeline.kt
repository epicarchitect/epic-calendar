package io.github.epicarchitect.calendar.compose.material3

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.epicarchitect.calendar.compose.base.BaseCalendarPageScope
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

typealias TimelineEventsProvider = (ClosedRange<LocalDate>) -> List<TimelineEventItem>

typealias TimelineEventItemContent = @Composable BoxScope.(TimelineEventSegment) -> Unit

typealias TimelineDayOverlayContent = @Composable BoxScope.(LocalDate) -> Unit

typealias TimeSelectionContent = @Composable BoxScope.(TimeSelectionSpan) -> Unit

typealias TimelineBackgroundContent = @Composable BoxScope.(TimelineConfig, List<LocalDate>) -> Unit

class TimelineLayoutScope internal constructor(
    val dates: List<LocalDate>,
    val dateRange: ClosedRange<LocalDate>,
    val config: TimelineConfig,
    val timedContent: @Composable () -> Unit,
)

typealias TimelineLayoutContent = @Composable (TimelineLayoutScope) -> Unit

private val DefaultTimelineLayoutContent: TimelineLayoutContent = { scope ->
    scope.timedContent()
}

class TimelineEventItem(
    val event: TimelineEvent,
    val key: Any,
    val content: TimelineEventItemContent,
)

@Suppress("LongParameterList")
@Stable
internal class CalendarTimeline(
    val events: TimelineEventsProvider,
    val timeLabelContent: TimelineTimeLabelContent,
    val config: TimelineConfig,
    val timeSelection: TimeSelectionState?,
    val selectionContent: TimeSelectionContent? = null,
    val backgroundContent: TimelineBackgroundContent? = null,
    val layoutContent: TimelineLayoutContent = DefaultTimelineLayoutContent,
) {
    init {
        val windowMinutes = config.endMinute - config.startMinute
        require(timeSelection == null || timeSelection.snapMinutes <= windowMinutes) {
            "timeSelection.snapMinutes must be <= timeline window ($windowMinutes minutes)"
        }
    }
}

@Stable
class CalendarTimelineState internal constructor(
    config: TimelineConfig,
    initialScrollTime: LocalTime,
) {
    internal var config: TimelineConfig = config

    private var scrollMinutes: Float by mutableStateOf(
        value = inWindowMinutes(time = initialScrollTime, config = config).toFloat(),
    )

    var scrollTime: LocalTime
        get() {
            val minute = scrollMinute
                .roundToInt()
                .coerceIn(
                    minimumValue = config.startMinute,
                    maximumValue = config.endMinute,
                )
                .coerceAtMost(MaxMinuteOfDay)
            return LocalTime(
                hour = minute / MinutesPerHour,
                minute = minute % MinutesPerHour,
            )
        }
        set(value) {
            scrollMinutes = inWindowMinutes(time = value, config = config).toFloat()
        }

    internal var scrollMinute: Float
        get() = scrollMinutes
        set(value) {
            scrollMinutes = value.coerceIn(
                minimumValue = config.startMinute.toFloat(),
                maximumValue = config.endMinute.toFloat(),
            )
        }

    internal fun scrollOffsetPx(
        minute: Float,
        hourHeightPx: Float,
    ): Int {
        val offsetMinutes = minute.coerceIn(
            minimumValue = config.startMinute.toFloat(),
            maximumValue = config.endMinute.toFloat(),
        ) - config.startMinute
        return (offsetMinutes / MinutesPerHour * hourHeightPx).roundToInt()
    }
}

@Composable
internal fun rememberTimelinePage(
    events: TimelineEventsProvider,
    timeLabelContent: TimelineTimeLabelContent,
    config: TimelineConfig,
    initialScrollTime: LocalTime,
    timeSelection: TimeSelectionState? = null,
    state: CalendarTimelineState = rememberCalendarTimelineState(
        config = config,
        initialScrollTime = initialScrollTime,
    ),
    selectionContent: TimeSelectionContent? = null,
    backgroundContent: TimelineBackgroundContent? = null,
    layoutContent: TimelineLayoutContent = DefaultTimelineLayoutContent,
): @Composable (BaseCalendarPageScope, TimelineDayOverlayContent?) -> Unit {
    val currentEvents by rememberUpdatedState(events)
    val currentTimeLabelContent by rememberUpdatedState(timeLabelContent)
    val timeline = remember(
        config,
        timeSelection,
        selectionContent,
        backgroundContent,
        layoutContent,
    ) {
        CalendarTimeline(
            events = { dateRange -> currentEvents(dateRange) },
            timeLabelContent = { time -> currentTimeLabelContent(time) },
            config = config,
            timeSelection = timeSelection,
            selectionContent = selectionContent,
            backgroundContent = backgroundContent,
            layoutContent = layoutContent,
        )
    }
    val content: @Composable (BaseCalendarPageScope, TimelineDayOverlayContent?) -> Unit = remember(timeline, state) {
        { page, dayOverlay ->
            CalendarTimelinePage(
                timeline = timeline,
                timelineState = state,
                page = page,
                dayOverlay = dayOverlay,
            )
        }
    }
    return content
}

@Composable
fun rememberCalendarTimelineState(
    config: TimelineConfig,
    initialScrollTime: LocalTime,
): CalendarTimelineState {
    val state = rememberSaveable(
        saver = calendarTimelineStateSaver(
            config = config,
            initialScrollTime = initialScrollTime,
        ),
    ) {
        CalendarTimelineState(
            config = config,
            initialScrollTime = initialScrollTime,
        )
    }
    state.config = config
    return state
}

internal fun calendarTimelineStateSaver(
    config: TimelineConfig,
    initialScrollTime: LocalTime,
): Saver<CalendarTimelineState, String> = Saver(
    save = { state -> state.scrollMinute.toString() },
    restore = { saved ->
        val minute = saved.toFloatOrNull()
        if (minute == null) {
            null
        } else {
            CalendarTimelineState(
                config = config,
                initialScrollTime = initialScrollTime,
            ).apply {
                scrollMinute = minute
            }
        }
    },
)

private fun inWindowMinutes(
    time: LocalTime,
    config: TimelineConfig,
): Int = (time.hour * MinutesPerHour + time.minute).coerceIn(
    minimumValue = config.startMinute,
    maximumValue = config.endMinute,
)

private const val MinutesPerHour = 60
private const val MaxMinuteOfDay = 23 * MinutesPerHour + 59
