package com.webianks.filmy.feature.browse.presentation.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.component.PreviewItem
import com.webianks.filmy.core.ui.component.QuickActionState
import com.webianks.filmy.feature.browse.presentation.MediaPreview
import com.webianks.filmy.feature.browse.presentation.resources.Res
import com.webianks.filmy.feature.browse.presentation.resources.cd_movie_poster
import com.webianks.filmy.feature.browse.presentation.resources.cd_show_poster
import org.jetbrains.compose.resources.stringResource

@Composable
fun MediaItem(
    item: MediaPreview,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fetchQuickActionState: (suspend () -> QuickActionState)? = null,
    onToggleWatchlist: (() -> Unit)? = null,
    onToggleWatched: (() -> Unit)? = null,
) {
    PreviewItem(
        modifier = modifier,
        title = item.title,
        posterUrl = item.posterUrl,
        readableDate = item.readableDate,
        contentDescription = stringResource(
            if (item.type == MediaType.TV) Res.string.cd_show_poster else Res.string.cd_movie_poster,
            item.title,
        ),
        onItemClick = onClick,
        fetchQuickActionState = fetchQuickActionState,
        onToggleWatchlist = onToggleWatchlist,
        onToggleWatched = onToggleWatched,
    )
}

private fun previewItem(type: MediaType, title: String) = MediaPreview(
    id = 1,
    type = type,
    title = title,
    posterPath = null,
    posterUrl = "",
    readableDate = "06 Jan 2026",
)

@Preview(name = "MovieItem - Preview", showBackground = true)
@Composable
fun MovieItemPreview() {
    MediaItem(
        modifier = Modifier
            .width(140.dp)
            .padding(16.dp),
        item = previewItem(MediaType.MOVIE, "People We Meet On Vacation"),
        onClick = {},
    )
}

@Preview(name = "Show Item - Preview", showBackground = true)
@Composable
fun ShowItemPreview() {
    MediaItem(
        modifier = Modifier
            .width(140.dp)
            .padding(16.dp),
        item = previewItem(MediaType.TV, "Hunger Games"),
        onClick = {},
    )
}
