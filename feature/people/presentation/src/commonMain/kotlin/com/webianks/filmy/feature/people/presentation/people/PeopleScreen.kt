package com.webianks.filmy.feature.people.presentation.people

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.ui.component.PaginatedPreviewList
import com.webianks.filmy.core.ui.toUserMessage
import com.webianks.filmy.feature.people.domain.Person
import com.webianks.filmy.feature.people.presentation.PeopleViewModel
import com.webianks.filmy.feature.people.presentation.component.PersonItem
import com.webianks.filmy.feature.people.presentation.component.personRoleLabel
import com.webianks.filmy.feature.people.presentation.resources.Res
import com.webianks.filmy.feature.people.presentation.resources.no_people_found
import com.webianks.filmy.feature.people.presentation.resources.popular_people_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeopleScreen(
    onPersonClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PeopleViewModel = koinViewModel(),
) {
    val people = viewModel.people.collectAsLazyPagingItems()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.popular_people_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(FilmyIcons.ArrowBack, contentDescription = stringResource(DesignRes.string.back))
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            PeopleContent(people = people, onPersonClick = onPersonClick)
        }
    }
}

@Composable
private fun PeopleContent(
    people: LazyPagingItems<Person>,
    onPersonClick: (Int) -> Unit,
) {
    when (val state = people.loadState.refresh) {
        is LoadState.Loading -> LoadingWidget(modifier = Modifier.fillMaxSize())

        is LoadState.Error -> ErrorWidget(
            modifier = Modifier.fillMaxSize(),
            message = stringResource(state.error.toUserMessage()),
            onRetryClick = { people.retry() },
        )

        else -> if (
            people.itemCount == 0 &&
            people.loadState.append is LoadState.NotLoading &&
            people.loadState.append.endOfPaginationReached
        ) {
            ErrorWidget(
                modifier = Modifier.fillMaxSize(),
                message = stringResource(Res.string.no_people_found),
                onRetryClick = { people.refresh() },
            )
        } else {
            PaginatedPreviewList(
                modifier = Modifier.fillMaxSize(),
                items = people,
            ) { person ->
                PersonItem(
                    name = person.name,
                    role = person.knownForDepartment?.takeIf { it.isNotBlank() }?.let { personRoleLabel(it) },
                    profilePath = person.profilePath,
                    onClick = { onPersonClick(person.id) },
                )
            }
        }
    }
}
