package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.Add
import com.webianks.filmy.core.designsystem.icon.AddCircleOutline
import com.webianks.filmy.core.designsystem.icon.CheckCircle
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.UserList
import com.webianks.filmy.core.ui.component.CreateListDialog
import com.webianks.filmy.feature.details.presentation.resources.cancel
import com.webianks.filmy.feature.details.presentation.resources.create_new_list
import com.webianks.filmy.feature.details.presentation.MediaDetailsViewModel
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.add_to_list
import com.webianks.filmy.feature.details.presentation.resources.list_item_count
import com.webianks.filmy.feature.details.presentation.resources.lists_relogin_required_message
import com.webianks.filmy.feature.details.presentation.resources.loading_lists
import com.webianks.filmy.feature.details.presentation.resources.login_now
import com.webianks.filmy.feature.details.presentation.resources.login_required_add_to_list_message
import com.webianks.filmy.feature.details.presentation.resources.login_required_title
import com.webianks.filmy.feature.details.presentation.resources.no_lists_yet
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// The list picker when the user can manage lists, else a sign-in prompt that turns into the
// picker once signing in finishes. Composed only while open.
@Composable
internal fun AddToListFlow(
    viewModel: MediaDetailsViewModel,
    onSignInClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    val canManageLists by viewModel.canManageLists.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    if (canManageLists) {
        val userLists by viewModel.userLists.collectAsStateWithLifecycle()
        val listMembership by viewModel.listMembership.collectAsStateWithLifecycle()
        val isLoading by viewModel.userListsLoading.collectAsStateWithLifecycle()
        val pendingListIds by viewModel.pendingListIds.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) { viewModel.loadUserLists() }

        AddToListSheet(
            lists = userLists,
            membership = listMembership,
            pendingListIds = pendingListIds,
            isLoading = isLoading,
            onToggle = viewModel::toggleListMembership,
            onCreateList = viewModel::createList,
            onDismiss = onDismiss,
        )
    } else {
        // Someone signed in before lists could hold shows needs to sign in once more.
        LoginRequiredDialog(
            message = stringResource(
                if (isLoggedIn) Res.string.lists_relogin_required_message
                else Res.string.login_required_add_to_list_message,
            ),
            onLogin = onSignInClick,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun LoginRequiredDialog(message: String, onLogin: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.login_required_title), style = MaterialTheme.typography.titleLarge) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onLogin) { Text(stringResource(Res.string.login_now)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddToListSheet(
    lists: List<UserList>,
    membership: Map<Int, Boolean>,
    pendingListIds: Set<Int>,
    isLoading: Boolean,
    onToggle: (listId: Int) -> Unit,
    onCreateList: (name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        AddToListContent(
            lists = lists,
            membership = membership,
            pendingListIds = pendingListIds,
            isLoading = isLoading,
            onToggle = onToggle,
            onCreateList = onCreateList,
        )
    }
}

// A list has no membership entry until TMDB says whether the title is in it. Until then, and
// while a change to it is on its way, its row shows a spinner and can't be toggled.
@Composable
private fun AddToListContent(
    lists: List<UserList>,
    membership: Map<Int, Boolean>,
    pendingListIds: Set<Int>,
    isLoading: Boolean,
    onToggle: (listId: Int) -> Unit,
    onCreateList: (name: String) -> Unit,
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = stringResource(Res.string.add_to_list),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 16.dp),
        )

        when {
            isLoading -> {
                val loadingLabel = stringResource(Res.string.loading_lists)
                LoadingWidget(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .semantics { contentDescription = loadingLabel },
                )
            }

            lists.isEmpty() -> Text(
                text = stringResource(Res.string.no_lists_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp),
            )

            // Capped so a long run of lists scrolls inside the sheet and the button stays in reach.
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(lists, key = { it.id }) { list ->
                    val isMember = membership[list.id]
                    ListToggleRow(
                        list = list,
                        isMember = isMember,
                        isBusy = isMember == null || list.id in pendingListIds,
                        onToggle = { onToggle(list.id) },
                    )
                }
            }
        }

        FilledTonalButton(
            onClick = { showCreateDialog = true },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
        ) {
            Icon(FilmyIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(Res.string.create_new_list))
        }
    }

    if (showCreateDialog) {
        CreateListDialog(
            onCreate = { name ->
                onCreateList(name)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }
}

@Composable
private fun ListToggleRow(
    list: UserList,
    isMember: Boolean?,
    isBusy: Boolean,
    onToggle: () -> Unit,
) {
    val selected = isMember == true
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "list_row_color",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .toggleable(
                value = selected,
                enabled = !isBusy,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = list.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(Res.plurals.list_item_count, list.itemCount, list.itemCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Crossfade(targetState = if (isBusy) null else isMember, label = "list_row_state") { state ->
                when (state) {
                    null -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    true -> Icon(FilmyIcons.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    false -> Icon(
                        FilmyIcons.AddCircleOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddToListContentPreview() {
    FilmyTheme {
        AddToListContent(
            lists = listOf(
                UserList(id = 1, name = "Weekend watch", description = null, itemCount = 12, posterPath = null),
                UserList(id = 2, name = "Shows to finish", description = null, itemCount = 1, posterPath = null),
                UserList(id = 3, name = "Rewatch someday", description = null, itemCount = 0, posterPath = null),
            ),
            membership = mapOf(1 to true, 2 to false),
            pendingListIds = emptySet(),
            isLoading = false,
            onToggle = {},
            onCreateList = {},
        )
    }
}
