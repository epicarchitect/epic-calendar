package epicarchitect.sample.pagerTesting

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.month.config.defaultBaseMonthCalendarConfig
import epicarchitect.calendar.base.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.calendar.compose.material3.EpicCalendarPager
import epicarchitect.calendar.compose.material3.defaultEpicCalendarPagerMonthRange
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.rangesTesting.testRanges

/**
 * Material 3 usage sample: the component works as-is, we only pass ranges.
 */
@Composable
fun PagerTesting(baseConfig: BaseMonthCalendarConfig) {
    var monthConfig by remember(baseConfig) { mutableStateOf(baseConfig) }
    val state = rememberBaseCalendarPagerState(
        monthRange = remember { defaultEpicCalendarPagerMonthRange() },
        monthConfig = monthConfig,
    )

    TestingLayout(
        controls = {
            PagerStateControls(state)
            TestingSection(title = "MonthCalendarConfig") {
                MonthCalendarConfigControls(
                    config = monthConfig,
                    onConfigChange = { monthConfig = it },
                )
            }
        },
    ) {
        EpicCalendarPager(
            state = state,
            ranges = testRanges,
            rangeColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

@Preview
@Composable
private fun PagerTestingPreview() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            PagerTesting(
                baseConfig = remember {
                    defaultBaseMonthCalendarConfig().copy(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                },
            )
        }
    }
}
