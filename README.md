# Compose Calendar

Compose Multiplatform calendar library: date grid, timeline, selection and zoom.

### ATTENTION

This library is super experimental!

![compose-calendar](demo.gif)

### Features

- 100% design system agnostic framework — no Material dependency, no ready-made content.
  Works with Material 2, Material 3 or your custom design system
- Ready to use Material 3 components in a separate optional module
- One `Calendar` / `BaseCalendar` component for static, paged, selectable and timeline calendars
- Shared paged `BaseCalendarState` with `focusedDate`, `mode`, `firstDayOfWeek` and `dateRange`
- `BaseCalendarConfig.userScrollEnabled` to turn any calendar into a static page without changing its state
- Optional date selection layer with single / multiple / range selection modes, combinable with
  custom range layers and composable day content
- Timeline section under the date grid via the `rememberBaseCalendarTimeline` content slot, shown automatically when the current mode has at most 7 days
- `BaseCalendar.pageContent` slot receiving page data, with `BaseCalendarPageContent` that can be placed anywhere or replaced with custom page layout
- Data slots receive the page date range or page geometry: events and ranges are provided per composed page and never stored by the library
- Custom day content for badges and arbitrary cell content
- Timeline time selection with snapping and long-press drag
- Standard `kotlinx.datetime.LocalDate`, `LocalDateTime` and `ClosedRange<LocalDate>`
- Page geometry API and background drawing slot in base, ready-made Material 3 range layers, with unit tested grid, range, timeline and paging math

### Kotlin Multiplatform supported targets

- android
- ios
- jvm
- js
- wasmJs

### Modules

| Artifact | Description |
| --- | --- |
| `compose-calendar-base` | Base framework: date-grid page model, timeline engine + `Base*` Compose UI based only on `foundation`, no Material, no ready-made content |
| `compose-calendar-material3` | Ready to use Material 3 components, content and range layers |

Framework components are prefixed with `Base` and Material 3 components are unprefixed
(`Calendar`, `CalendarDefaults`, `TimelineDefaults`), so both artifacts can be used in the same
file without name collisions.

### Dependencies

The libraries are published on MavenCentral.

```Kotlin
dependencies {
    // base framework: calendar model + compose UI (foundation only)
    commonMainImplementation("io.github.epicarchitect:compose-calendar-base:2.0.0")

    // optional material3 components
    commonMainImplementation("io.github.epicarchitect:compose-calendar-material3:2.0.0")
}
```

### Calendar setup (framework)

`BaseCalendar` requires `dayContent`, `dayOfWeekContent` and `config` — the base framework renders
no default cells and carries no built-in visual defaults, so you are in full control. The calendar
displays pages over `state.dateRange` and always has a pager inside; `userScrollEnabled = false`
in the config renders a static page.

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val locale = LocalLocale.current
val today = remember { todayBySystem(timeZone) }
val dateRange = remember(today) {
    today.minus(100, DateTimeUnit.YEAR)..today.plus(100, DateTimeUnit.YEAR)
}
val state = rememberBaseCalendarState(
    dateRange = dateRange,
    timeZone = timeZone,
    initialFocusedDate = today,
    locale = locale,
)

