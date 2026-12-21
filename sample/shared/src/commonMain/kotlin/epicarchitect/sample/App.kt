package epicarchitect.sample

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.sample.basisTesting.BasisTesting
import epicarchitect.sample.datepickerTesting.DatePickerTesting
import epicarchitect.sample.habitTesting.HabitHistoryTesting
import epicarchitect.sample.pagerTesting.PagerTesting

private val testingPages = listOf<Pair<String, @Composable (BaseMonthCalendarConfig) -> Unit>>(
    "Basis" to { config -> BasisTesting(config) },
    "Pager" to { config -> PagerTesting(config) },
    "Picker" to { config -> DatePickerTesting(config) },
    "Habit" to { config -> HabitHistoryTesting(config) },
)

@Composable
fun App(modifier: Modifier = Modifier) {
    MaterialTheme {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                var currentPage by remember {
                    mutableIntStateOf(0)
                }

                PrimaryTabRow(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    selectedTabIndex = currentPage,
                ) {
                    testingPages.forEachIndexed { index, (title, _) ->
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clickable {
                                    currentPage = index
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                text = title,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                val testingPageBaseConfig = remember {
                    defaultBaseMonthCalendarConfig().copy(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                }

                testingPages[currentPage].second(testingPageBaseConfig)
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}
