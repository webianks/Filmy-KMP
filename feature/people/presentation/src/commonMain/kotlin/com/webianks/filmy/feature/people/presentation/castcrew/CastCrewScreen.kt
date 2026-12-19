package com.webianks.filmy.feature.people.presentation.castcrew

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.component.ErrorWidget
import com.webianks.filmy.core.designsystem.component.LoadingWidget
import com.webianks.filmy.core.designsystem.icon.ArrowBack
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.resources.back
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.CastMember
import com.webianks.filmy.core.model.Credits
import com.webianks.filmy.core.model.CrewMember
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.feature.people.presentation.CastCrewViewModel
import com.webianks.filmy.feature.people.presentation.ContentState
import com.webianks.filmy.feature.people.presentation.component.PersonItem
import com.webianks.filmy.feature.people.presentation.resources.Res
import com.webianks.filmy.feature.people.presentation.resources.no_cast_or_crew_found
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
fun CastCrewScreen(
    mediaId: Int,
    type: MediaType,
    title: String,
    onPersonClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: CastCrewViewModel = koinViewModel(key = "castcrew/$type/$mediaId") {
        parametersOf(mediaId, type)
    },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CastCrewContent(
        title = title,
        state = state,
        onPersonClick = onPersonClick,
        onRetryClick = viewModel::retry,
        onBackClick = onBackClick,
    )
}

private data class Member(val id: Int, val name: String, val role: String?, val profilePath: String?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CastCrewContent(
    title: String,
    state: ContentState<Credits>,
    onPersonClick: (Int) -> Unit,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
            ContentState.Loading -> LoadingWidget(modifier = contentModifier)

            is ContentState.Error -> ErrorWidget(
                modifier = contentModifier,
                message = stringResource(state.message),
                onRetryClick = onRetryClick,
            )

            is ContentState.Success -> {
                val members = state.content.cast.map { Member(it.id, it.name, it.character, it.profilePath) } +
                    state.content.crew.map { Member(it.id, it.name, it.job, it.profilePath) }

                if (members.isEmpty()) {
                    Box(modifier = contentModifier, contentAlignment = Alignment.Center) {
                        Text(stringResource(Res.string.no_cast_or_crew_found))
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(100.dp),
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.padding(paddingValues),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        items(members) { member ->
                            PersonItem(
                                name = member.name,
                                role = member.role.orEmpty(),
                                profilePath = member.profilePath,
                                onClick = { onPersonClick(member.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CastCrewScreenPreview() {
    fun cast(id: Int, name: String, character: String) = CastMember(
        id = id, creditId = null, name = name, originalName = null, character = character, profilePath = null,
        order = null, knownForDepartment = null, gender = null, popularity = null, adult = false,
    )

    fun crew(id: Int, name: String, job: String) = CrewMember(
        id = id, creditId = null, name = name, originalName = null, department = null, job = job, profilePath = null,
        knownForDepartment = null, gender = null, popularity = null, adult = false,
    )

    FilmyTheme {
        CastCrewContent(
            title = "Inception",
            state = ContentState.Success(
                Credits(
                    cast = listOf(
                        cast(1, "Dave Bautista", "Eric"),
                        cast(2, "John Cena", "Peacemaker"),
                        cast(3, "The Rock", "Black Adam"),
                    ),
                    crew = listOf(
                        crew(4, "Christopher Nolan", "Director"),
                        crew(5, "Hans Zimmer", "Composer"),
                    ),
                ),
            ),
            onPersonClick = {},
            onRetryClick = {},
            onBackClick = {},
        )
    }
}
