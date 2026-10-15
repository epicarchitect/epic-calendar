package epicarchitect.sample.datepickerTesting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import epicarchitect.calendar.compose.datepicker.state.BaseDatePickerState
import epicarchitect.sample.TestingSection

private val testModes = listOf(
    BaseDatePickerState.SelectionMode.Single(1),
    BaseDatePickerState.SelectionMode.Single(3),
    BaseDatePickerState.SelectionMode.Range
)

@Composable
fun DatePickerStateControls(state: BaseDatePickerState) {
    TestingSection(
        "selectionMode: ${
            when (val mode = state.selectionMode) {
                BaseDatePickerState.SelectionMode.Range -> "Range"
                is BaseDatePickerState.SelectionMode.Single -> "Single(${mode.maxSize})"
            }
        }"
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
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
                        }
                    )
                ) {
                    Text(
                        modifier = Modifier.padding(8.dp),
                        text = when (val mode = it) {
                            BaseDatePickerState.SelectionMode.Range -> "Range"
                            is BaseDatePickerState.SelectionMode.Single -> "Single(${mode.maxSize})"
                        }
                    )
                }
            }
        }
    }
}