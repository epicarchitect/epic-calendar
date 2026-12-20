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
- Selectable dates support (`SelectableDates`)
- Date ranges as a simple parameter (`ranges`, `rangeColor`)
- Date picker with single / multiple / range selection modes
- Any first day of week (detected from the system locale on Android, JVM, iOS; from `Intl.Locale` on JS; Monday-first default on WasmJs)
- Optimized hot paths: cached range drawing, no per-frame allocations during scrolling, unit tested date and grid math

### Kotlin Multiplatform supported targets

- android
- ios
- jvm
- js
- wasmJs

### Modules

| Artifact | Description |
| --- | --- |
| `epic-calendar-compose-base` | Base framework: date / grid / ranges model + `Base*` Compose UI based only on `foundation`, no Material, no ready-made content |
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

### Month calendar setup (framework)

`BaseMonthCalendar` requires `dayContent` and `dayOfWeekContent` — the framework renders no
default cells itself, so you are in full control:

```kotlin
BaseMonthCalendar(
    dayContent = { cell ->
        // BaseDayCell with date / isInCurrentMonth / isToday
        Text(text = cell.date.day.toString())
    },
    dayOfWeekContent = { dayOfWeek ->
        Text(text = dayOfWeek.localizedBySystem())
    },
    state = rememberBaseMonthCalendarState(
        config = rememberBaseMonthCalendarConfig(
            rowsSpacerHeight = 4.dp,
            dayOfWeekViewHeight = 40.dp,
            dayOfMonthViewHeight = 40.dp,
            columnWidth = 40.dp,
            dayOfWeekShape = RoundedCornerShape(16.dp),
            dayOfMonthShape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            displayDaysOfAdjacentMonths = true,
            displayDaysOfWeek = true
        )
    )
)
```

`rememberBaseMonthCalendarConfig` supports a `base` parameter, so you can build one base config
and derive another one from it.

`ImmutableBaseMonthCalendarConfig` is a data class, so dynamic changes are expressed by deriving a
new config with `copy()` and passing it down. If you need an observable config (for example for a
settings screen), implement the `BaseMonthCalendarConfig` interface and back its properties with
Compose state — the sample app does exactly that with `MutableMonthCalendarConfig`. To change the
state dynamically, mutate it: `state.currentMonth = ...`, `state.today = ...`.

### State

Each component has a single concrete state class (no interfaces): `BaseMonthCalendarState`,
`BaseCalendarPagerState`, `BaseDatePickerState`. All of them expose `var` properties backed by
Compose snapshot state, so they react to changes and can be created directly in previews or tests.

The `remember*State` functions keep their state instance across recompositions. New values of
`selectedDates`, `selectionMode` and `selectableDates` are applied to the existing state instead of
recreating it, so the user selection is never lost.

### Custom day cells

Day content receives a `BaseDayCell` with `date`, `isInCurrentMonth` and `isToday`:

```kotlin
BaseMonthCalendar(
    dayContent = { cell ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                modifier = Modifier.alpha(if (cell.isInCurrentMonth) 1f else 0.5f),
                text = cell.date.day.toString(),
                style = if (cell.isToday) MaterialTheme.typography.titleMedium
                else MaterialTheme.typography.bodyMedium
            )

            if (cell.isToday) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    },
    dayOfWeekContent = { /* ... */ }
)
```

### Pager calendar setup (framework)

```kotlin
BaseCalendarPager(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    state = rememberBaseCalendarPagerState(),
    monthConfig = rememberBaseMonthCalendarConfig()
)
```

The `BaseCalendarPager` is based on a `BaseMonthCalendar` so it accepts a `monthConfig`.

### Date picker setup (framework)

The framework has no date picker component: `BaseDatePickerState` (selection behavior) and
`BaseCalendarPager` (rendering) are composed together explicitly:

```kotlin
val pickerState = rememberBaseDatePickerState(
    selectionMode = BaseDatePickerState.SelectionMode.Range
)

BaseCalendarPager(
    dayContent = { cell ->
        // pickerState.isDateSelected(cell.date) -> your visuals
    },
    dayOfWeekContent = { /* ... */ },
    state = pickerState.pagerState,
    ranges = pickerState.selectionRanges,
    rangeColor = mySelectionColor,
    onDayClick = pickerState::toggleDateSelection
)
```

### Material 3 module

