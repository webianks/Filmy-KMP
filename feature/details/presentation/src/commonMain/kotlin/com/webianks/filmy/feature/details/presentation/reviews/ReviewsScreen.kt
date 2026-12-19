package com.webianks.filmy.feature.details.presentation.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.FullReadSheet
import com.webianks.filmy.feature.details.presentation.MediaDetailsViewModel
import com.webianks.filmy.feature.details.presentation.ReviewItem
import com.webianks.filmy.feature.details.presentation.component.ReviewCard
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.no_reviews_found
import com.webianks.filmy.feature.details.presentation.resources.reviews
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    mediaId: Int,
    type: MediaType,
    title: String,
    onBackClick: () -> Unit,
    viewModel: MediaDetailsViewModel = koinViewModel(key = "details/$type/$mediaId") {
        parametersOf(
            mediaId,
            type
        )
    },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isError by viewModel.isError.collectAsStateWithLifecycle()
    var fullRead by remember { mutableStateOf<ReviewItem?>(null) }

    fullRead?.let { review ->
        FullReadSheet(
            title = review.author,
            content = review.content,
            onDismiss = { fullRead = null },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(Res.string.reviews),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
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
        val reviews = state?.reviews
        when {
            reviews == null && !isError -> Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            reviews.isNullOrEmpty() -> Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(Res.string.no_reviews_found))
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(reviews, key = { it.id }) { review ->
                    ReviewCard(review) { fullRead = review }
                }
            }
        }
    }
}
