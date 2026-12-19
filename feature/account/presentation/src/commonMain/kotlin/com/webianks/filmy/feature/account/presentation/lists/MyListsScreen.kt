package com.webianks.filmy.feature.account.presentation.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.Add
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.resources.list_empty
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.ui.component.CreateListDialog
import com.webianks.filmy.feature.account.presentation.LoginViewModel
import com.webianks.filmy.feature.account.presentation.MyListsViewModel
import com.webianks.filmy.feature.account.presentation.resources.Res
import com.webianks.filmy.feature.account.presentation.signin.rememberSignInLauncher
import com.webianks.filmy.feature.account.presentation.resources.cancel
import com.webianks.filmy.feature.account.presentation.resources.cd_open_details
import com.webianks.filmy.feature.account.presentation.resources.create_new_list
import com.webianks.filmy.feature.account.presentation.resources.delete_list_confirmation
import com.webianks.filmy.feature.account.presentation.resources.list_item_count
import com.webianks.filmy.feature.account.presentation.resources.list_more_items
import com.webianks.filmy.feature.account.presentation.resources.lists_login_required_message
import com.webianks.filmy.feature.account.presentation.resources.lists_relogin_required_message
import com.webianks.filmy.feature.account.presentation.resources.login_now
import com.webianks.filmy.feature.account.presentation.resources.my_lists
import com.webianks.filmy.feature.account.presentation.resources.no_lists_yet
import com.webianks.filmy.feature.account.presentation.resources.remove
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
fun MyListsScreen(
    onListClick: (id: Int, name: String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: MyListsViewModel = koinViewModel(),
    loginViewModel: LoginViewModel = koinViewModel(),
) {
    val lists by viewModel.userLists.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val itemPreviews by viewModel.itemPreviews.collectAsStateWithLifecycle()
    val profile by loginViewModel.profile.collectAsStateWithLifecycle()
    val canManageLists by loginViewModel.canManageLists.collectAsStateWithLifecycle()
    val startSignIn = rememberSignInLauncher(loginViewModel)

    var showCreateDialog by remember { mutableStateOf(false) }
    var listToDelete by remember { mutableStateOf<UserList?>(null) }

    // Signing in from here shows the lists without leaving the screen.
    LaunchedEffect(profile, canManageLists) {
        if (profile != null && canManageLists == true) {
            viewModel.loadLists()
        }
    }

    if (profile == null || canManageLists == false) {
        LoggedOutContent(
            message = stringResource(
                if (profile != null) Res.string.lists_relogin_required_message
                else Res.string.lists_login_required_message
            ),
            onLoginClick = startSignIn,
            onBackClick = onBackClick
        )
    } else {
        MyListsContent(
            lists = lists,
            itemPreviews = itemPreviews,
            isLoading = isLoading || canManageLists == null,
            onListClick = onListClick,
            onCreateClick = { showCreateDialog = true },
            onListLongClick = { listToDelete = it },
            onBackClick = onBackClick
        )
    }

    if (showCreateDialog) {
        CreateListDialog(
            onCreate = { name ->
                viewModel.createList(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    listToDelete?.let { list ->
        AlertDialog(
            onDismissRequest = { listToDelete = null },
            title = {
                Text(
                    stringResource(Res.string.delete_list_confirmation),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = { Text(list.name) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteList(list.id)
                    listToDelete = null
                }) {
                    Text(stringResource(Res.string.remove))
                }
            },
            dismissButton = {
                TextButton(onClick = { listToDelete = null }) {
                    Text(stringResource(Res.string.cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MyListsContent(
    lists: List<UserList>,
    itemPreviews: Map<Int, List<String>>,
    isLoading: Boolean,
    onListClick: (id: Int, name: String) -> Unit,
    onCreateClick: () -> Unit,
    onListLongClick: (UserList) -> Unit,
    onBackClick: () -> Unit,
) {
    val gridState = rememberLazyStaggeredGridState()
    // The button shrinks to its icon once the cards scroll, to stay out of their way.
    val isAtTop by remember {
        derivedStateOf { gridState.firstVisibleItemIndex == 0 && gridState.firstVisibleItemScrollOffset == 0 }
    }

    Scaffold(
        topBar = { ListsTopBar(onBackClick) },
        floatingActionButton = {
            if (!isLoading) {
                SmallExtendedFloatingActionButton(
                    text = { Text(stringResource(Res.string.create_new_list)) },
                    icon = {
                        Icon(
                            FilmyIcons.Add,
                            contentDescription = if (isAtTop) null else stringResource(Res.string.create_new_list)
                        )
                    },
                    onClick = onCreateClick,
                    expanded = isAtTop
                )
            }
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                LoadingWidget(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                )
            }

            lists.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(Res.string.no_lists_yet),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
                    state = gridState,
                    modifier = Modifier
                        .padding(paddingValues)
                        .fillMaxSize(),
                    // Bottom room so the last cards can scroll clear of the button.
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp
                ) {
                    items(lists, key = { it.id }) { list ->
                        ListCard(
                            list = list,
                            previewTitles = itemPreviews[list.id],
                            onClick = { onListClick(list.id, list.name) },
                            onLongClick = { onListLongClick(list) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListsTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(Res.string.my_lists)) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(FilmyIcons.ArrowBack, contentDescription = stringResource(DesignRes.string.back))
            }
        }
    )
}

@Composable
private fun LoggedOutContent(
    message: String,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(topBar = { ListsTopBar(onBackClick) }) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onLoginClick) {
                Text(stringResource(Res.string.login_now))
            }
        }
    }
}

// A list's name, its first few titles and how many it holds; previewTitles is null while loading.
@Composable
private fun ListCard(
    list: UserList,
    previewTitles: List<String>?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val itemCount = list.itemCount
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .combinedClickable(
                onClick = onClick,
                onClickLabel = stringResource(Res.string.cd_open_details),
                onLongClick = onLongClick,
                onLongClickLabel = stringResource(Res.string.remove),
                role = Role.Button
            )
            .semantics(mergeDescendants = true) {}
            .padding(16.dp)
    ) {
        Text(
            text = list.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        if (itemCount == 0) {
            Text(
                text = stringResource(DesignRes.string.list_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            return@Column
        }

        if (!previewTitles.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            previewTitles.forEach { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            val remaining = itemCount - previewTitles.size
            if (remaining > 0) {
                Text(
                    text = stringResource(Res.string.list_more_items, remaining),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Text(
            text = pluralStringResource(Res.plurals.list_item_count, itemCount, itemCount),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

private fun previewList(id: Int, name: String, itemCount: Int) =
    UserList(id = id, name = name, description = null, itemCount = itemCount, posterPath = null)

@Preview(showBackground = true)
@Composable
fun MyListsContentPreview() {
    FilmyTheme {
        MyListsContent(
            lists = listOf(
                previewList(1, "Weekend watch", 12),
                previewList(2, "Shows to finish", 3),
                previewList(3, "Rewatch someday", 0),
                previewList(4, "Christopher Nolan, ranked", 2),
                previewList(5, "Still loading", 7),
                previewList(6, "Just the one", 1),
            ),
            itemPreviews = mapOf(
                1 to listOf("Fight Club", "Inception", "Breaking Bad", "The Grand Budapest Hotel"),
                2 to listOf("Severance", "The Bear", "Dark"),
                4 to listOf("The Prestige", "Interstellar"),
                6 to listOf("Paddington 2")
            ),
            isLoading = false,
            onListClick = { _, _ -> },
            onCreateClick = {},
            onListLongClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MyListsReloginPreview() {
    FilmyTheme {
        LoggedOutContent(
            message = stringResource(Res.string.lists_relogin_required_message),
            onLoginClick = {},
            onBackClick = {}
        )
    }
}
