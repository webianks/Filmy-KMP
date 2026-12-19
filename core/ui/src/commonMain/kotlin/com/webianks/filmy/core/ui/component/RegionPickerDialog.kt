package com.webianks.filmy.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.ui.allCountryOptions
import com.webianks.filmy.core.ui.resources.Res
import com.webianks.filmy.core.ui.resources.cancel
import com.webianks.filmy.core.ui.resources.region
import com.webianks.filmy.core.ui.resources.search_country
import org.jetbrains.compose.resources.stringResource

// Picks the country used for release dates and where to watch, from a searchable list.
@Composable
fun RegionPickerDialog(
    selectedCountry: String,
    onDismiss: () -> Unit,
    onCountrySelected: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(Res.string.region), style = MaterialTheme.typography.titleLarge) },
        text = {
            CountrySelectionList(
                selected = selectedCountry,
                onSelect = onCountrySelected,
                modifier = Modifier.heightIn(max = 400.dp),
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel))
            }
        },
    )
}

@Composable
private fun CountrySelectionList(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val countries = remember { allCountryOptions() }
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) countries else countries.filter { it.name.contains(query, ignoreCase = true) }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(Res.string.search_country)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
        )
        LazyColumn(Modifier.selectableGroup()) {
            items(filtered, key = { it.code }) { country ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .selectable(
                            selected = country.code == selected,
                            onClick = { onSelect(country.code) },
                            role = Role.RadioButton,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = country.code == selected, onClick = null)
                    Text(
                        text = country.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}
