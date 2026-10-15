package epicarchitect.sample.pagerTesting

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import epicarchitect.calendar.compose.material3.EpicCalendarPager
import epicarchitect.calendar.compose.month.config.BaseMonthCalendarConfig
import epicarchitect.calendar.compose.month.config.rememberMutableBaseMonthCalendarConfig
import epicarchitect.calendar.compose.pager.state.rememberBaseCalendarPagerState
import epicarchitect.sample.TestingLayout
import epicarchitect.sample.TestingSection
import epicarchitect.sample.basisTesting.MonthCalendarConfigControls
import epicarchitect.sample.rangesTesting.testRanges

/**
 * Material 3 usage sample: the component works as-is, we only pass ranges.
 */
@Composable
fun PagerTesting(baseConfig: BaseMonthCalendarConfig) {
    val monthConfig = rememberMutableBaseMonthCalendarConfig(base = baseConfig)
    val state = rememberBaseCalendarPagerState()

    TestingLayout(
        controls = {
            PagerStateControls(state)
            TestingSection(title = "MonthCalendarConfig") {
                MonthCalendarConfigControls(monthConfig)
            }
        }
    ) {
        EpicCalendarPager(
            state = state,
            monthConfig = monthConfig,
            ranges = testRanges,
            rangeColor = MaterialTheme.colorScheme.primaryContainer
        )
    }
}
