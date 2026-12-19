package com.webianks.filmy.feature.account.presentation.collections.component

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.poster_error_placeholder
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.model.MediaDetails
import com.webianks.filmy.core.model.MediaType
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.core.ui.formatReleaseDate
import com.webianks.filmy.feature.account.presentation.resources.Res
import com.webianks.filmy.feature.account.presentation.resources.badge_show
import com.webianks.filmy.feature.account.presentation.resources.cd_open_details
import com.webianks.filmy.feature.account.presentation.resources.movie_skeleton
import com.webianks.filmy.feature.account.presentation.resources.remove_from_collection
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
fun CollectionItem(
    item: MediaDetails,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .dropShadow(
                shape = RoundedCornerShape(12.dp),
                shadow = Shadow(
                    radius = 16.dp,
                    spread = 0.dp,
                    offset = DpOffset(0.dp, 4.dp),
                    alpha = 0.06f,
                    color = MaterialTheme.colorScheme.scrim
                )
            )
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onClickLabel = stringResource(Res.string.cd_open_details),
                onLongClick = onLongClick,
                onLongClickLabel = stringResource(Res.string.remove_from_collection),
                role = Role.Button
            )
            .semantics(mergeDescendants = true) {},
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth()
        ) {
            AsyncImage(
                model = ImageConfig.BASE_URL + item.posterPath.orEmpty(),
                contentDescription = null,
                modifier = Modifier
                    .width(105.dp)
                    .height(150.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(Res.drawable.movie_skeleton),
                error = painterResource(DesignRes.drawable.poster_error_placeholder)
            )
            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        modifier = Modifier.weight(1f, fill = false),
                        text = item.title.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.type == MediaType.TV) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.badge_show),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = item.releaseDate?.let(::formatReleaseDate).orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = item.overview.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .alpha(0.7f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CollectionItemPreview() {
    FilmyTheme {
        CollectionItem(
            item = MediaDetails(
                id = 1,
                type = MediaType.MOVIE,
                title = "SpiderMan: India?",
                posterPath = "",
                releaseDate = "2023-01-22",
                overview = "A small, wealthy family in New York City gets progressively torn apart by secrets, lies, and the theft that orchestrates all of it."
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CollectionItemTvPreview() {
    FilmyTheme {
        CollectionItem(
            item = MediaDetails(
                id = 1,
                type = MediaType.TV,
                title = "Breaking Bad",
                posterPath = "",
                releaseDate = "2008-01-20",
                overview = "High school chemistry teacher Walter White is diagnosed with inoperable lung cancer. He turns to manufacturing and selling methamphetamine in order to secure his family's financial future."
            ),
            onClick = {}
        )
    }
}
