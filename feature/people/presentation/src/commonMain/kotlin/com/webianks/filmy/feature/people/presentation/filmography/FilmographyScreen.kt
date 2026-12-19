package com.webianks.filmy.feature.people.presentation.filmography

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.PreviewItem
import com.webianks.filmy.core.ui.component.PreviewList
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.people.domain.CreditedTitle
import com.webianks.filmy.feature.people.presentation.ContentState
import com.webianks.filmy.feature.people.presentation.FilmographyViewModel
import com.webianks.filmy.feature.people.presentation.resources.Res
import com.webianks.filmy.feature.people.presentation.resources.no_entries_found
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

// Every movie, or every show, a person acted in.
@Composable
fun FilmographyScreen(
    personId: Int,
    type: MediaType,
    title: String,
    onTitleClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: FilmographyViewModel = koinViewModel(key = "filmography/$type/$personId") {
        parametersOf(personId, type)
    },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    FilmographyContent(
        title = title,
        state = state,
        onTitleClick = onTitleClick,
        onRetryClick = viewModel::retry,
        onBackClick = onBackClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilmographyContent(
    title: String,
    state: ContentState<List<CreditedTitle>>,
    onTitleClick: (Int) -> Unit,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(FilmyIcons.ArrowBack, contentDescription = stringResource(DesignRes.string.back))
                    }
                },
            )
        },
    ) { paddingValues ->
        val contentModifier = Modifier.fillMaxSize().padding(paddingValues)
        when (state) {
            ContentState.Loading -> LoadingWidget(modifier = contentModifier)

            is ContentState.Error -> ErrorWidget(
                modifier = contentModifier,
                message = stringResource(state.message),
                onRetryClick = onRetryClick,
            )

            is ContentState.Success -> {
                val titles = state.content
                if (titles.isEmpty()) {
                    Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                        Text(stringResource(Res.string.no_entries_found))
                    }
                } else {
                    PreviewList(
                        modifier = Modifier
                            .padding(paddingValues)
                            .padding(top = 16.dp),
                        items = titles.size,
                    ) { index ->
                        val credited = titles[index]
                        PreviewItem(
                            title = credited.title,
                            posterUrl = "https://image.tmdb.org/t/p/w342${credited.posterPath}",
                            readableDate = credited.releaseDate?.let(::formatReleaseDate).orEmpty(),
                            onItemClick = { onTitleClick(credited.id) },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FilmographyScreenPreview() {
    val titles = listOf(
        "Fight Club", "Seven", "Inglourious Basterds", "Once Upon a Time in Hollywood", "Moneyball", "Ad Astra",
    ).mapIndexed { index, title -> CreditedTitle(id = index + 1, title = title, posterPath = null, releaseDate = null) }

    FilmyTheme {
        FilmographyContent(
            title = "Brad Pitt",
            state = ContentState.Success(titles),
            onTitleClick = {},
            onRetryClick = {},
            onBackClick = {},
        )
    }
}
