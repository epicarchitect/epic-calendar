package io.github.epicarchitect.calendar.compose.base

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
class BaseCalendarTimeline internal constructor(
    val events: TimelineEventsProvider,
    val timeLabelContent: TimelineTimeLabelContent,
    val config: BaseTimelineConfig,
    val initialScrollTime: LocalTime,
    val timeSelection: BaseTimeSelectionState?,
    val selectionContent: TimeSelectionContent?,
    val backgroundContent: TimelineBackgroundContent?,
    val layoutContent: TimelineLayoutContent,
    private val scrollMinutes: MutableState<Float>,
) {
    constructor(
        events: TimelineEventsProvider,
        timeLabelContent: TimelineTimeLabelContent,
        config: BaseTimelineConfig,
        initialScrollTime: LocalTime,
        timeSelection: BaseTimeSelectionState?,
        selectionContent: TimeSelectionContent? = null,
        backgroundContent: TimelineBackgroundContent? = null,
        layoutContent: TimelineLayoutContent = DefaultTimelineLayoutContent,
    ) : this(
        events = events,
        timeLabelContent = timeLabelContent,
        config = config,
        initialScrollTime = initialScrollTime,
        timeSelection = timeSelection,
        selectionContent = selectionContent,
        backgroundContent = backgroundContent,
        layoutContent = layoutContent,
        scrollMinutes = mutableStateOf(
            value = inWindowMinutes(time = initialScrollTime, config = config).toFloat(),
        ),
    )

    init {
        val windowMinutes = config.endMinute - config.startMinute
        require(timeSelection == null || timeSelection.snapMinutes <= windowMinutes) {
            "timeSelection.snapMinutes must be <= timeline window ($windowMinutes minutes)"
        }
    }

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
            scrollMinutes.value = inWindowMinutes(time = value, config = config).toFloat()
        }

    internal var scrollMinute: Float
        get() = scrollMinutes.value
        set(value) {
            scrollMinutes.value = value.coerceIn(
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
    selectionContent: TimeSelectionContent? = null,
    backgroundContent: TimelineBackgroundContent? = null,
    layoutContent: TimelineLayoutContent = DefaultTimelineLayoutContent,
): BaseCalendarTimeline {
    val currentEvents by rememberUpdatedState(events)
    val currentTimeLabelContent by rememberUpdatedState(timeLabelContent)
    val scrollMinutes = rememberSaveable {
        mutableStateOf(
            value = inWindowMinutes(time = initialScrollTime, config = config).toFloat(),
        )
    }

    return remember(
        config,
        initialScrollTime,
        timeSelection,
        selectionContent,
        backgroundContent,
        layoutContent,
        scrollMinutes,
    ) {
        BaseCalendarTimeline(
            events = { dateRange -> currentEvents(dateRange) },
            timeLabelContent = { time -> currentTimeLabelContent(time) },
            config = config,
            initialScrollTime = initialScrollTime,
            timeSelection = timeSelection,
            selectionContent = selectionContent,
            backgroundContent = backgroundContent,
            layoutContent = layoutContent,
            scrollMinutes = scrollMinutes,
        )
    }
}

private fun inWindowMinutes(
    time: LocalTime,
    config: BaseTimelineConfig,
): Int = (time.hour * MinutesPerHour + time.minute).coerceIn(
    minimumValue = config.startMinute,
    maximumValue = config.endMinute,
)

private const val MinutesPerHour = 60
private const val MaxMinuteOfDay = 23 * MinutesPerHour + 59