BaseCalendar(
    dayContent = { cell ->
        // BaseDayCell with date / isInCurrentRange
        Text(
            modifier = Modifier.clickable { /* handle cell.date */ },
            text = cell.date.day.toString(),
        )
    },
    dayOfWeekContent = { dayOfWeek ->
        Text(text = dayOfWeek.localized(locale))
    },
    state = state,
    config = remember {
        BaseCalendarConfig(
            rowsSpacerHeight = 4.dp,
            dayOfWeekViewHeight = 40.dp,
            dayViewHeight = 40.dp,
            dayOfWeekShape = RoundedCornerShape(16.dp),
            dayShape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            displayOutsideDays = true,
            fixedSixWeekGrid = true,
            displayDaysOfWeek = true,
            userScrollEnabled = false,
            zoom = null,
        )
    },
)
```

Day cells fill their column width, so the calendar adapts to the available width. `fixedSixWeekGrid`
controls the number of rows (six rows when `true`, complete weeks when `false`), while
`displayOutsideDays` only controls whether days outside the current month are rendered. Hidden days
keep their grid slots, so row height and range geometry do not change.

`BaseCalendar` has no click handling of its own: add `Modifier.clickable` to your `dayContent` when
a cell should be interactive. Day content is always centered inside its cell by the base layout.

`BaseCalendarConfig` is an immutable calendar parameter: it carries page layout and visibility,
`userScrollEnabled` and the optional `zoom` transition. The base module provides no defaults;
every field of `BaseCalendarConfig` is passed explicitly, and every `BaseCalendar` receives an
explicit config. The Material 3 module offers `CalendarDefaults.config()` as a replaceable default
config:

```kotlin
val config = remember {
    CalendarDefaults.config(
        displayOutsideDays = false,
        userScrollEnabled = false,
    )
}
```

Keep the resulting config at the screen level and pass it to the calendar components that should
share the same appearance and behavior.

### State

The calendar has one paged state:

- `BaseCalendarState` owns `focusedDate`, `firstDayOfWeek`, `mode`, `dateRange`, the pager and page mapping;
- `BaseDatePickerState` is an independent selection contract with three implementations:
  `SingleDatePickerState`, `MultipleDatePickerState` and `RangeDatePickerState`.

States expose snapshot-backed properties, so they react to changes; create the calendar state with
`rememberBaseCalendarState` in previews or tests. `dateRange` follows the passed parameter (the
focused date is coerced into it), while `initialFocusedDate`, `firstDayOfWeek` and `initialMode` are
initial values; later changes are made through state properties. `focusedDate` must be inside
`dateRange`.

```kotlin
val state = rememberBaseCalendarState(
    dateRange = previewDateRange,
    initialFocusedDate = previewFocusedDate,
)
```

Date-grid mode is public state and can be changed dynamically:

```kotlin
state.mode = CalendarMode.Month
state.mode = CalendarMode.Weeks(2)
state.mode = CalendarMode.Weeks(1)
state.mode = CalendarMode.Days(3)
state.mode = CalendarMode.Days(1)
```

The timeline is shown only when the current mode has at most 7 days: `Days(1..7)` and `Weeks(1)`.
In `Month` and `Weeks(2..6)` the timeline section is simply hidden. `Days` accepts 1..7 days in a row,
`Weeks` accepts 1..6 weeks per page.

`config.userScrollEnabled = false` disables user gestures but keeps the same state: programmatic
changes of `focusedDate` and `scrollToDate` still navigate between pages.

Mode changes animate with a zoom-style transition. The animation is opt-in: pass an explicit
`BaseCalendarZoom` in `BaseCalendarConfig.zoom`; when `zoom` is omitted (`null`), mode changes
switch without animation. Material 3 `CalendarDefaults.zoom(...)` provides the default ladder
`Month`, `Weeks(2)`, `Weeks(1)`, `Days(3)`, `Days(1)` with default animation settings; base users
can construct `BaseCalendarZoom` directly.

```kotlin
val zoom = remember {
    CalendarDefaults.zoom(
        modes = listOf(
            CalendarMode.Month,
            CalendarMode.Weeks(1),
            CalendarMode.Days(3),
            CalendarMode.Days(1),
        ),
        zoomInTransition = fadeIn(tween(300)) + scaleIn(
            animationSpec = tween(300),
            initialScale = 0.9f,
        ) togetherWith fadeOut(tween(200)),
    )
}

val config = remember(zoom) {
    CalendarDefaults.config(zoom = zoom)
}
Calendar(
    state = state,
    config = config,
)
```

`modes` defines the zoom ladder. The mode transition is supplied as two complete
`ContentTransform`s: `zoomInTransition` when moving to a more detailed mode and `zoomOutTransition`
when moving to a coarser one. Build them from Compose enter/exit transitions such as `fadeIn`,
`scaleIn` and `slideIn`; animation spec, easing, transform origin and direction are all part of
those transitions. `CalendarDefaults.zoom(...)` provides defaults that fade and scale around
`TransformOrigin.Center`; base users construct `BaseCalendarZoom(modes, zoomInTransition,
zoomOutTransition)` directly. Drive the current mode through `state.mode` and render a switcher from
`zoom.modes` in your own UI; the sample app provides
[`CalendarZoomSwitcher`](sample/shared/src/commonMain/kotlin/io/github/epicarchitect/calendar/compose/sample/CalendarZoomSwitcher.kt)
as an example.

Navigation is available through suspend functions:

```kotlin
scope.launch {
    state.scrollPages(1)
    state.scrollPages(-12)
    state.scrollToDate(targetDate)
}
```

`scrollToDate` only navigates when the date belongs to `dateRange`. Changing `state.focusedDate`
also scrolls the pager to the page containing the new date: with animation when
`config.userScrollEnabled = true`, or without animation when `config.userScrollEnabled = false`.
`scrollToDate` and `scrollPages` return `true` when the scroll completes and `false` when the date
is out of range or the animation is interrupted by user input; an interrupted programmatic scroll
keeps `focusedDate` consistent with the settled page.

The visible month title can read `state.currentRange.start.yearMonth`.

### Custom day cells

Day content receives a `BaseDayCell` with `date` and `isInCurrentRange`; the framework does not
know the current date. Compare `cell.date` with your own `today` when you need a today marker.
The base layout centers the content, and click handling belongs to the slot via `Modifier.clickable`:

```kotlin
val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }

