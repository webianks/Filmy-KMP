package com.webianks.filmy.feature.search.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.ui.model.SearchPreview

@Composable
fun SearchList(
    modifier: Modifier = Modifier,
    searchPreviews: List<SearchPreview>,
    onSearchItemClick: (SearchPreview) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(searchPreviews, key = { "${it.mediaType}_${it.id}" }) { item ->
            SearchItem(searchPreview = item, onItemClick = { onSearchItemClick(item) })
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchListPreview() {
    FilmyTheme {
        SearchList(
            searchPreviews = listOf(
                SearchPreview(1, "Inception", "", "2010"),
                SearchPreview(2, "Interstellar", "", "2014"),
                SearchPreview(3, "The Dark Knight", "", "2008"),
            ),
            onSearchItemClick = {},
        )
    }
}
