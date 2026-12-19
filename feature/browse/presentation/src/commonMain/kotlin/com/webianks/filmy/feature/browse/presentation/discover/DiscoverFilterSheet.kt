package com.webianks.filmy.feature.browse.presentation.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.feature.browse.domain.DiscoverFilters
import com.webianks.filmy.feature.browse.domain.DiscoverSort
import com.webianks.filmy.feature.browse.presentation.component.CategorySelector
import com.webianks.filmy.feature.browse.presentation.resources.Res
import com.webianks.filmy.feature.browse.presentation.resources.discover_any_year
import com.webianks.filmy.feature.browse.presentation.resources.discover_apply
import com.webianks.filmy.feature.browse.presentation.resources.discover_filters
import com.webianks.filmy.feature.browse.presentation.resources.discover_genre_label
import com.webianks.filmy.feature.browse.presentation.resources.discover_min_rating_label
import com.webianks.filmy.feature.browse.presentation.resources.discover_reset
import com.webianks.filmy.feature.browse.presentation.resources.discover_sort_label
import com.webianks.filmy.feature.browse.presentation.resources.discover_sort_newest
import com.webianks.filmy.feature.browse.presentation.resources.discover_sort_oldest
import com.webianks.filmy.feature.browse.presentation.resources.discover_sort_popularity
import com.webianks.filmy.feature.browse.presentation.resources.discover_sort_rating
import com.webianks.filmy.feature.browse.presentation.resources.discover_year_label
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.Clock

private fun labelFor(sort: DiscoverSort): StringResource = when (sort) {
    DiscoverSort.POPULARITY_DESC -> Res.string.discover_sort_popularity
    DiscoverSort.VOTE_AVERAGE_DESC -> Res.string.discover_sort_rating
    DiscoverSort.RELEASE_DATE_DESC -> Res.string.discover_sort_newest
    DiscoverSort.RELEASE_DATE_ASC -> Res.string.discover_sort_oldest
}

private fun Float.oneDecimal(): String {
    val tenths = (this * 10).roundToInt()
    return "${tenths / 10}.${tenths % 10}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DiscoverFilterSheet(
    initialFilters: DiscoverFilters,
    genres: List<Genre>,
    onApply: (DiscoverFilters) -> Unit,
    onDismiss: () -> Unit,
) {
    var draftGenreIds by remember { mutableStateOf(initialFilters.genreIds) }
    var draftYear by remember { mutableStateOf(initialFilters.year) }
    var draftMinRating by remember { mutableStateOf(initialFilters.minRating ?: 0f) }
    var draftSortBy by remember { mutableStateOf(initialFilters.sortBy) }
    var draftKeywordId by remember { mutableStateOf(initialFilters.keywordId) }
    var draftKeywordName by remember { mutableStateOf(initialFilters.keywordName) }

    val currentYear = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()).year }
    val yearOptions = remember { listOf(null) + (0..15).map { currentYear - it } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = stringResource(Res.string.discover_filters),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 16.dp),
            )

            val keywordName = draftKeywordName
            if (draftKeywordId != null && keywordName != null) {
                FilterChip(
                    selected = true,
                    onClick = {
                        draftKeywordId = null
                        draftKeywordName = null
                    },
                    label = { Text(keywordName) },
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }

            if (genres.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.discover_genre_label),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                ) {
                    genres.forEach { genre ->
                        val selected = genre.id in draftGenreIds
                        FilterChip(
                            selected = selected,
                            onClick = {
                                draftGenreIds = if (selected) draftGenreIds - genre.id else draftGenreIds + genre.id
                            },
                            label = { Text(genre.name) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column {
                    Text(
                        text = stringResource(Res.string.discover_year_label),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    CategorySelector(
                        categories = yearOptions,
                        selected = draftYear,
                        label = { it?.toString() ?: stringResource(Res.string.discover_any_year) },
                        onSelected = { draftYear = it },
                    )
                }

                Column {
                    Text(
                        text = stringResource(Res.string.discover_sort_label),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    CategorySelector(
                        categories = DiscoverSort.entries,
                        selected = draftSortBy,
                        label = { stringResource(labelFor(it)) },
                        onSelected = { draftSortBy = it },
                    )
                }
            }

            Text(
                text = stringResource(Res.string.discover_min_rating_label) + ": " + draftMinRating.oneDecimal(),
                style = MaterialTheme.typography.titleMedium,
            )
            Slider(
                value = draftMinRating,
                onValueChange = { draftMinRating = it },
                valueRange = 0f..10f,
                steps = 19,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        draftGenreIds = emptySet()
                        draftYear = null
                        draftMinRating = 0f
                        draftSortBy = DiscoverSort.POPULARITY_DESC
                        draftKeywordId = null
                        draftKeywordName = null
                    },
                ) {
                    Text(stringResource(Res.string.discover_reset))
                }
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onApply(
                            DiscoverFilters(
                                genreIds = draftGenreIds,
                                year = draftYear,
                                minRating = draftMinRating.takeIf { it > 0f },
                                sortBy = draftSortBy,
                                keywordId = draftKeywordId,
                                keywordName = draftKeywordName,
                            ),
                        )
                    },
                ) {
                    Text(stringResource(Res.string.discover_apply))
                }
            }
        }
    }
}
