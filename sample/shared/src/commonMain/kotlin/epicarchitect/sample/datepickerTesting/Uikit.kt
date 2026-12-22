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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.sample.TestingSection

@Composable
fun DatePickerStateControls(
    selected: DatePickerVariant,
    onSelectedChange: (DatePickerVariant) -> Unit,
    modifier: Modifier = Modifier,
) {
    TestingSection(
        modifier = modifier,
        title = "selection: ${selected.label}",
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DatePickerVariant.entries.forEach { variant ->
                Card(
                    onClick = {
                        onSelectedChange(variant)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected == variant) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Unspecified
                        },
                    ),
                ) {
                    Text(
                        modifier = Modifier.padding(8.dp),
                        text = variant.label,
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
            var selected by remember { mutableStateOf(DatePickerVariant.Single) }
            DatePickerStateControls(
                selected = selected,
                onSelectedChange = { selected = it },
            )
        }
    }
}
