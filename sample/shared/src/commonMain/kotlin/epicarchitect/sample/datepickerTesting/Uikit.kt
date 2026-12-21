package epicarchitect.sample.datepickerTesting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.base.compose.datepicker.state.BaseDatePickerState
import epicarchitect.calendar.base.compose.datepicker.state.rememberBaseDatePickerState
import epicarchitect.sample.TestingSection
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth

private val testModes = listOf(
    BaseDatePickerState.SelectionMode.Single,
    BaseDatePickerState.SelectionMode.Multiple(3),
    BaseDatePickerState.SelectionMode.Range,
)

private val PreviewMonth = YearMonth(year = 2026, month = Month.DECEMBER)
private val PreviewMonthRange = YearMonth(year = 2026, month = Month.JANUARY)..PreviewMonth

private fun BaseDatePickerState.SelectionMode.label(): String = when (this) {
    BaseDatePickerState.SelectionMode.Single -> "Single"
    is BaseDatePickerState.SelectionMode.Multiple -> "Multiple($maxSize)"
    BaseDatePickerState.SelectionMode.Range -> "Range"
}

@Composable
fun DatePickerStateControls(
    state: BaseDatePickerState,
    modifier: Modifier = Modifier,
) {
    TestingSection(
        modifier = modifier,
        title = "selectionMode: ${state.selectionMode.label()}",
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            testModes.forEach {
                Card(
                    onClick = {
                        state.selectionMode = it
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (state.selectionMode == it) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Unspecified
                        },
                    ),
                ) {
                    Text(
                        modifier = Modifier.padding(8.dp),
                        text = it.label(),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun DatePickerStateControlsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            DatePickerStateControls(
                state = rememberBaseDatePickerState(
                    monthRange = PreviewMonthRange,
                    initialMonth = PreviewMonth,
                ),
            )
        }
    }
}
