package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.math.roundToInt

typealias TimelineEventsProvider = (ClosedRange<LocalDate>) -> List<TimelineEventItem>

typealias TimelineEventItemContent = @Composable BoxScope.(TimelineEventSegment) -> Unit

typealias TimelineDayOverlayContent = @Composable BoxScope.(LocalDate) -> Unit

typealias TimeSelectionContent = @Composable BoxScope.(TimeSelectionSpan) -> Unit

typealias TimelineBackgroundContent = @Composable BoxScope.(BaseTimelineConfig, List<LocalDate>) -> Unit

typealias BaseTimelineContent = @Composable (
    page: BaseCalendarPageScope,
    contentPadding: PaddingValues,
    dayOverlay: TimelineDayOverlayContent?,
) -> Unit

class TimelineLayoutScope internal constructor(
    val dates: List<LocalDate>,
    val dateRange: ClosedRange<LocalDate>,
    val config: BaseTimelineConfig,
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
internal class BaseCalendarTimeline(
    val events: TimelineEventsProvider,
    val timeLabelContent: TimelineTimeLabelContent,
    val config: BaseTimelineConfig,
    val timeSelection: BaseTimeSelectionState?,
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
class BaseCalendarTimelineState internal constructor(
    config: BaseTimelineConfig,
    initialScrollTime: LocalTime,
) {
    internal var config: BaseTimelineConfig = config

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
fun rememberBaseCalendarTimeline(
    events: TimelineEventsProvider,
    timeLabelContent: TimelineTimeLabelContent,
    config: BaseTimelineConfig,
    initialScrollTime: LocalTime,
    timeSelection: BaseTimeSelectionState? = null,
    state: BaseCalendarTimelineState = rememberBaseCalendarTimelineState(
        config = config,
        initialScrollTime = initialScrollTime,
    ),
    selectionContent: TimeSelectionContent? = null,
    backgroundContent: TimelineBackgroundContent? = null,
    layoutContent: TimelineLayoutContent = DefaultTimelineLayoutContent,
): BaseTimelineContent {
    val currentEvents by rememberUpdatedState(events)
    val currentTimeLabelContent by rememberUpdatedState(timeLabelContent)
    val timeline = remember(
        config,
        timeSelection,
        selectionContent,
        backgroundContent,
        layoutContent,
    ) {
        BaseCalendarTimeline(
            events = { dateRange -> currentEvents(dateRange) },
            timeLabelContent = { time -> currentTimeLabelContent(time) },
            config = config,
            timeSelection = timeSelection,
            selectionContent = selectionContent,
            backgroundContent = backgroundContent,
            layoutContent = layoutContent,
        )
    }
    return remember<BaseTimelineContent>(timeline, state) {
        { page, contentPadding, dayOverlay ->
            BaseTimelinePage(
                timeline = timeline,
                timelineState = state,
                page = page,
                contentPadding = contentPadding,
                dayOverlay = dayOverlay,
            )
        }
    }
}

@Composable
fun rememberBaseCalendarTimelineState(
    config: BaseTimelineConfig,
    initialScrollTime: LocalTime,
): BaseCalendarTimelineState {
    val state = rememberSaveable(
        saver = baseCalendarTimelineStateSaver(
            config = config,
            initialScrollTime = initialScrollTime,
        ),
    ) {
        BaseCalendarTimelineState(
            config = config,
            initialScrollTime = initialScrollTime,
        )
    }
    state.config = config
    return state
}

internal fun baseCalendarTimelineStateSaver(
    config: BaseTimelineConfig,
    initialScrollTime: LocalTime,
): Saver<BaseCalendarTimelineState, String> = Saver(
    save = { state -> state.scrollMinute.toString() },
    restore = { saved ->
        val minute = saved.toFloatOrNull()
        if (minute == null) {
            null
        } else {
            BaseCalendarTimelineState(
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
    config: BaseTimelineConfig,
): Int = (time.hour * MinutesPerHour + time.minute).coerceIn(
    minimumValue = config.startMinute,
    maximumValue = config.endMinute,
)

private const val MinutesPerHour = 60
private const val MaxMinuteOfDay = 23 * MinutesPerHour + 59
