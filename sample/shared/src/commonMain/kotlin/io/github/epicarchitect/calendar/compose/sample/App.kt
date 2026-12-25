package io.github.epicarchitect.calendar.compose.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import io.github.epicarchitect.calendar.compose.material3.CalendarDefaults
import io.github.epicarchitect.calendar.compose.sample.baseTesting.BaseTesting
import io.github.epicarchitect.calendar.compose.sample.calendarTesting.CalendarTesting
import io.github.epicarchitect.calendar.compose.sample.selectionTesting.SelectionTesting
import io.github.epicarchitect.calendar.compose.sample.timelineTesting.TimelineTesting

private sealed interface DemoRoute : NavKey {
    data object List : DemoRoute

    data class Case(val case: DemoCase) : DemoRoute
}

private enum class DemoCase(
    val title: String,
    val description: String,
) {
    Base(
        title = "Base",
        description = "Framework calendar without Material and with custom day slots",
    ),
    Calendar(
        title = "Calendar",
        description = "Paged grid with ranges provided for the visible page",
    ),
    Selection(
        title = "Selection",
        description = "Single, multiple and range date selection modes",
    ),
    Timeline(
        title = "Timeline",
        description = "Timeline section with events, modes and time selection",
    ),
}

@Composable
fun App(modifier: Modifier = Modifier) {
    MaterialTheme {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                val backStack = remember {
                    mutableStateListOf<DemoRoute>(DemoRoute.List)
                }
                val baseConfig = remember {
                    CalendarDefaults.config(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                }

                NavDisplay(
                    backStack = backStack,
                    modifier = Modifier.fillMaxSize(),
                    onBack = { backStack.removeLastOrNull() },
                    entryProvider = entryProvider {
                        entry<DemoRoute.List> {
                            DemoListScreen(
                                onSelect = { case -> backStack.add(DemoRoute.Case(case)) },
                            )
                        }

                        entry<DemoRoute.Case> { route ->
                            val onBack: () -> Unit = { backStack.removeLastOrNull() }
                            when (route.case) {
                                DemoCase.Base -> BaseTesting(
                                    baseConfig = baseConfig,
                                    onBack = onBack,
                                )

                                DemoCase.Calendar -> CalendarTesting(
                                    baseConfig = baseConfig,
                                    onBack = onBack,
                                )

                                DemoCase.Selection -> SelectionTesting(
                                    baseConfig = baseConfig,
                                    onBack = onBack,
                                )

                                DemoCase.Timeline -> TimelineTesting(
                                    baseConfig = baseConfig,
                                    onBack = onBack,
                                )
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DemoListScreen(
    onSelect: (DemoCase) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = "Compose Calendar",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            text = "Choose a demo case",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(DemoCase.entries) { case ->
                DemoCaseCard(
                    case = case,
                    onClick = { onSelect(case) },
                )
            }
        }
    }
}

@Composable
private fun DemoCaseCard(
    case: DemoCase,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = case.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                modifier = Modifier.padding(top = 4.dp),
                text = case.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}
