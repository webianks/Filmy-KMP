package com.webianks.filmy.feature.details.presentation.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.resources.close
import com.webianks.filmy.core.designsystem.resources.list_empty
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.component.PreviewList
import com.webianks.filmy.feature.details.presentation.GalleryViewModel
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.backdrops
import com.webianks.filmy.feature.details.presentation.resources.cd_gallery_backdrop
import com.webianks.filmy.feature.details.presentation.resources.cd_gallery_poster
import com.webianks.filmy.feature.details.presentation.resources.photos
import com.webianks.filmy.feature.details.presentation.resources.posters
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    mediaId: Int,
    type: MediaType,
    onBackClick: () -> Unit,
    viewModel: GalleryViewModel = koinViewModel(key = "gallery/$type/$mediaId") {
        parametersOf(
            mediaId,
            type
        )
    },
) {
    val images by viewModel.images.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var fullScreenIndex by remember { mutableStateOf<Int?>(null) }

    val currentList =
        if (selectedTab == 0) images?.backdrops.orEmpty() else images?.posters.orEmpty()

    fullScreenIndex?.let { index ->
        FullScreenImagePager(
            paths = currentList,
            startIndex = index,
            onDismiss = { fullScreenIndex = null },
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.photos)) },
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
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when {
                isLoading -> LoadingWidget(modifier = Modifier.fillMaxSize())
                currentList.isEmpty() && images != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(DesignRes.string.list_empty))
                    }
                }

                else -> {
                    PreviewList(
                        modifier = Modifier.fillMaxSize().padding(top = 12.dp),
                        items = currentList.size,
                        header = {
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                SegmentedButton(
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                ) { Text(stringResource(Res.string.backdrops)) }
                                SegmentedButton(
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                ) { Text(stringResource(Res.string.posters)) }
                            }
                        },
                    ) { index ->
                        val imageDescription = if (selectedTab == 0) {
                            stringResource(Res.string.cd_gallery_backdrop, index + 1)
                        } else {
                            stringResource(Res.string.cd_gallery_poster, index + 1)
                        }
                        AsyncImage(
                            model = ImageConfig.BASE_URL + currentList[index],
                            contentDescription = imageDescription,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(if (selectedTab == 0) 16f / 9f else 2f / 3f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable(role = Role.Button) { fullScreenIndex = index },
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullScreenImagePager(
    paths: List<String>,
    startIndex: Int,
    onDismiss: () -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = startIndex) { paths.size }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            ZoomableImage(imageUrl = ImageConfig.ORIGINAL_URL + paths[page])
        }

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .statusBarsPadding()
                .padding(8.dp),
        ) {
            Icon(
                imageVector = FilmyIcons.ArrowBack,
                contentDescription = stringResource(DesignRes.string.close),
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun ZoomableImage(imageUrl: String) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 5f)
        scale = newScale
        if (newScale > 1f) {
            offsetX += panChange.x
            offsetY += panChange.y
        } else {
            // Snap back to centered once zoomed out, so the pager's own
            // swipe isn't fighting a leftover pan offset next time in.
            offsetX = 0f
            offsetY = 0f
        }
    }

    AsyncImage(
        model = imageUrl,
        contentDescription = null,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offsetX,
                translationY = offsetY,
            )
            .transformable(
                state = transformableState,
                // Only claim the pan gesture once actually zoomed in -
                // otherwise a plain horizontal drag at 1x is a page swipe,
                // and this modifier must not steal it from HorizontalPager.
                canPan = { scale > 1f },
            ),
        contentScale = ContentScale.Fit,
    )
}
