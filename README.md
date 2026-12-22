# Epic Calendar

Compose Multiplatform library for displaying epic calendars.

### ATTENTION

This library is super experimental!

![epic-calendar](demo.gif)

### Features

- 100% design system agnostic framework — no Material dependency, no ready-made content.
  Works with Material 2, Material 3 or your custom design system
- Ready to use Material 3 components in a separate optional module
- Fully customizable day cells via slots with a `BaseDayCell`
- Date-anchored calendar state and pager over an arbitrary `ClosedRange<LocalDate>`
- Selectable dates support (`SelectableDates`)
- Date ranges as a single `BaseCalendarRanges` parameter with their color
- Public date-grid modes: month, two weeks, week, three days and custom day counts
- Animated zoom-style transitions between modes and two-finger pinch zoom to switch them
- Timeline pager with day / multi-day / week modes, events, overlaps, all-day lane and current-time indicator
- Date picker with single / multiple / range selection modes
- Any first day of week (resolved from the locale on Android, JVM, iOS and JS/WasmJs)
- Standard `kotlinx.datetime.LocalDate` and `ClosedRange<LocalDate>`
- Cached range drawing and unit tested grid, range and paging math

### Kotlin Multiplatform supported targets

- android
- ios
- jvm
- js
- wasmJs

### Modules

| Artifact | Description |
| --- | --- |
| `epic-calendar-compose-base` | Base framework: date-grid page / range model, timeline engine + `Base*` Compose UI based only on `foundation`, no Material, no ready-made content |
| `epic-calendar-compose-material3` | Ready to use `Epic*` Material 3 components and content |

Framework components are prefixed with `Base` and Material 3 components with `Epic`, so both
artifacts can be used in the same file without name collisions.

### Dependencies

The libraries are published on MavenCentral.

```Kotlin
dependencies {
    // base framework: calendar model + compose UI (foundation only)
    commonMainImplementation("io.github.epicarchitect:epic-calendar-compose-base:2.0.0")

    // optional material3 components
    commonMainImplementation("io.github.epicarchitect:epic-calendar-compose-material3:2.0.0")
}
```

### Calendar setup (framework)

`BaseCalendar` requires `dayContent` and `dayOfWeekContent` — the framework renders no default
cells itself, so you are in full control. The calendar displays the month containing
`state.focusedDate`.

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val locale = LocalLocale.current
val today = remember { todayBySystem(timeZone) }
val state = rememberBaseCalendarState(
    timeZone = timeZone,
    initialFocusedDate = today,
    locale = locale,
)

