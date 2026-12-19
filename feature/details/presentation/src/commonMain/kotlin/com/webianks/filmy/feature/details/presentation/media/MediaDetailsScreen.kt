package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.PhotoLibrary
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.ExternalLinksSection
import com.webianks.filmy.core.ui.component.FullReadSheet
import com.webianks.filmy.feature.details.presentation.DetailsUiState
import com.webianks.filmy.feature.details.presentation.MediaDetailsViewModel
import com.webianks.filmy.feature.details.presentation.ReviewItem
import com.webianks.filmy.feature.details.presentation.component.WatchProvidersSection
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.couldnt_load_details
import com.webianks.filmy.feature.details.presentation.resources.photos
import com.webianks.filmy.feature.details.presentation.resources.recommendations
import com.webianks.filmy.feature.details.presentation.resources.recommended
import com.webianks.filmy.feature.details.presentation.resources.share
import com.webianks.filmy.feature.details.presentation.resources.share_with
import com.webianks.filmy.feature.details.presentation.resources.similar
import com.webianks.filmy.feature.details.presentation.resources.similar_shows
import com.webianks.filmy.feature.details.presentation.resources.twotone_share_24
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private enum class LoadState { LOADING, LOADED, ERROR }

// Signing in lives in another feature, so the caller hands over what starts it.
@Composable
fun MediaDetailsScreen(
    id: Int,
    type: MediaType,
    onSignInClick: () -> Unit,
    onCastCrewClick: (id: Int, type: MediaType, title: String) -> Unit,
    onReviewsClick: (id: Int, type: MediaType, title: String) -> Unit,
    onPersonClick: (personId: Int) -> Unit,
    onTitleClick: (id: Int, type: MediaType) -> Unit,
    onFranchiseClick: (franchiseId: Int, name: String) -> Unit,
    onSeasonClick: (showId: Int, seasonNumber: Int, showTitle: String) -> Unit,
    onGalleryClick: (id: Int, type: MediaType) -> Unit,
    onKeywordClick: (keywordId: Int, name: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MediaDetailsViewModel = koinViewModel(key = "details/$type/$id") { parametersOf(id, type) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isError by viewModel.isError.collectAsStateWithLifecycle()
    val canManageLists by viewModel.canManageLists.collectAsStateWithLifecycle()
    viewModel.isLoggedIn.collectAsStateWithLifecycle()

    var showAddToList by remember { mutableStateOf(false) }
    var showRateSheet by remember { mutableStateOf(false) }

    // Checks the user's lists up front so "Add to List" shows that the title is already in one,
    // and again after signing in from this page.
    LaunchedEffect(canManageLists) {
        if (canManageLists) viewModel.loadUserLists()
    }

    val loadState = when {
        state != null -> LoadState.LOADED
        isError -> LoadState.ERROR
        else -> LoadState.LOADING
    }

    Crossfade(
        targetState = loadState,
        animationSpec = tween(durationMillis = 600),
        label = "details_fade",
    ) { shown ->
        when (shown) {
            LoadState.LOADED -> state?.let { current ->
                DetailsContent(
                    state = current,
                    actions = DetailsActions(
                        onWatchedToggle = viewModel::toggleWatched,
                        onWatchlistToggle = viewModel::toggleWatchlist,
                        onRateClick = { showRateSheet = true },
                        onAddToListClick = { showAddToList = true },
                        onCastCrewClick = { onCastCrewClick(current.mediaId, current.type, current.title) },
                        onReviewsClick = { onReviewsClick(current.mediaId, current.type, current.title) },
                        onPersonClick = onPersonClick,
                        onTitleClick = onTitleClick,
                        onFranchiseClick = onFranchiseClick,
                        onSeasonClick = { season -> onSeasonClick(current.mediaId, season, current.title) },
                        onGalleryClick = { onGalleryClick(current.mediaId, current.type) },
                        onKeywordClick = onKeywordClick,
                        onBackClick = onBackClick,
                    ),
                    modifier = modifier,
                )

                if (showAddToList) {
                    AddToListFlow(
                        viewModel = viewModel,
                        onSignInClick = onSignInClick,
                        onDismiss = { showAddToList = false },
                    )
                }

                if (showRateSheet) {
                    RateMediaSheet(
                        currentRating = current.userRating,
                        onSubmit = { rating ->
                            viewModel.rate(rating)
                            showRateSheet = false
                        },
                        onRemove = {
                            viewModel.rate(null)
                            showRateSheet = false
                        },
                        onDismiss = { showRateSheet = false },
                    )
                }
            }

            LoadState.ERROR -> ErrorWidget(
                modifier = modifier,
                message = stringResource(Res.string.couldnt_load_details),
                onRetryClick = viewModel::load,
                onBackClick = onBackClick,
            )

            LoadState.LOADING -> DetailsSkeletonLoader(modifier = modifier)
        }
    }
}

private class DetailsActions(
    val onWatchedToggle: () -> Unit,
    val onWatchlistToggle: () -> Unit,
    val onRateClick: () -> Unit,
    val onAddToListClick: () -> Unit,
    val onCastCrewClick: () -> Unit,
    val onReviewsClick: () -> Unit,
    val onPersonClick: (Int) -> Unit,
    val onTitleClick: (Int, MediaType) -> Unit,
    val onFranchiseClick: (Int, String) -> Unit,
    val onSeasonClick: (Int) -> Unit,
    val onGalleryClick: () -> Unit,
    val onKeywordClick: (Int, String) -> Unit,
    val onBackClick: () -> Unit,
)

@Composable
private fun DetailsContent(
    state: DetailsUiState,
    actions: DetailsActions,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val scrollThreshold = with(LocalDensity.current) { 200.dp.toPx() }
    // 1 with the backdrop fully in view, 0 once it has scrolled away.
    val backdropVisibility by remember {
        derivedStateOf { (1f - (scrollState.value / scrollThreshold)).coerceIn(0f, 1f) }
    }

    var palette by remember(state.mediaId) { mutableStateOf<PosterPalette?>(null) }
    var fullRead by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showAllTrailers by remember { mutableStateOf(false) }

    val isDark = isDarkTheme()
    val defaultBackground = MaterialTheme.colorScheme.background
    val pageColor = remember(palette, isDark, defaultBackground) {
        palette.cardTint(isDark)?.copy(alpha = 0.15f)?.compositeOver(defaultBackground) ?: defaultBackground
    }
    val overBackdrop = backdropVisibility > 0.5f
    val iconColor = if (overBackdrop) Color.White else MaterialTheme.colorScheme.onSurface

    StatusBarIconsEffect(darkIcons = !isDark && !overBackdrop)

    fullRead?.let { (title, content) ->
        FullReadSheet(title = title, content = content, onDismiss = { fullRead = null })
    }

    if (showAllTrailers) {
        AllTrailersSheet(
            title = state.title,
            videos = state.videos,
            onTrailerClick = rememberTrailerOpener(),
            onDismiss = { showAllTrailers = false },
        )
    }

    Scaffold(
        containerColor = pageColor,
        topBar = {
            DetailsToolbar(
                state = state,
                iconColor = iconColor,
                containerColor = pageColor.copy(alpha = 1f - backdropVisibility),
                onBackClick = actions.onBackClick,
                onGalleryClick = actions.onGalleryClick,
            )
        },
    ) { paddingValues ->
        DetailsBody(
            state = state,
            actions = actions,
            palette = palette,
            onPaletteGenerated = { palette = it },
            onHeaderClick = { fullRead = state.title to state.overview },
            onReviewClick = { fullRead = it.author to it.content },
            onAllTrailersClick = { showAllTrailers = true },
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = paddingValues.calculateBottomPadding()),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailsToolbar(
    state: DetailsUiState,
    iconColor: Color,
    containerColor: Color,
    onBackClick: () -> Unit,
    onGalleryClick: () -> Unit,
) {
    val share = rememberSharer()
    val shareTitle = stringResource(Res.string.share_with)
    // Circles behind the icons while they sit over the backdrop.
    val buttonColors = IconButtonDefaults.iconButtonColors(
        containerColor = if (containerColor.alpha < 0.5f) Color.Black.copy(alpha = 0.35f) else Color.Transparent,
    )

    CenterAlignedTopAppBar(
        title = {},
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(48.dp),
                colors = buttonColors,
            ) {
                Icon(
                    FilmyIcons.ArrowBack,
                    contentDescription = stringResource(DesignRes.string.back),
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        actions = {
            IconButton(onClick = onGalleryClick, modifier = Modifier.size(48.dp), colors = buttonColors) {
                Icon(
                    FilmyIcons.PhotoLibrary,
                    contentDescription = stringResource(Res.string.photos),
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(
                onClick = { share(state.shareText(), shareTitle) },
                modifier = Modifier
                    .padding(start = 16.dp, end = 8.dp)
                    .size(48.dp),
                colors = buttonColors,
            ) {
                Icon(
                    painterResource(Res.drawable.twotone_share_24),
                    contentDescription = stringResource(Res.string.share),
                    tint = iconColor,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            titleContentColor = iconColor,
            navigationIconContentColor = iconColor,
            actionIconContentColor = iconColor,
        ),
    )
}

// IMDb uses the same /title/{id}/ link for movies and shows.
private fun DetailsUiState.shareText(): String {
    val link = imdbId?.let { "\nhttps://www.imdb.com/title/$it" }.orEmpty()
    return "*$title*\n$tagline$link\n"
}

@Composable
private fun DetailsBody(
    state: DetailsUiState,
    actions: DetailsActions,
    palette: PosterPalette?,
    onPaletteGenerated: (PosterPalette) -> Unit,
    onHeaderClick: () -> Unit,
    onReviewClick: (ReviewItem) -> Unit,
    onAllTrailersClick: () -> Unit,
    modifier: Modifier,
) {
    val openTrailer = rememberTrailerOpener()
    val uriHandler = LocalUriHandler.current
    val isTv = state.type == MediaType.TV

    Column(modifier = modifier) {
        DetailsHeader(
            state = state,
            palette = palette,
            onPaletteGenerated = onPaletteGenerated,
            onHeaderClick = onHeaderClick,
        )

        Column(modifier = Modifier.padding(16.dp)) {
            state.watchProviders?.let {
                WatchProvidersSection(watchProviders = it, cardColor = palette.cardTint(isDarkTheme()))
            }

            ActionsCard(
                state = state,
                palette = palette,
                onWatchedToggle = actions.onWatchedToggle,
                onWatchlistToggle = actions.onWatchlistToggle,
                onRateClick = actions.onRateClick,
                onAddToListClick = actions.onAddToListClick,
            )

            TrailersSection(
                videos = state.videos,
                palette = palette,
                onTrailerClick = openTrailer,
                onPlusMoreClick = onAllTrailersClick,
            )

            state.collection?.let { collection ->
                CollectionTeaserRow(
                    name = collection.name,
                    palette = palette,
                    onClick = { actions.onFranchiseClick(collection.id, collection.name) },
                )
            }

            RatingsSection(ratings = state.ratings, palette = palette)

            AwardsAndBoxOfficeCard(
                awards = state.awards,
                budget = state.budget,
                revenue = state.revenue,
                palette = palette,
            )

            KeywordsSection(keywords = state.keywords, onKeywordClick = actions.onKeywordClick)

            if (isTv) SeasonsSection(seasons = state.seasons, onSeasonClick = actions.onSeasonClick)

            val credits = state.credits
            CastSection(
                cast = credits?.cast.orEmpty(),
                onPersonClick = actions.onPersonClick,
                onViewAllClick = actions.onCastCrewClick,
            )
            CrewSection(
                crew = credits?.crew.orEmpty(),
                onPersonClick = actions.onPersonClick,
                onViewAllClick = actions.onCastCrewClick,
            )
            ReviewsSection(
                reviews = state.reviews,
                onReviewClick = onReviewClick,
                onViewAllClick = actions.onReviewsClick,
            )
            SuggestionsSection(
                title = stringResource(if (isTv) Res.string.similar_shows else Res.string.similar),
                titles = state.similar,
                onTitleClick = { actions.onTitleClick(it.id, it.type) },
            )
            SuggestionsSection(
                title = stringResource(if (isTv) Res.string.recommendations else Res.string.recommended),
                titles = state.recommendations,
                onTitleClick = { actions.onTitleClick(it.id, it.type) },
            )

            ExternalLinksSection(
                homepage = state.homepage,
                imdbId = state.imdbId,
                facebookId = state.externalIds?.facebookId,
                instagramId = state.externalIds?.instagramId,
                twitterId = state.externalIds?.twitterId,
                onLinkClick = uriHandler::openUri,
            )
        }
    }
}
