package epicarchitect.sample.datepickerTesting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import epicarchitect.sample.SelectableOption

@Composable
fun DatePickerStateControls(
    selected: DatePickerVariant,
    onSelectedChange: (DatePickerVariant) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        DatePickerVariant.entries.forEach { variant ->
            SelectableOption(
                text = variant.label,
                selected = selected == variant,
                onClick = { onSelectedChange(variant) },
            )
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
