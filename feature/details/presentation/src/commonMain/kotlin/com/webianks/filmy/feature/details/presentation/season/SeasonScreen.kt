package com.webianks.filmy.feature.details.presentation.season

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.resources.imdb
import com.webianks.filmy.core.designsystem.resources.list_empty
import com.webianks.filmy.core.designsystem.resources.poster_error_placeholder
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.details.domain.Episode
import com.webianks.filmy.feature.details.domain.WatchProviders
import com.webianks.filmy.feature.details.presentation.SeasonViewModel
import com.webianks.filmy.feature.details.presentation.component.WatchProvidersSection
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.episode_title_format
import com.webianks.filmy.feature.details.presentation.resources.no_watch_providers_available
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

// A season's episodes. Tapping one shows where the show streams.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonScreen(
    showId: Int,
    seasonNumber: Int,
    showTitle: String,
    onBackClick: () -> Unit,
    viewModel: SeasonViewModel = koinViewModel(key = "season/$showId/$seasonNumber") {
        parametersOf(showId, seasonNumber)
    },
) {
    val season by viewModel.season.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val episodeRatings by viewModel.episodeRatings.collectAsStateWithLifecycle()
    val watchProviders by viewModel.watchProviders.collectAsStateWithLifecycle()
    val episodes = season?.episodes.orEmpty()
    var showWatchProviders by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = season?.name ?: showTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            FilmyIcons.ArrowBack,
                            contentDescription = stringResource(DesignRes.string.back)
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        when {
            isLoading -> LoadingWidget(modifier = Modifier.padding(paddingValues).fillMaxSize())

            episodes.isEmpty() -> Box(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(DesignRes.string.list_empty))
            }

            else -> LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(episodes, key = { it.id }) { episode ->
                    EpisodeItem(
                        episode = episode,
                        imdbRating = episodeRatings[episode.episodeNumber],
                        onClick = { showWatchProviders = true },
                    )
                }
            }
        }
    }

    if (showWatchProviders) {
        EpisodeWatchProvidersSheet(
            watchProviders = watchProviders,
            onDismiss = { showWatchProviders = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeWatchProvidersSheet(
    watchProviders: WatchProviders?,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            if (watchProviders != null && watchProviders.providers.isNotEmpty()) {
                WatchProvidersSection(watchProviders = watchProviders)
            } else {
                Text(
                    text = stringResource(Res.string.no_watch_providers_available),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EpisodeItem(episode: Episode, imdbRating: String?, onClick: () -> Unit) {
    val runtimeText = episode.runtime?.takeIf { it > 0 }?.let { "${it}m" }
    val airDateText = episode.airDate?.let(::formatReleaseDate)?.takeIf { it.isNotEmpty() }
    val metaText = listOfNotNull(runtimeText, airDateText).joinToString(" • ")

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Column {
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${episode.stillPath.orEmpty()}",
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop,
                error = painterResource(DesignRes.drawable.poster_error_placeholder),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        Res.string.episode_title_format,
                        episode.episodeNumber,
                        episode.name.orEmpty()
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                if (imdbRating != null) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(DesignRes.drawable.imdb),
                            contentDescription = null,
                            modifier = Modifier
                                .size(16.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                        Text(
                            text = imdbRating,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .alpha(0.8f),
                        )
                    }
                }
            }

            if (metaText.isNotEmpty()) {
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .alpha(0.6f),
                )
            }

            if (!episode.overview.isNullOrEmpty()) {
                Text(
                    text = episode.overview.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .alpha(0.8f),
                )
            }
        }
    }
}
