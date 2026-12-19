package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.poster_error_placeholder
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.feature.details.presentation.DetailsUiState
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.cd_read_full_overview
import com.webianks.filmy.feature.details.presentation.resources.runtime_hours_minutes
import com.webianks.filmy.feature.details.presentation.resources.runtime_minutes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private const val BACKDROP_URL = "https://image.tmdb.org/t/p/w1280"
private const val BACKDROP_ROTATION_INTERVAL_MS = 6000L
private const val BACKDROP_CROSSFADE_DURATION_MS = 1200
private const val BACKDROP_ZOOM_TARGET_SCALE = 1.12f

@Composable
internal fun DetailsHeader(
    state: DetailsUiState,
    palette: PosterPalette?,
    onPaletteGenerated: (PosterPalette) -> Unit,
    onHeaderClick: () -> Unit,
) {
    val density = LocalDensity.current
    var posterTop by remember { mutableStateOf(135.dp) }

    var isPosterLoaded by remember { mutableStateOf(false) }
    val tiltAnim = remember { Animatable(0f) }
    val shineAnim = remember { Animatable(0f) }
    var isAnimating by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val playAnimation = {
        if (!isAnimating) {
            isAnimating = true
            coroutineScope.launch {
                shineAnim.snapTo(0f)
                val tilt = launch {
                    tiltAnim.animateTo(15f, tween(300, easing = FastOutLinearInEasing))
                    tiltAnim.animateTo(0f, tween(500, easing = LinearOutSlowInEasing))
                }
                val shine = launch {
                    shineAnim.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
                }
                tilt.join()
                shine.join()
                isAnimating = false
            }
        }
    }

    LaunchedEffect(isPosterLoaded) {
        if (isPosterLoaded) {
            delay(150)
            playAnimation()
        }
    }

    val bannerUrls = remember(state.backdropPath, state.posterPath, state.backdropImages) {
        val main = state.backdropPath ?: state.posterPath
        val extra = state.backdropImages.filter { it != main }
        (listOfNotNull(main) + extra).distinct().map { BACKDROP_URL + it }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        HeaderBackdrop(
            bannerUrls = bannerUrls,
            palette = palette,
            onPaletteGenerated = onPaletteGenerated,
        )

        HeaderInfoCard(
            state = state,
            palette = palette,
            onHeaderClick = onHeaderClick,
            onBottomPositionCalculated = { bottom ->
                posterTop = 220.dp + with(density) { bottom.toDp() } - 180.dp
            },
        )

        HeaderPoster(
            posterUrl = ImageConfig.BASE_URL + state.posterPath.orEmpty(),
            posterTop = posterTop,
            tiltAnimValue = tiltAnim.value,
            shineAnimValue = shineAnim.value,
            onPosterLoaded = { isPosterLoaded = true },
            onClick = playAnimation,
        )
    }
}

@Composable
private fun HeaderBackdrop(
    bannerUrls: List<String>,
    palette: PosterPalette?,
    onPaletteGenerated: (PosterPalette) -> Unit,
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var hasGeneratedPalette by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(bannerUrls) {
        if (bannerUrls.size <= 1) return@LaunchedEffect
        while (true) {
            delay(BACKDROP_ROTATION_INTERVAL_MS)
            currentIndex = (currentIndex + 1) % bannerUrls.size
        }
    }

    val currentUrl = bannerUrls.getOrNull(currentIndex) ?: bannerUrls.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .clipToBounds(),
    ) {
        Crossfade(
            targetState = currentUrl,
            animationSpec = tween(BACKDROP_CROSSFADE_DURATION_MS),
            label = "backdrop_crossfade",
        ) { url ->
            // Each banner slowly zooms in for as long as it's shown, starting again at 1x.
            val zoomScale = remember(url) { Animatable(1f) }
            LaunchedEffect(url) {
                zoomScale.snapTo(1f)
                zoomScale.animateTo(
                    targetValue = BACKDROP_ZOOM_TARGET_SCALE,
                    animationSpec = tween(BACKDROP_ROTATION_INTERVAL_MS.toInt(), easing = LinearEasing),
                )
            }

            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoomScale.value
                        scaleY = zoomScale.value
                    },
                contentScale = ContentScale.Crop,
                onSuccess = { imageState ->
                    // Only the first backdrop colours the page, so later ones don't shift it.
                    if (hasGeneratedPalette) return@AsyncImage
                    hasGeneratedPalette = true
                    scope.launch { posterPalette(imageState.result.image)?.let(onPaletteGenerated) }
                },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background((palette?.darkVibrant ?: Color.Black).copy(alpha = 0.3f)),
        )
    }
}