BaseCalendar(
    dayContent = { cell ->
        // BaseDayCell with date / isInCurrentRange / isToday
        Text(text = cell.date.day.toString())
    },
    dayOfWeekContent = { dayOfWeek ->
        Text(text = dayOfWeek.localized(locale))
    },
    state = state,
    today = today,
    config = rememberBaseCalendarConfig {
        copy(
            rowsSpacerHeight = 4.dp,
            dayOfWeekViewHeight = 40.dp,
            dayViewHeight = 40.dp,
            dayOfWeekShape = RoundedCornerShape(16.dp),
            dayShape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            displayOutsideDays = true,
            fixedSixWeekGrid = true,
            displayDaysOfWeek = true,
        )
    },
)
```

Day cells fill their column width, so the calendar adapts to the available width. `fixedSixWeekGrid`
controls the number of rows (six rows when `true`, complete weeks when `false`), while
`displayOutsideDays` only controls whether days outside the current month are rendered. Hidden days
keep their grid slots, so row height and range geometry do not change.

`BaseCalendarConfig` is an immutable rendering parameter:

```kotlin
val config = rememberBaseCalendarConfig {
    copy(displayOutsideDays = false)
}
```

Keep the resulting config at the screen level and pass it to the calendar components that should
share the same appearance.

### State

Each component exposes a hoistable state:

- `BaseCalendarState` owns the logical `focusedDate` and `firstDayOfWeek`.
- `BaseCalendarPagerState` binds a `BaseCalendarState` to a `dateRange` and a Compose pager.
- Date picker selection is represented by the `BaseDatePickerState` contract with three
  implementations: `SingleDatePickerState`, `MultipleDatePickerState` and `RangeDatePickerState`.

All expose snapshot-backed properties, so they react to changes and can be created directly in
previews or tests. Parameters of `rememberBaseCalendarState`, `rememberSingleDatePickerState`,
`rememberMultipleDatePickerState` and `rememberRangeDatePickerState` describe the initial state.
Later changes are made through state properties.

`BaseCalendarPagerState` requires `calendarState.focusedDate` to be inside `dateRange`.

Date-grid mode is public state and can be changed dynamically:

```kotlin
calendarState.mode = EpicCalendarMode.Month
calendarState.mode = EpicCalendarMode.Weeks(2)
calendarState.mode = EpicCalendarMode.Weeks(1)
calendarState.mode = EpicCalendarMode.Days(3)
```

`BaseCalendar` and `BaseCalendarPager` rebuild their pages around the same `focusedDate`. Pager mapping is
recreated when a mode changes; visual config changes do not reset navigation.

Mode changes animate with a zoom-style transition around the gesture center and focus the date
under that center. Two-finger pinch gestures switch modes like zoom in/out: spread fingers to
move toward `Days(1)`, pinch to move toward `Month`. The calendar ladder is `Month`, `Weeks(2)`,
`Weeks(1)`, `Days(3)`, `Days(1)`. The timeline uses `Weeks(1)`, `Days(3)`, `Days(1)`.

### Custom day cells

Day content receives a `BaseDayCell` with `date`, `isInCurrentRange` and `isToday`:

```kotlin
BaseCalendar(
    dayContent = { cell ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                modifier = Modifier.alpha(if (cell.isInCurrentRange) 1f else 0.5f),
                text = cell.date.day.toString(),
                style = if (cell.isToday) MaterialTheme.typography.titleMedium
                else MaterialTheme.typography.bodyMedium,
            )

            if (cell.isToday) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    },
    dayOfWeekContent = { /* ... */ },
    state = state,
)
```

### Pager calendar setup (framework)

The pager works with any inclusive date range:

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
val calendarState = rememberBaseCalendarState(
    timeZone = timeZone,
    initialFocusedDate = today,
)
val dateRange = remember {
    today.minus(100, DateTimeUnit.YEAR)..today.plus(100, DateTimeUnit.YEAR)
}
val pagerState = rememberBaseCalendarPagerState(
    dateRange = dateRange,
    calendarState = calendarState,
)

BaseCalendarPager(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    state = pagerState,
    config = rememberBaseCalendarConfig(),
    today = today,
)
```

The visible month title is derived from `pagerState.currentRange.start.yearMonth`. The same
`calendarState` can be observed or changed by the screen.

Navigation is available through suspend functions:

```kotlin
scope.launch {
    pagerState.scrollPages(1)
    pagerState.scrollPages(-12)
    pagerState.scrollToDate(targetDate)
}
```

`scrollToDate` only navigates when the date belongs to `dateRange`. To move focus without scrolling,
change `calendarState.focusedDate`; to scroll to a date, call `scrollToDate`.

Material 3 components provide a default range spanning 100 years before and after today:

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
EpicCalendarPager(
    today = today,
    state = rememberBaseCalendarPagerState(
        dateRange = remember { defaultEpicCalendarPagerDateRange(today) },
    ),
)
```

### Timeline setup

Timeline is part of `compose-base` and uses a dedicated model/renderer for day / multi-day / week views
with a vertical time axis. Events are provided as already expanded occurrences; recurrence, external
calendars and time-zone conversion stay outside the library.

`TimelineEvent` contains only time geometry. The framework does not assume an id, title, subtitle,
badges or any other content shape: `eventContent` receives a `TimelineEventSegment` and resolves the
payload from the caller's own data. `eventKey` is an optional key lambda, like `key` in `LazyColumn`;
it defaults to the event itself and is used for Compose keys and payload lookup:

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
val timelineState = rememberBaseTimelineState(
    dateRange = remember { defaultEpicCalendarPagerDateRange(today) },
    initialFocusedDate = today,
    initialMode = EpicCalendarMode.Days(1),
    initialScrollTime = LocalTime(8, 0),
)

val events = listOf(
    EpicTimelineEvent(
        event = TimelineEvent(
            start = LocalDateTime(today, LocalTime(9, 0)),
            endExclusive = LocalDateTime(today, LocalTime(10, 30)),
            isAllDay = false,
        ),
        item = EpicTimelineItem(
            title = "Deep work",
            subtitle = "Focus",
        ),
    ),
    EpicTimelineEvent(
        event = TimelineEvent(
            start = LocalDateTime(today, LocalTime(0, 0)),
            endExclusive = LocalDateTime(tomorrow, LocalTime(0, 0)),
            isAllDay = true,
        ),
        item = EpicTimelineItem(
            title = "Sprint day",
            subtitle = null,
        ),
    ),
)

EpicTimelinePager(
    state = timelineState,
    events = events,
    now = localDateTimeBySystem(timeZone),
)
```

