package com.webianks.filmy.feature.people.presentation.person

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.ExternalLinksSection
import com.webianks.filmy.core.ui.component.FullReadSheet
import com.webianks.filmy.core.ui.component.PreviewItem
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.people.domain.PersonCredit
import com.webianks.filmy.feature.people.domain.PersonDetails
import com.webianks.filmy.feature.people.presentation.ContentState
import com.webianks.filmy.feature.people.presentation.PersonDetailsViewModel
import com.webianks.filmy.feature.people.presentation.PersonPage
import com.webianks.filmy.feature.people.presentation.resources.Res
import com.webianks.filmy.feature.people.presentation.resources.cd_read_full_biography
import com.webianks.filmy.feature.people.presentation.resources.couldnt_load_person
import com.webianks.filmy.feature.people.presentation.resources.details
import com.webianks.filmy.feature.people.presentation.resources.known_for
import com.webianks.filmy.feature.people.presentation.resources.movies
import com.webianks.filmy.feature.people.presentation.resources.tv_shows
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private const val KNOWN_FOR_SHOWN = 6
private const val KNOWN_FOR_COLUMNS = 3

// More credits of one kind than this and the page links to the full filmography.
private const val FILMOGRAPHY_LINK_THRESHOLD = 5

@Composable
fun PersonScreen(
    personId: Int,
    onTitleClick: (id: Int, type: MediaType) -> Unit,
    onFilmographyClick: (personId: Int, type: MediaType, name: String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: PersonDetailsViewModel = koinViewModel(key = "person/$personId") { parametersOf(personId) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PersonContent(
        state = state,
        onRetryClick = viewModel::retry,
        onTitleClick = onTitleClick,
        onFilmographyClick = onFilmographyClick,
        onBackClick = onBackClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonContent(
    state: ContentState<PersonPage>,
    onRetryClick: () -> Unit,
    onTitleClick: (Int, MediaType) -> Unit,
    onFilmographyClick: (Int, MediaType, String) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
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
            ContentState.Loading -> PersonSkeletonLoader(modifier = contentModifier)

            is ContentState.Error -> ErrorWidget(
                modifier = contentModifier,
                message = stringResource(Res.string.couldnt_load_person),
                onRetryClick = onRetryClick,
            )

            is ContentState.Success -> PersonBody(
                page = state.content,
                modifier = contentModifier,
                onTitleClick = onTitleClick,
                onFilmographyClick = onFilmographyClick,
            )
        }
    }
}

@Composable
private fun PersonBody(
    page: PersonPage,
    modifier: Modifier,
    onTitleClick: (Int, MediaType) -> Unit,
    onFilmographyClick: (Int, MediaType, String) -> Unit,
) {
    val person = page.details
    val credits = page.knownFor
    val movieCount = credits.count { it.type == MediaType.MOVIE }
    val showCount = credits.count { it.type == MediaType.TV }
    var showFullBiography by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PersonTitleCard(person = person, creditCount = credits.size)

        Spacer(modifier = Modifier.height(24.dp))

        if (!person.biography.isNullOrEmpty()) {
            Text(
                text = stringResource(Res.string.details),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = person.biography.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Justify,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable(
                    onClickLabel = stringResource(Res.string.cd_read_full_biography),
                    role = Role.Button,
                ) { showFullBiography = true },
            )
        }

        if (showFullBiography) {
            FullReadSheet(
                title = person.name,
                content = person.biography.orEmpty(),
                onDismiss = { showFullBiography = false },
            )
        }

        if (credits.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(Res.string.known_for),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(8.dp))

            credits.take(KNOWN_FOR_SHOWN).chunked(KNOWN_FOR_COLUMNS).forEach { rowCredits ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowCredits.forEach { credit ->
                        CreditItem(
                            credit = credit,
                            modifier = Modifier.weight(1f),
                            onClick = { onTitleClick(credit.id, credit.type) },
                        )
                    }
                    repeat(KNOWN_FOR_COLUMNS - rowCredits.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (movieCount > FILMOGRAPHY_LINK_THRESHOLD || showCount > FILMOGRAPHY_LINK_THRESHOLD) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (movieCount > FILMOGRAPHY_LINK_THRESHOLD) {
                        TextButton(onClick = { onFilmographyClick(person.id, MediaType.MOVIE, person.name) }) {
                            Text("${stringResource(Res.string.movies)} ($movieCount)")
                        }
                    }
                    if (showCount > FILMOGRAPHY_LINK_THRESHOLD) {
                        TextButton(onClick = { onFilmographyClick(person.id, MediaType.TV, person.name) }) {
                            Text("${stringResource(Res.string.tv_shows)} ($showCount)")
                        }
                    }
                }
            }
        }

        ExternalLinksSection(
            homepage = person.homepage?.takeIf { it.isNotBlank() },
            imdbId = person.imdbId ?: page.externalIds?.imdbId,
            facebookId = page.externalIds?.facebookId,
            instagramId = page.externalIds?.instagramId,
            twitterId = page.externalIds?.twitterId,
            onLinkClick = { uriHandler.openUri(it) },
        )
    }
}

@Composable
private fun CreditItem(credit: PersonCredit, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier = modifier) {
        PreviewItem(
            title = credit.title,
            posterUrl = "https://image.tmdb.org/t/p/w342${credit.posterPath}",
            readableDate = credit.date?.let(::formatReleaseDate).orEmpty(),
            subtitle = credit.role,
            onItemClick = onClick,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PersonScreenPreview() {
    val page = PersonPage(
        details = PersonDetails(
            id = 287,
            name = "Brad Pitt",
            biography = "William Bradley Pitt is an American actor and film producer. He is the recipient " +
                "of various accolades, including two Academy Awards, a British Academy Film Award, two " +
                "Golden Globe Awards, and a Primetime Emmy Award.",
            birthday = "1963-12-18",
            deathday = null,
            placeOfBirth = "Shawnee, Oklahoma, USA",
            profilePath = null,
            knownForDepartment = "Acting",
            homepage = null,
            imdbId = null,
        ),
        knownFor = listOf(
            PersonCredit(id = 1, type = MediaType.MOVIE, title = "Fight Club", character = "Tyler Durden"),
            PersonCredit(id = 2, type = MediaType.MOVIE, title = "Seven", character = "Detective Mills"),
            PersonCredit(id = 3, type = MediaType.MOVIE, title = "Inglourious Basterds", character = "Lt. Aldo Raine"),
        ),
        externalIds = null,
    )
    FilmyTheme {
        CompositionLocalProvider(LocalAgeReferenceDate provides PreviewAgeReferenceDate) {
            PersonBody(
                page = page,
                modifier = Modifier.fillMaxSize(),
                onTitleClick = { _, _ -> },
                onFilmographyClick = { _, _, _ -> },
            )
        }
    }
}