@Composable
private fun HeaderInfoCard(
    state: DetailsUiState,
    palette: PosterPalette?,
    onHeaderClick: () -> Unit,
    onBottomPositionCalculated: (Float) -> Unit,
) {
    val bodyColor = palette?.vibrantBodyText ?: Color.Unspecified
    val runtimeText = state.runtimeMinutes?.let { minutes ->
        if (state.type == MediaType.TV) {
            stringResource(Res.string.runtime_minutes, minutes)
        } else {
            stringResource(Res.string.runtime_hours_minutes, minutes / 60, minutes % 60)
        }
    }.orEmpty()
    val separator = if (runtimeText.isNotEmpty()) " • " else ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 220.dp)
            .padding(horizontal = 8.dp)
            .clickable(
                onClickLabel = stringResource(Res.string.cd_read_full_overview),
                role = Role.Button,
                onClick = onHeaderClick,
            )
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = palette?.vibrant ?: MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 156.dp, top = 16.dp, end = 16.dp)
                    .onGloballyPositioned { coords ->
                        onBottomPositionCalculated(coords.positionInParent().y + coords.size.height)
                    },
            ) {
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                    ),
                    color = palette?.vibrantTitleText ?: Color.Unspecified,
                )

                if (state.genres.isNotEmpty()) {
                    Text(
                        text = state.genres,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.alpha(if (palette != null) 1f else 0.6f),
                        color = bodyColor,
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val certification = state.certification
                    if (!certification.isNullOrEmpty()) {
                        val badgeContentColor = palette?.vibrantBodyText
                            ?: MaterialTheme.colorScheme.onSecondaryContainer
                        Surface(
                            color = badgeContentColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(end = 6.dp),
                        ) {
                            Text(
                                text = certification,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeContentColor,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }

                    if (runtimeText.isNotEmpty()) {
                        Text(
                            text = runtimeText,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.alpha(if (palette != null) 1f else 0.6f),
                            color = bodyColor,
                        )
                    }

                    if (state.releaseDate.isNotEmpty()) {
                        // Narrow screens can't fit "15 Mar 2026" beside the poster, so they show the year.
                        var showYearOnly by remember(state.releaseDate) { mutableStateOf(false) }
                        Text(
                            text = separator + if (showYearOnly && state.releaseYear.isNotEmpty()) {
                                state.releaseYear
                            } else {
                                state.releaseDate
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            onTextLayout = { result ->
                                if (!showYearOnly && result.hasVisualOverflow) showYearOnly = true
                            },
                            modifier = Modifier.alpha(if (palette != null) 1f else 0.6f),
                            color = bodyColor,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (state.tagline.isNotEmpty()) {
                Text(
                    text = state.tagline,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .alpha(if (palette != null) 1f else 0.8f),
                    color = bodyColor,
                )
            }

            if (state.overview.isNotEmpty()) {
                Text(
                    text = state.overview,
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 3,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp)
                        .alpha(if (palette != null) 1f else 0.7f),
                    color = bodyColor,
                )
            }
        }
    }
}

@Composable
private fun HeaderPoster(
    posterUrl: String,
    posterTop: Dp,
    tiltAnimValue: Float,
    shineAnimValue: Float,
    onPosterLoaded: () -> Unit,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    Card(
        modifier = Modifier
            .padding(start = 24.dp, top = posterTop)
            .graphicsLayer {
                cameraDistance = 12f * density.density
                rotationY = tiltAnimValue
                rotationX = -tiltAnimValue * 0.2f
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            // The tap only replays the shine, and the header card already announces the title.
            .clearAndSetSemantics {},
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(modifier = Modifier.size(120.dp, 180.dp)) {
            AsyncImage(
                model = posterUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                error = painterResource(DesignRes.drawable.poster_error_placeholder),
                onSuccess = { onPosterLoaded() },
                onError = { onPosterLoaded() },
            )

            if (shineAnimValue in 0.01f..0.99f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val offset = (shineAnimValue * 2f) - 0.5f
                    val startX = w * offset
                    val startY = h * offset
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.4f), Color.Transparent),
                            start = Offset(startX, startY),
                            end = Offset(startX + w * 0.5f, startY + h * 0.5f),
                        ),
                    )
                }
            }
        }
    }
}