Material 3 provides `EpicTimelineEvent(event, item)`, `EpicTimelineItem(title, subtitle)` and
default `EpicTimelineDefaults.EventContent` as a ready-made visual decision. For a custom event model
use `BaseTimelinePager` with your own data and `eventContent`:

```kotlin
data class TaskUiModel(
    val title: String,
    val project: String,
    val isOverdue: Boolean,
    val start: LocalDateTime,
    val endExclusive: LocalDateTime,
    val isAllDay: Boolean,
)

val tasksByEvent: Map<TimelineEvent, TaskUiModel> = tasks.associateBy { task ->
    TimelineEvent(
        start = task.start,
        endExclusive = task.endExclusive,
        isAllDay = task.isAllDay,
    )
}

BaseTimelinePager(
    state = timelineState,
    events = tasksByEvent.keys.toList(),
    eventKey = { event -> event },
    eventContent = { segment ->
        TaskTimelineCard(tasksByEvent.getValue(segment.event))
    },
    dayHeaderContent = { date -> MyDayHeader(date) },
    timeLabelContent = { time -> MyTimeLabel(time) },
)
```

Supported timeline modes are `Days(1)` … `Days(7)` and `Weeks(1)`:

```kotlin
timelineState.calendarState.mode = EpicCalendarMode.Days(1)   // day timeline
timelineState.calendarState.mode = EpicCalendarMode.Days(3)   // three-day timeline
timelineState.calendarState.mode = EpicCalendarMode.Weeks(1)  // week timeline
```

Timeline behavior:

- `start` is inclusive, `endExclusive` is exclusive
- all-day events must start and end at `00:00`; their date range is half-open
- timed events crossing midnight or the visible hour window are clipped with continuation flags
- overlapping events receive columns inside each overlap cluster
- all-day events are rendered in a separate sticky lane
- `now` controls the current-time indicator; pass a fixed value in previews/tests
- `scrollToTime` can move the shared vertical time position programmatically
- mode changes and two-finger pinch zoom animate between day, three-day and week views and focus
  the date under the gesture

The framework component is `BaseTimelinePager`. It defines layout, scrolling, event clipping and
overlap geometry, while `eventContent`, `dayHeaderContent` and `timeLabelContent` define all visible
content. Material 3 components are a ready-made layer on top of the same slots.

### Date picker setup (framework)

Selection state is independent from the pager. The framework has no date picker component:
`BaseDatePickerState` (selection behavior) and `BaseCalendarPager` (rendering) are composed together
explicitly.

```kotlin
val pickerState = rememberRangeDatePickerState()
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
val calendarState = rememberBaseCalendarState(
    timeZone = timeZone,
    initialFocusedDate = today,
)
val pagerState = rememberBaseCalendarPagerState(
    dateRange = remember {
        today.minus(100, DateTimeUnit.YEAR)..today.plus(100, DateTimeUnit.YEAR)
    },
    calendarState = calendarState,
)

BaseCalendarPager(
    dayContent = { cell ->
        // pickerState.selectionRanges.any { cell.date in it } -> your visuals
    },
    dayOfWeekContent = { /* ... */ },
    state = pagerState,
    ranges = BaseCalendarRanges(pickerState.selectionRanges, mySelectionColor),
    onDayClick = pickerState::toggleDateSelection,
)
```

### Material 3 module

The `epic-calendar-compose-material3` module contains ready-made `Epic*` components built on top
of the base framework. Defaults live in `...Defaults` objects, like in Material 3 itself:

```kotlin
// import epicarchitect.calendar.compose.material3.EpicCalendar
// just works: Material 3 typography, colors and selection colors
EpicCalendar(state = calendarState)

EpicCalendarPager(state = pagerState)

EpicTimelinePager(
    state = timelineState,
    events = events,
)

EpicDatePicker(
    state = pickerState,
    calendarState = pagerState,
)
```

Every parameter is overridable, for example selection colors:

```kotlin
EpicDatePicker(
    state = pickerState,
    calendarState = pagerState,
    selectionColors = EpicDatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary,
    ),
)
```

If you build your own component on the framework but want the Material 3 cell appearance, call the
defaults functions in your slots:

```kotlin
BaseCalendar(
    dayContent = { cell ->
        EpicCalendarDefaults.DayContent(cell)
    },
    dayOfWeekContent = { dayOfWeek ->
        EpicCalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
    state = calendarState,
)
```

### Date picker selection

Date picker has three selection state types:

- `SingleDatePickerState` — one selected date (`selectedDate`).
- `MultipleDatePickerState` — a set of dates (`selectedDates`) with an optional `maxSize`.
- `RangeDatePickerState` — a date range (`selectedStartDate` and `selectedEndDate`).

Choose the state type when creating the picker:

```kotlin
// import epicarchitect.calendar.compose.material3.EpicDatePicker
val pickerState = rememberSingleDatePickerState()
// or
// val pickerState = rememberMultipleDatePickerState(maxSize = 5)
// or
// val pickerState = rememberRangeDatePickerState()
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
val calendarState = rememberBaseCalendarState(
    timeZone = timeZone,
    initialFocusedDate = today,
)
val pagerState = rememberBaseCalendarPagerState(
    dateRange = remember { defaultEpicCalendarPagerDateRange(today) },
    calendarState = calendarState,
)

EpicDatePicker(
    state = pickerState,
    calendarState = pagerState,
)
```

Each state stores its own selection type and exposes `selectionRanges` for rendering. Selection can
be changed through `selectedDate` (single), `selectedDates` (multiple), or
`setSelection(startDate, endDate)` (range). `MultipleDatePickerState` with `maxSize = null` has no
limit; with a limit, it keeps the latest dates when the limit is reached. `RangeDatePickerState`
validates that `startDate <= endDate`. Changing the display does not reset selection.

### Selectable dates

Restrict which dates can be selected (for example, only future dates):

```kotlin
val pickerState = rememberSingleDatePickerState(
    initialSelectableDates = object : SelectableDates {
        override fun isSelectableDate(date: LocalDate): Boolean = date >= today
    },
)
EpicDatePicker(
    state = pickerState,
    calendarState = pagerState,
)
```

Non-selectable dates are rendered semi-transparent by the Material 3 defaults, and clicks on them
are ignored by the picker states.

### Draw ranges

Ranges are a parameter of the framework components (`BaseCalendar`, `BaseCalendarPager`) and
of the Material 3 components. A `BaseCalendarRanges` always contains both the date ranges and
their color. Pass `null` to show no ranges.

```Kotlin
val myRangeValues: List<ClosedRange<LocalDate>>
val myRangeColor: androidx.compose.ui.graphics.Color
val myRanges = BaseCalendarRanges(myRangeValues, myRangeColor)

// framework
BaseCalendar(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    state = calendarState,
    ranges = myRanges,
)

// material 3
// import epicarchitect.calendar.compose.material3.EpicCalendar
EpicCalendar(
    state = calendarState,
    ranges = myRanges,
)
```

Ranges are clipped to the visible month or to the displayed grid depending on
`displayOutsideDays`.

### History ranges example

A typical usage is showing completed dates as ranges of dates.

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
val calendarState = rememberBaseCalendarState(
    timeZone = timeZone,
    initialFocusedDate = today,
)
val pagerState = rememberBaseCalendarPagerState(
    dateRange = remember { defaultEpicCalendarPagerDateRange(today) },
    calendarState = calendarState,
)
val ranges: List<ClosedRange<LocalDate>> // completed dates
val highlightedDates: Set<LocalDate> // the same dates for day text styling