BaseCalendar(
    dayContent = { cell ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val isToday = cell.date == today
            Text(
                modifier = Modifier.alpha(if (cell.isInCurrentRange) 1f else 0.5f),
                text = cell.date.day.toString(),
                style = if (isToday) MaterialTheme.typography.titleMedium
                else MaterialTheme.typography.bodyMedium,
            )

            if (isToday) {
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
    config = CalendarDefaults.config(),
)
```

### Draw ranges

Ranges are presentation details, so the base framework carries no range colors, shapes, insets or
range geometry. `BaseCalendar` provides a `backgroundContent` slot that receives
`BaseCalendarPageGeometry` once per composed page, so you can draw anything behind the day grid.
Geometry coordinates already include `config.contentPadding`, the day-of-week header and
`rowsSpacerHeight`, and respect `LayoutDirection`:

```kotlin
val rangeColor = MaterialTheme.colorScheme.primaryContainer

BaseCalendar(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    state = state,
    config = CalendarDefaults.config(),
    backgroundContent = { geometry ->
        Canvas(modifier = Modifier.matchParentSize()) {
            val visibleDates = geometry.dates.filter { date ->
                geometry.displayOutsideDays || date in geometry.currentRange
            }
            for (range in myRangesFor(geometry.pageDateRange)) {
                for (date in visibleDates) {
                    if (date < range.start || date > range.endInclusive) continue
                    val rect = requireNotNull(geometry.cellRect(date))
                    drawRect(color = rangeColor, topLeft = rect.topLeft, size = rect.size)
                }
            }
        }
    },
)
```

`geometry.cellRect(date)` returns a single day cell rectangle in page coordinates when you need
custom backgrounds aligned to the grid; `geometry.dates`, `geometry.pageDateRange`,
`geometry.currentRange`, `geometry.columnCount`, `geometry.itemSize`, `geometry.rowsSpacerHeight`,
`geometry.layoutDirection` and `geometry.displayOutsideDays` describe the page. `backgroundContent`
is called during composition, not on every draw frame, and defaults to `null` (no background
drawing).

Material 3 owns calendar range layers: `CalendarRanges` describes layers, and
`CalendarDefaults.RangeLayers` computes range rectangles, start/end outlines and clipping from
`BaseCalendarPageGeometry` and draws them. `Calendar` accepts a `ranges` provider returning
`CalendarRanges` layers with `values`, `color`, optional `shape` (the outline for start/end caps,
defaults to `config.dayShape`) and `inset` (padding from cell edges, clamped to 1px). Layers are drawn
in list order, and the date picker selection is appended after them:

```kotlin
val rangeColor = MaterialTheme.colorScheme.primaryContainer
val holidayColor = MaterialTheme.colorScheme.tertiaryContainer

Calendar(
    state = state,
    config = config,
    ranges = { dateRange ->
        listOf(
            CalendarRanges(
                values = myRangesFor(dateRange),
                color = rangeColor,
                shape = RoundedCornerShape(12.dp),
                inset = 2.dp,
            ),
            CalendarRanges(
                values = holidaysFor(dateRange),
                color = holidayColor,
            ),
        )
    },
)
```

Return an empty list for no ranges. The provider is called only for pages composed by the pager;
ranges overlapping the page are clipped to the visible page area (respecting `displayOutsideDays`)
by `CalendarDefaults.RangeLayers`, including continuations across page boundaries.
`CalendarDefaults.RangeLayers` is the default Material 3 renderer; call it from a custom
`backgroundContent` to combine the Material 3 range style with extra drawing:

```kotlin
BaseCalendar(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    state = state,
    config = config,
    backgroundContent = { geometry ->
        CalendarDefaults.RangeLayers(
            ranges = listOf(
                CalendarRanges(
                    values = myRangesFor(geometry.pageDateRange),
                    color = rangeColor,
                ),
            ),
            geometry = geometry,
            defaultShape = config.dayShape,
            modifier = Modifier.matchParentSize(),
        )
    },
)
```

### Timeline setup

Timeline is part of `compose-calendar-base`. It shares the same paged `BaseCalendarState` and is
placed under the date grid through the `BaseCalendar.pageContent` slot with the content returned by
`rememberBaseCalendarTimeline`; Material 3 `Calendar` does this internally whenever `state.mode` supports it.
`pageContent` receives a `BaseCalendarPageScope` (`dates`, `currentRange`, `dateRange`, `mode`,
`config`, content slots), and the default slot calls `BaseCalendarPageContent(page)`. To customize
the page, pass your own `pageContent` and place `BaseCalendarPageContent(page)` wherever you need,
adding other content around it. Material 3 `Calendar` exposes the same `pageContent` slot; its
default calls `CalendarDefaults.PageContent(page, ..., timelineContent = timelineContent)`, which
invokes the timeline content slot with the current-time parameters or renders `BaseCalendarPageContent`
without a timeline.
Events are provided per page date range, so the app decides how to load, cache or preload them.
Recurrence, external calendars and time-zone conversion stay outside the library.

`TimelineEvent` contains only time geometry. Each `TimelineEventItem` adds a key and a composable
content slot, and is rendered with the segment the layout engine calculates:

```kotlin
val timeSelection = rememberBaseTimeSelectionState(snapMinutes = 15)
val initialScrollTime = LocalTime(hour = 8, minute = 0)
val timelineState = rememberBaseCalendarTimelineState(
    config = timelineConfig,
    initialScrollTime = initialScrollTime,
)
val timelineContent = rememberBaseCalendarTimeline(
    events = { dateRange ->
        tasks.filter { task ->
            task.event.start.date <= dateRange.endInclusive &&
                task.event.endExclusive.date > dateRange.start
        }.map { task ->
            TimelineEventItem(
                event = task.event,
                key = task.id,
                content = { segment ->
                    TimelineTaskCard(task, segment)
                },
            )
        }
    },
    timeLabelContent = { time -> MyTimeLabel(time) },
    config = timelineConfig,
    initialScrollTime = initialScrollTime,
    timeSelection = timeSelection,
    state = timelineState,
    selectionContent = { span -> MyTimeSelection(span) },
)

BaseCalendar(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    state = state,
    config = calendarConfig,
    pageContent = { page ->
        timelineContent(
            page = page,
            contentPadding = calendarConfig.contentPadding,
            dayOverlay = null,
        )
    },
)
```

In the base layer `config` and `initialScrollTime` are required, and selection is rendered through
the `selectionContent` slot. The base timeline is a skeleton that knows only timed geometry: pass a
`backgroundContent` slot (a `BoxScope` lambda receiving the timeline config and page dates, drawn
behind selection and events) to draw grid lines, a gradient or any custom background, and a generic
`layoutContent` slot, which receives a
`TimelineLayoutScope` with the page `dates`, `dateRange`, the timeline `config` and the
`timedContent` lambda; the slot decides what to place around the timed grid (for
example, an all-day lane above or below it, or any other content) or may just call
`scope.timedContent()`. Base default `layoutContent` calls `scope.timedContent()`.

All-day events are a Material 3 feature separate from timed events: `CalendarTimelineEvent` carries
time geometry in a base `TimelineEvent` (`start` / `endExclusive`) together with `key`, `title` and
`subtitle`, while `AllDayEvent` stores only a half-open date range
`[startDate, endDateExclusive)` with `endDateExclusive > startDate` and has no time fields.
`TimelineDefaults.AllDayLaneContent` renders the all-day lane from the page `dates`, `dateRange`
and all-day events. Material 3 `rememberCalendarTimeline` supplies defaults from
`TimelineDefaults.config()`, starts at `08:00`, renders selection with
`TimelineDefaults.SelectionContent`, supplies `TimelineDefaults.GridContent` for the grid,
and exposes two independent slots: `eventContent` for `CalendarTimelineEvent` and `allDayEventContent`
for `AllDayEvent`, both receiving the event and the day date. It accepts providers `events`
(timed) and `allDayEvents` (all-day), and inside Material 3 turns timed events into the base
timeline. `layoutContent` has the base `TimelineLayoutContent` type and receives a
`TimelineLayoutScope` with the page `dates`, `dateRange`, `config` and `timedContent`. The default
draws `TimelineDefaults.AllDayLaneContent` for `AllDayEvent`s of the active page date range
(`dates` ∩ `dateRange`) above `scope.timedContent()`. If there are no all-day events for visible
dates, `AllDayLaneContent` draws nothing — no lane and no divider; to hide the lane, return no
all-day events from `allDayEvents`. Pass your own `layoutContent` to place
`TimelineDefaults.AllDayLaneContent` anywhere, call only `scope.timedContent()`, or replace it
with custom content; `selectionColor` / `selectionShape` control selection appearance.

```kotlin
val timeline = rememberCalendarTimeline(
    events = { dateRange ->
        listOf(
            CalendarTimelineEvent(
                event = TimelineEvent(start = startsAt, endExclusive = endsAt),
                key = "meeting",
                title = "Meeting",
            ),
        )
    },
    allDayEvents = { dateRange ->
        listOf(
            AllDayEvent(
                startDate = LocalDate(2026, 3, 10),
                endDateExclusive = LocalDate(2026, 3, 12),
                key = "conference",
                title = "Conference",
            ),
        )
    },
    eventContent = { item, date -> MyTimedEvent(item, date) },
    allDayEventContent = { item, date -> MyAllDayEvent(item, date) },
    layoutContent = { scope ->
        Column {
            scope.timedContent()
            TimelineDefaults.AllDayLaneContent(
                dates = scope.dates,
                dateRange = scope.dateRange,
                events = allDayEvents(scope.dateRange),
                config = scope.config,
            )
        }
    },
)
```

The `events` and `allDayEvents` lambdas are invoked only for pages currently composed by the pager,
so adjacent pages work as a natural prefetch window. The library does not make requests or keep a
long-term cache. When a page changes or mode changes, the lambdas are called again with the new page
range. Event keys must be unique within a page; otherwise the timeline fails with
`IllegalArgumentException`.

Timeline behavior:

- `start` is inclusive, `endExclusive` is exclusive
- `TimelineEvent` in base contains only `start` and `endExclusive`; `TimelineDayLayout` contains only
  timed segments for a date
- events crossing midnight or the visible hour window are clipped with continuation flags
- overlapping events receive columns inside each overlap cluster
- the base timeline does not draw grid lines or extra chrome: pass a `backgroundContent` slot to draw
  grid lines or any custom background (`TimelineDefaults.GridContent` is the Material 3 default)
  and a generic `layoutContent` slot receiving a `TimelineLayoutScope` (`dates`, `dateRange`,
  `config`, `timedContent`) to wrap the timed grid with any additional content;
  base default `layoutContent` just calls `scope.timedContent()`
- all-day is a Material 3 feature separate from timed events: `CalendarTimelineEvent` carries time
  geometry in `TimelineEvent` (`start` / `endExclusive`) with `key`, `title`, `subtitle`, and
  `AllDayEvent` stores only dates as a half-open range `[startDate, endDateExclusive)` with
  `endDateExclusive > startDate` and has no time fields. Material 3 receives timed events from
  `events` and all-day events from `allDayEvents`; only timed events are passed to the base timeline.
  Material 3 `rememberCalendarTimeline` uses `TimelineDefaults.GridContent` for the grid,
  exposes `eventContent` for timed events and `allDayEventContent` for all-day events (each receiving
  the event and the day date), and uses the base `TimelineLayoutContent` type; its default layout
  draws `TimelineDefaults.AllDayLaneContent` for the active page date range above
  `scope.timedContent()`.
  `AllDayLaneContent(dates, dateRange, events: List<AllDayEvent>, ...)`
  lays out all-day events covering each date (`date >= startDate && date < endDateExclusive`),
  sorted by `startDate`, rendering one row per maximum number of all-day events per date (at least
  one row), with an `eventContent` slot receiving the `AllDayEvent` and date, plus `eventHeight`,
  `eventShape` and divider parameters; if no all-day events cover visible dates, it draws nothing (no
  lane and no divider). To hide the all-day lane, return no all-day events from `allDayEvents`; pass a
  custom `layoutContent` to change its position or replace it with your own content, or pass
  `{ scope -> scope.timedContent() }` to show only the timed grid. `BaseTimelineConfig` contains only
  timed-grid parameters: all-day lane height and shape are parameters of
  `TimelineDefaults.AllDayLaneContent`
- the base calendar and timeline do not know the current date or time; pass `dayOverlay` to `timelineContent` if you need an app-drawn current-time line; Material 3 `Calendar` renders its own current-time indicator from its `now`
- time selection is drawn by the `selectionContent` slot passed to `rememberBaseCalendarTimeline`, behind timed events; `TimelineDefaults.SelectionContent` is the Material 3 default
- `initialScrollTime` sets the vertical time position when the timeline is created; later changes to it do not move the scroll
- `timelineState.scrollTime` (from `rememberBaseCalendarTimelineState(config, initialScrollTime)`) reads the logical top time and moves the scroll when assigned; changing the visible hour window or row height keeps that time
- each composed timeline page owns its vertical scroll state, so pages and zoom sides stay aligned by the logical time position
- mode changes animate between day, three-day and week views when zoom is configured
- the timeline section is hidden for `Month` and `Weeks(2..6)`
- dynamic data can be read inside slots; in Material 3 `Calendar`, `now` is used for today highlighting and the current-time indicator, so ticking it does not recompose the base timeline event layout

### Frequent updates

Fast-changing data is read inside the slots that render it, so ticking state does not recompose the whole calendar:

- badges: read the ticking state inside `dayContent`;
- ranges: read them inside the `ranges` provider lambda (Material 3) or the `backgroundContent` slot (base);
- events: read it inside the `events` provider lambda;
- current time: pass `now` to Material 3 `Calendar` (or omit it to use `rememberLocalDateTime()`), or provide your own `dayOverlay` to `timelineContent` in the base layer.

`BaseCalendar` never reads the clock. In Material 3 `Calendar`, `now` drives today highlighting and the timeline current-time indicator; read other ticking state inside the slot lambda instead of at the screen level to avoid unnecessary recompositions.

### Timeline time selection

Time selection is part of the timeline feature and lives next to events:

```kotlin
val timeSelection = rememberBaseTimeSelectionState(snapMinutes = 15)
// Material 3 default: 15-minute snap
val timeSelection = rememberTimeSelectionState()
```

Use `timeSelection.setSelection(start, endExclusive)` / `timeSelection.clear()` to control it, or
use long-press drag on the timeline to select a range. The timeline computes per-day
`TimeSelectionSpan(startMinute, endMinute)` values and renders them through the
`selectionContent` slot passed to `rememberBaseCalendarTimeline`, so the framework carries no
selection colors or shapes. Material 3 `rememberCalendarTimeline` supplies a default
`TimelineDefaults.SelectionContent` and exposes `selectionColor` / `selectionShape` parameters
for it.
`rememberBaseTimeSelectionState` saves the selection and `snapMinutes` across configuration changes;
in the base layer `snapMinutes` is required, and a saved state with an invalid `snapMinutes` is
rejected and recreated from the current parameters. `snapMinutes` must fit the visible timeline
window (`endHour - startHour` hours). The state validates that `endExclusive` is after `start`; the
timeline clips selection dates to the calendar `dateRange` when drawing.

### Material 3 module

The `compose-calendar-material3` module contains one ready-made `Calendar` built on top of
the base framework. Defaults live in `...Defaults` objects, like in Material 3 itself:
`CalendarDefaults` provides `config(...)`, `zoom(...)`, `dateRange(today)`, `dayContent(...)`
and day/day-of-week content; `TimelineDefaults` provides timeline `config(...)`, grid content,
all-day lane content (including divider), event/time labels, selection content and the current-time
indicator; `CalendarTimelineEvent` and `AllDayEvent` model timed and all-day events of the Material 3
timeline. Timeline defaults are theme-derived: `currentTimeColor()` uses
`MaterialTheme.colorScheme.error`; `EventContent` and `AllDayEventContent` accept `title` and
`subtitle` slots with defaults in `EventTitle` and `EventSubtitle`, and `TimeLabelContent` accepts a
`formatter`. Default functions accept overridable parameters, and returned configs can also be
customized with `copy(...)`:

```kotlin
// import io.github.epicarchitect.calendar.compose.material3.Calendar
Calendar(state = state)

Calendar(
    state = state,
    config = remember { CalendarDefaults.config(userScrollEnabled = false) },
)

Calendar(
    state = state,
    selection = pickerState,
)

Calendar(
    state = state,
    timelineContent = rememberCalendarTimeline(
        events = { dateRange -> eventsFor(dateRange) },
    ),
)
```

Every parameter is overridable, for example selection colors:

```kotlin
Calendar(
    state = state,
    selection = pickerState,
    selectionColors = SelectionDefaults.colors(
        containerColor = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary,
    ),
)
```

`CalendarDefaults.dateRange(today)` provides a range spanning 100 years before and after today:

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val now = remember { localDateTimeBySystem(timeZone) }
val today = now.date
Calendar(
    now = now,
    state = rememberBaseCalendarState(
        dateRange = remember(today) { CalendarDefaults.dateRange(today) },
        initialFocusedDate = today,
    ),
)
```

`Calendar` has no separate click callback. The default `dayContent` calls
`CalendarDefaults.DayContent` per cell with `selection = selection` and toggles the picker when it
is set. To add your own click, pass a `dayContent` that calls
`CalendarDefaults.DayContent(cell = cell, selection = selection, onClick = { date -> ... })`, or
build custom day content. `CalendarDefaults.DayContent` accepts optional `selection`, `today`,
`dateRange` and `onClick`; it toggles the picker when `selection` is set and then calls `onClick`.
Use `selection = null` when no picker is used. `SelectionDefaults.DayContent` is the lower-level
selection renderer with a per-cell `onClick`; both cell renderers make the whole cell clickable with
`Modifier.fillMaxSize().clickable`.

`now` is a Material 3 `Calendar` parameter used for today highlighting and the timeline
current-time indicator. When it is omitted, `rememberLocalDateTime()` updates at minute boundaries.
Use `showCurrentTime = false` to hide the timeline current-time indicator, and the base
`BaseCalendar` / `BaseCalendarTimeline` remain time-agnostic (`BaseDayCell` has no `isToday`; pass
your own `today` to custom day content).

If you build your own component on the framework but want the Material 3 cell appearance, call the
defaults functions in your slots:

```kotlin
val today = remember { todayBySystem(TimeZoneContext.System.currentTimeZone()) }

BaseCalendar(
    dayContent = { cell ->
        CalendarDefaults.DayContent(
            cell = cell,
            today = today,
            onClick = { /* handle click */ },
        )
    },
    dayOfWeekContent = { dayOfWeek ->
        CalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
    state = state,
    config = CalendarDefaults.config(),
)
```

### Date picker selection

Date selection is an optional layer of `Calendar` backed by a separate state contract:

- `SingleDatePickerState` — one selected date (`selectedDate`).
- `MultipleDatePickerState` — a set of dates (`selectedDates`) with an optional `maxSize`.
- `RangeDatePickerState` — a date range (`selectedStartDate` and `selectedEndDate`).

Choose the state type when creating the picker. Pass the same `dateRange` to the picker state and
the calendar state so clicks, programmatic setters and validation use the same bounds:

```kotlin
val timeZone = TimeZoneContext.System.currentTimeZone()
val today = remember { todayBySystem(timeZone) }
val dateRange = remember(today) { CalendarDefaults.dateRange(today) }

val pickerState = rememberSingleDatePickerState(dateRange = dateRange)
// or
// val pickerState = rememberMultipleDatePickerState(maxSize = 5, dateRange = dateRange)
// or
// val pickerState = rememberRangeDatePickerState(dateRange = dateRange)

val state = rememberBaseCalendarState(
    dateRange = dateRange,
    initialFocusedDate = today,
)

Calendar(
    state = state,
    selection = pickerState,
)
```

Each state stores its own selection type, exposes `selectionRanges` for rendering, and provides
`isDateSelected(date)` for per-cell checks. Selection can be changed through `selectedDate`
(single), `selectedDates` (multiple), or `setSelection(startDate, endDate)` (range). `MultipleDatePickerState` with `maxSize = null` has no
limit; with a limit, it keeps the latest dates when the limit is reached. Programmatic
`selectedDates` are validated before the limit is applied: every date in the list must be in
`dateRange`, selectable, unique and sorted, otherwise `IllegalArgumentException` is thrown and the
selection stays unchanged; only a valid list longer than `maxSize` is trimmed to its latest dates.
`RangeDatePickerState` validates that `startDate <= endDate`. A single-day selection — either
start-only (`selectedEndDate == null`) or `startDate == endDate` — is cleared by clicking its day.
Clicking an endpoint of a multi-day range collapses it to a start-only selection of the other
endpoint, and clicking another date starts a new selection. Programmatic values are validated the
same way as clicks: dates must be in `dateRange` and selectable, `selectedDates` must be unique and
sorted, otherwise `IllegalArgumentException` is thrown and the selection stays unchanged. Changing
`dateRange` or `selectableDates` revalidates the current selection and drops dates that are no
longer valid. `remember*DatePickerState` updates the state's `dateRange` when the `dateRange`
parameter changes, so pass the same `dateRange` value to the picker and calendar states and both
follow updates together; `pickerState.dateRange` can also be updated directly. `initialSelectableDates`
remains an initial value: update `selectableDates` on the state to change selectability later.
Restored `remember*DatePickerState` selections are filtered the same way instead of throwing.
Changing the display does not reset selection. If a picker state is used without `dateRange`,
programmatic selection is not bounded by the calendar range; pass the calendar's `dateRange` when
strict bounds are required.

For the framework, selection is composed explicitly with `BaseCalendar`: draw
`pickerState.selectionRanges` in `backgroundContent` using `geometry.cellRect(date)` for each date
of a range and handle clicks in `dayContent` with `Modifier.clickable` calling
`pickerState.toggleDateSelection(cell.date)`; the base calendar has no click handling of its own.

### Selectable dates

Restrict which dates can be selected (for example, only future dates):

```kotlin
val pickerState = rememberSingleDatePickerState(
    dateRange = dateRange,
    initialSelectableDates = object : SelectableDates {
        override fun isSelectableDate(date: LocalDate): Boolean = date >= today
    },
)
Calendar(
    state = state,
    selection = pickerState,
)
```

Non-selectable dates are rendered semi-transparent by the Material 3 defaults, and clicks on them
are ignored by the picker states. Dates outside the picker's `dateRange` are treated the same way:
`isDateSelectable` combines the range and the predicate, and day content renders such dates as
unavailable. Programmatic selection setters reject non-selectable dates and dates outside
`dateRange` with `IllegalArgumentException`. Updating `pickerState.selectableDates` or
`pickerState.dateRange` revalidates the selection and removes dates that are no longer valid;
clicking an already selected date still deselects it.

### Custom ranges and day clicks

Custom highlights and day clicks are independent, so they work with or without a picker state.
Clicks live in `dayContent`: call `CalendarDefaults.DayContent(...)` inside it or use a custom slot.
When you pass a picker `selection`, pass it and `selectionColors` to `DayContent` too so selection
rendering and toggling stay enabled. The `ranges` provider returns `CalendarRanges` layers drawn in list order; a picker
selection is appended after them:

```kotlin
val rangeColor = MaterialTheme.colorScheme.primaryContainer
val holidayColor = MaterialTheme.colorScheme.tertiaryContainer

Calendar(
    state = state,
    dayContent = { cell ->
        CalendarDefaults.DayContent(
            cell = cell,
            selection = null,
            onClick = { date ->
                // handle a day click
            },
        )
    },
    ranges = { dateRange ->
        listOf(
            CalendarRanges(
                values = myRangesFor(dateRange),
                color = rangeColor,
            ),
            CalendarRanges(
                values = holidaysFor(dateRange),
                color = holidayColor,
            ),
        )
    },
)
```

`CalendarDefaults.DayContent(selection = pickerState, onClick = ...)` toggles the picker
selection and then calls `onClick`.

### Global defaults

There are no implicit configuration sources: every base calendar receives config as an explicit
parameter. Material 3 provides replaceable defaults in `CalendarDefaults` and
`TimelineDefaults`. To share defaults between screens, create one config at the top of your app
and pass it down.

```kotlin
val appConfig = remember {
    CalendarDefaults.config(
        contentPadding = PaddingValues(horizontal = 16.dp),
        displayOutsideDays = false,
        dayShape = RoundedCornerShape(8.dp),
        rowsSpacerHeight = 2.dp,
    )
}

Calendar(
    state = state,
    config = appConfig,
)
```

### Changes in 2.0

The library was renamed from `epic-calendar` to `compose-calendar`: artifacts are now
`compose-calendar-base` and `compose-calendar-material3`, packages moved to
`io.github.epicarchitect.calendar.compose.*`, `EpicCalendarMode` became `CalendarMode`, and the `Epic`
prefix was removed from the Material 3 API (`EpicCalendar` → `Calendar`,
`EpicCalendarDefaults` → `CalendarDefaults`, `EpicTimelineEvent` → `CalendarTimelineEvent`, etc.).
The `CalendarZoom` and `CalendarTimeline` aliases were removed in favor of `BaseCalendarZoom` and
`BaseCalendarTimeline`, and `TimelineSelectionSpan` / `TimelineSelectionContent` became
`TimeSelectionSpan` / `TimeSelectionContent`. `CalendarZoomSwitcher`,
`CalendarZoomSwitcherColors` and `CalendarZoomSwitcherDefaults` were removed from the Material 3
module; the sample app contains its own switcher as an example.

The public API is date-based and has one calendar component per layer:

- `EpicCalendarPager`, `EpicDatePicker` and `EpicTimelinePager` were replaced by a single `Calendar`
  with `userScrollEnabled`, `selection` and `timelineContent` features.
- `EpicCalendarSelection` was removed: pass a `BaseDatePickerState` directly as `selection`,
  customize picker colors with `selectionColors`, and pass custom highlights through `ranges`.
  Clicks live in `dayContent`; use `CalendarDefaults.DayContent(selection = ..., onClick = ...)`
  for the default cells with a click handler.
- `BaseCalendarPager` and `BaseTimelinePager` were replaced by `BaseCalendar` over the shared paged
  `BaseCalendarState`.
- `BaseCalendarPagerState` was merged into `BaseCalendarState`; `BaseTimelineState` was replaced by
  `BaseCalendarTimelineState` (`rememberBaseCalendarTimelineState`) and the `rememberBaseCalendarTimeline`
  content slot.
- Timeline events are provided per page date range through lambdas. Material 3 calendar ranges
  return a list of `CalendarRanges` layers (color, optional shape and inset) through the `ranges`
  provider; base `BaseCalendar` exposes a `backgroundContent` slot with `BaseCalendarPageGeometry`
  instead of range styling, so base users draw ranges or arbitrary backgrounds themselves.
- `EpicDatePickerDefaults` was replaced by `SelectionDefaults`.
- `defaultEpicCalendarPagerDateRange` was replaced by `CalendarDefaults.dateRange`.
- Base visuals are explicit: `defaultBaseCalendarConfig`, `defaultBaseTimelineConfig` and
  `defaultBaseCalendarZoom` were replaced by replaceable Material 3 defaults
  `CalendarDefaults.config`, `CalendarDefaults.zoom` and `TimelineDefaults.config`.
  Base day cells have no click handling, and base timeline selection is rendered through the
  `selectionContent` slot instead of a color parameter.
- Time selection is available through `BaseTimeSelectionState`, `rememberBaseTimeSelectionState`
  (with required `snapMinutes`) and Material 3 `rememberTimeSelectionState`.
- Zoom is opt-in and configured through `BaseCalendarConfig.zoom` with `BaseCalendarZoom`
  (mode ladder and transition animation); `state.mode` drives the current mode, and the sample app
  shows a switcher built from `zoom.modes`.

### On roadmap

- Event click/drag, resize and creation interactions
- Recurrence and time-zone adapters on top of timeline event data
- Continuous zoom between year / month / week / day views with desktop & web alternatives
  (wheel, keyboard)
- Agenda / schedule list view
- Canvas based year overview

### Samples

More examples can be found in the [shared sample module](sample/shared).

Platform-specific sample apps:

- [sample/android](sample/android) — Android application
- [sample/desktop](sample/desktop) — Desktop (JVM) application
- [sample/web](sample/web) — Web application (JS + WASM)
- [sample/ios](sample/ios) — iOS application