The `epic-calendar-compose-material3` module contains ready-made `Epic*` components built on top
of the base framework. Defaults live in `...Defaults` objects, like in Material 3 itself:

```kotlin
// import epicarchitect.calendar.compose.material3.EpicDatePicker
// just works: Material 3 typography, colors and selection colors
EpicMonthCalendar(state = state)

EpicCalendarPager(state = pagerState)

EpicDatePicker(state = datePickerState)
```

Every parameter is overridable, for example selection colors:

```kotlin
EpicDatePicker(
    state = datePickerState,
    selectionColors = EpicDatePickerDefaults.colors(
        containerColor = MaterialTheme.colorScheme.tertiary,
        contentColor = MaterialTheme.colorScheme.onTertiary
    )
)
```

If you build your own component on the framework but want the Material 3 cell appearance, call the
defaults functions in your slots:

```kotlin
BaseMonthCalendar(
    dayContent = { cell ->
        EpicMonthCalendarDefaults.DayContent(cell)
    },
    dayOfWeekContent = { dayOfWeek ->
        EpicMonthCalendarDefaults.DayOfWeekContent(dayOfWeek)
    },
    state = state
)
```

### Date picker selection mode

Date picker has 3 features to pick dates:

- Single date selection
- Multiple date selection
- Date range selection

```kotlin
// import epicarchitect.calendar.compose.material3.EpicDatePicker
EpicDatePicker(
    state = rememberBaseDatePickerState(
        // for range
        selectionMode = BaseDatePickerState.SelectionMode.Range,
        // or for single date
        selectionMode = BaseDatePickerState.SelectionMode.Single(),
        // or for multiselect
        selectionMode = BaseDatePickerState.SelectionMode.Single(maxSize = 5)
    )
)
```

Selected dates can be obtained from `state.selectedDates`.

### Selectable dates

Restrict which dates can be selected (for example, only future dates):

```kotlin
// import epicarchitect.calendar.compose.material3.EpicDatePicker
EpicDatePicker(
    state = rememberBaseDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(date: LocalDate): Boolean = date >= today
        }
    )
)
```

Non-selectable dates are not clickable and rendered semi-transparent by the Material 3 defaults.

### Draw ranges

Ranges are a parameter of the framework components (`BaseMonthCalendar`, `BaseCalendarPager`) and
of the Material 3 components:

```Kotlin
val myRanges: List<ClosedRange<kotlinx.datetime.LocalDate>>
val myRangeColor: androidx.compose.ui.graphics.Color

// framework
BaseMonthCalendar(
    dayContent = { /* ... */ },
    dayOfWeekContent = { /* ... */ },
    ranges = myRanges,
    rangeColor = myRangeColor
)

// material 3
// import epicarchitect.calendar.compose.material3.EpicMonthCalendar
EpicMonthCalendar(
    ranges = myRanges,
    rangeColor = myRangeColor
)
```

### Global defaults

There are no implicit configuration sources: every calendar receives its config as an explicit
parameter. To share defaults between screens, create one config at the top of your app and pass
it down:

```kotlin
val appMonthConfig = rememberBaseMonthCalendarConfig(
    contentPadding = PaddingValues(horizontal = 16.dp),
    displayDaysOfAdjacentMonths = false,
    dayOfMonthShape = RoundedCornerShape(8.dp),
    rowsSpacerHeight = 2.dp
)

// framework
val state = rememberBaseMonthCalendarState(appMonthConfig)
BaseMonthCalendar(dayContent = ..., dayOfWeekContent = ..., state = state)

// material 3 (Epic prefixed components, material3 package)
EpicCalendarPager(state = pagerState, monthConfig = appMonthConfig)
EpicDatePicker(state = datePickerState, monthConfig = appMonthConfig)
```

### On roadmap

- Gestures and continuous zoom between year / month / week / day views (Google Calendar style) with
  desktop & web alternatives (wheel, keyboard, mode switcher)
- Timeline views (day / week) with minute precision and events
- Canvas based year overview

### Samples

More examples can be found in the [shared sample module](sample/shared).

Platform-specific sample apps:

- [sample/android](sample/android) — Android application
- [sample/desktop](sample/desktop) — Desktop (JVM) application
- [sample/web](sample/web) — Web application (JS + WASM)
- [sample/ios](sample/ios) — iOS application