EpicCalendarPager(
    state = pagerState,
    ranges = BaseCalendarRanges(
        values = ranges,
        color = MaterialTheme.colorScheme.primaryContainer,
    ),
    dayContent = { cell ->
        Text(
            modifier = Modifier.alpha(if (cell.isInCurrentRange) 1f else 0.5f),
            text = cell.date.day.toString(),
            color = if (cell.date in highlightedDates) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    },
)
```

The month title can read `pagerState.currentRange.start.yearMonth`, and month navigation can call
`pagerState.scrollPages(-1)` / `pagerState.scrollPages(1)`.

### Global defaults

There are no implicit configuration sources: every calendar receives config as an explicit
parameter. To share defaults between screens, create one config at the top of your app and pass it
down.

```kotlin
val appConfig = rememberBaseCalendarConfig {
    copy(
        contentPadding = PaddingValues(horizontal = 16.dp),
        displayOutsideDays = false,
        dayShape = RoundedCornerShape(8.dp),
        rowsSpacerHeight = 2.dp,
    )
}

val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }

// framework
val calendarState = rememberBaseCalendarState(
    timeZone = timeZone,
    initialFocusedDate = today,
)
BaseCalendar(
    dayContent = ...,
    dayOfWeekContent = ...,
    state = calendarState,
    config = appConfig,
)

// material 3
EpicCalendarPager(
    state = rememberBaseCalendarPagerState(
        dateRange = remember { defaultEpicCalendarPagerDateRange(today) },
    ),
    config = appConfig,
)
EpicDatePicker(
    state = rememberSingleDatePickerState(),
    calendarState = rememberBaseCalendarPagerState(
        dateRange = remember { defaultEpicCalendarPagerDateRange(today) },
    ),
    config = appConfig,
)
```

### Changes in 2.0

The public API is date-based:

- `BaseMonthCalendar` and `EpicMonthCalendar` were replaced by `BaseCalendar` and `EpicCalendar`.
- `BaseMonthCalendarState` was replaced by `BaseCalendarState` with `focusedDate` and
  `firstDayOfWeek`.
- `BaseCalendarPagerState` uses `dateRange: ClosedRange<LocalDate>` and `scrollToDate` /
  `scrollPages`; `BaseCalendarPagerState.currentMonth` and month-specific helpers were removed.
- `BaseCalendarConfig` is passed to components and no longer stored in calendar or pager state.
  `displayDaysOfAdjacentMonths` became `displayOutsideDays`, and day fields lost the `OfMonth`
  suffix.
- `daysOfWeek` was replaced by `state.firstDayOfWeek`.
- `ranges` and `rangeColor` became one `ranges: BaseCalendarRanges?` parameter.
- `onDayOfWeekClick` was removed; make the `dayOfWeekContent` slot clickable when needed.
- `BaseDatePickerState` no longer owns a pager. Pass `calendarState` separately to `EpicDatePicker`.
- `BaseDatePickerState.SelectionMode` and `rememberBaseDatePickerState` were replaced by
  `SingleDatePickerState`, `MultipleDatePickerState` and `RangeDatePickerState` with
  `rememberSingleDatePickerState`, `rememberMultipleDatePickerState` and
  `rememberRangeDatePickerState`.
- `EpicMonthCalendarDefaults` was replaced by `EpicCalendarDefaults`.
- `defaultEpicCalendarPagerMonthRange()` was replaced by `defaultEpicCalendarPagerDateRange(today)`.
- `EpicCalendarMode` is public and `BaseCalendarState.mode` can switch between date-grid modes.
- The timeline engine lives in `compose-base` and adds `BaseTimelinePager` plus Material 3 `EpicTimelinePager`.

### On roadmap

- Timeline interactions: event click/drag, resize, creation and time-slot selection
- Recurrence and time-zone adapters on top of expanded timeline occurrences
- Continuous zoom between year / month / week / day views with desktop & web alternatives
  (wheel, keyboard, mode switcher)
- Agenda / schedule list view
- Canvas based year overview

### Samples

More examples can be found in the [shared sample module](sample/shared).

Platform-specific sample apps:

- [sample/android](sample/android) — Android application
- [sample/desktop](sample/desktop) — Desktop (JVM) application
- [sample/web](sample/web) — Web application (JS + WASM)
- [sample/ios](sample/ios) — iOS application
