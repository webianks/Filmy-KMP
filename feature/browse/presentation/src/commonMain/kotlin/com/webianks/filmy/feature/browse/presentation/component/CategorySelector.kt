package com.webianks.filmy.feature.browse.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.icon.Check
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.KeyboardArrowDown
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.feature.browse.domain.MovieCategory

@Composable
fun <T> CategorySelector(
    categories: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    startExpanded: Boolean = false,
) {
    var expanded by remember { mutableStateOf(startExpanded) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .clickable(role = Role.Button) { expanded = true }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label(selected),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = FilmyIcons.KeyboardArrowDown,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(label(category)) },
                    onClick = {
                        onSelected(category)
                        expanded = false
                    },
                    trailingIcon = {
                        if (category == selected) {
                            Icon(
                                imageVector = FilmyIcons.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                )
            }
        }
    }
}

private fun MovieCategory.previewLabel(): String =
    name.lowercase().replaceFirstChar(Char::uppercase).replace('_', ' ')

@Preview(showBackground = true)
@Composable
fun CategorySelectorPreview() {
    FilmyTheme {
        CategorySelector(
            categories = MovieCategory.entries,
            selected = MovieCategory.POPULAR,
            label = { it.previewLabel() },
            onSelected = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CategorySelectorExpandedPreview() {
    FilmyTheme {
        CategorySelector(
            categories = MovieCategory.entries,
            selected = MovieCategory.POPULAR,
            label = { it.previewLabel() },
            onSelected = {},
            startExpanded = true,
        )
    }
}
