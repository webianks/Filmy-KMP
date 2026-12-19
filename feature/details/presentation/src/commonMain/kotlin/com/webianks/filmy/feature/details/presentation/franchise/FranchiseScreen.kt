package com.webianks.filmy.feature.details.presentation.franchise

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.resources.list_empty
import com.webianks.filmy.core.ui.component.PreviewList
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.presentation.FranchiseViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

// The movies in a franchise, which TMDB calls a collection.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FranchiseScreen(
    franchiseId: Int,
    title: String,
    onMovieClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: FranchiseViewModel = koinViewModel(key = "franchise/$franchiseId") {
        parametersOf(
            franchiseId
        )
    },
) {
    val franchise by viewModel.franchise.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val movies = franchise?.parts.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = franchise?.name ?: title,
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

            movies.isEmpty() -> Box(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(DesignRes.string.list_empty))
            }

            else -> PreviewList(
                modifier = Modifier
                    .padding(paddingValues)
                    .padding(top = 16.dp),
                items = movies.size,
            ) { index ->
                val movie = movies[index]
                FranchiseMovieItem(movie = movie, onClick = { onMovieClick(movie.id) })
            }
        }
    }
}

@Composable
private fun FranchiseMovieItem(
    movie: RelatedTitle,
    onClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    ) {
        Column(
            modifier = Modifier
                .clickable(onClick = onClick, role = Role.Button)
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(corner = CornerSize(8.dp))),
                contentScale = ContentScale.Crop,
                model = "https://image.tmdb.org/t/p/w500${movie.posterPath.orEmpty()}",
                contentDescription = null,
            )
            Text(
                modifier = Modifier.padding(top = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                text = movie.title,
            )
            Text(
                modifier = Modifier.padding(top = 4.dp).alpha(0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                text = movie.releaseDate?.let(::formatReleaseDate).orEmpty(),
            )
        }
    }
}
