package io.github.epicarchitect.calendar.compose.base

import kotlinx.datetime.LocalDate

@Suppress("LongParameterList")
class BaseCalendarPageScope internal constructor(
    internal val page: CalendarPage,
    val dates: List<LocalDate>,
    val currentRange: ClosedRange<LocalDate>,
    val dateRange: ClosedRange<LocalDate>,
    val mode: CalendarMode,
    val config: BaseCalendarConfig,
    val dayContent: BaseDayContent,
    val dayOfWeekContent: BaseDayOfWeekContent,
    val backgroundContent: BaseCalendarBackgroundContent?,
)
