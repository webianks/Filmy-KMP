package com.webianks.filmy.feature.account.presentation.lists

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.resources.list_empty
import com.webianks.filmy.core.designsystem.resources.poster_error_placeholder
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.model.UserListItem
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.component.PreviewList
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.account.presentation.ListDetailsViewModel
import com.webianks.filmy.feature.account.presentation.resources.Res
import com.webianks.filmy.feature.account.presentation.resources.cancel
import com.webianks.filmy.feature.account.presentation.resources.cd_open_details
import com.webianks.filmy.feature.account.presentation.resources.remove
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
fun ListDetailsScreen(
    listId: Int,
    title: String,
    onItemClick: (id: Int, type: MediaType) -> Unit,
    onBackClick: () -> Unit,
    viewModel: ListDetailsViewModel = koinViewModel(key = "list/$listId") { parametersOf(listId) },
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    var itemToRemove by remember { mutableStateOf<UserListItem?>(null) }

    // The ViewModel loads once; coming back from a title reloads, in case it left this list.
    var hasBeenShown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (hasBeenShown) viewModel.load() else hasBeenShown = true
    }

    ListDetailsContent(
        title = title,
        items = items,
        isLoading = isLoading,
        onItemClick = { onItemClick(it.id, it.type) },
        onItemLongClick = { itemToRemove = it },
        onBackClick = onBackClick
    )

    itemToRemove?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToRemove = null },
            title = { Text(stringResource(Res.string.remove)) },
            text = { Text(item.title) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeItem(item)
                    itemToRemove = null
                }) {
                    Text(stringResource(Res.string.remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToRemove = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailsContent(
    title: String,
    items: List<UserListItem>,
    isLoading: Boolean,
    onItemClick: (UserListItem) -> Unit,
    onItemLongClick: (UserListItem) -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(FilmyIcons.ArrowBack, contentDescription = stringResource(DesignRes.string.back))
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                LoadingWidget(modifier = Modifier.padding(paddingValues).fillMaxSize())
            }

            items.isEmpty() -> {
                Box(
                    modifier = Modifier.padding(paddingValues).fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(DesignRes.string.list_empty))
                }
            }

            else -> {
                PreviewList(
                    modifier = Modifier
                        .padding(paddingValues)
                        .padding(top = 16.dp),
                    items = items.size
                ) { index ->
                    val item = items[index]
                    ListEntry(
                        item = item,
                        onClick = { onItemClick(item) },
                        onLongClick = { onItemLongClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ListEntry(
    item: UserListItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(corner = CornerSize(8.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .combinedClickable(
                    onClick = onClick,
                    onClickLabel = stringResource(Res.string.cd_open_details),
                    onLongClick = onLongClick,
                    onLongClickLabel = stringResource(Res.string.remove),
                    role = Role.Button
                )
                .semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(corner = CornerSize(8.dp))),
                contentScale = ContentScale.Crop,
                model = ImageConfig.BASE_URL + item.posterPath.orEmpty(),
                contentDescription = null,
                error = painterResource(DesignRes.drawable.poster_error_placeholder)
            )
            Text(
                modifier = Modifier.padding(top = 8.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                text = item.title
            )
            Text(
                modifier = Modifier.padding(top = 4.dp).alpha(0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                text = item.releaseDate?.let(::formatReleaseDate).orEmpty()
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListDetailsContentPreview() {
    FilmyTheme {
        ListDetailsContent(
            title = "Weekend watch",
            items = listOf(
                UserListItem(550, MediaType.MOVIE, "Fight Club", posterPath = null, releaseDate = "1999-10-15"),
                UserListItem(1396, MediaType.TV, "Breaking Bad", posterPath = null, releaseDate = "2008-01-20"),
                UserListItem(27205, MediaType.MOVIE, "Inception", posterPath = null, releaseDate = "2010-07-16"),
            ),
            isLoading = false,
            onItemClick = {},
            onItemLongClick = {},
            onBackClick = {}
        )
    }
}
