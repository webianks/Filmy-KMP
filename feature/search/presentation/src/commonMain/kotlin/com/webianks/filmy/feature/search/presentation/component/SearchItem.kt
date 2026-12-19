package com.webianks.filmy.feature.search.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.default_avatar
import com.webianks.filmy.core.designsystem.resources.poster_error_placeholder
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.core.ui.model.SearchPreview
import com.webianks.filmy.feature.search.presentation.resources.Res
import com.webianks.filmy.feature.search.presentation.resources.badge_person
import com.webianks.filmy.feature.search.presentation.resources.badge_show
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
fun SearchItem(
    searchPreview: SearchPreview,
    onItemClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(corner = CornerSize(4.dp)),
        colors = CardDefaults.cardColors(containerColor = Transparent),
        onClick = onItemClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val isPerson = searchPreview.mediaType == "person"
            AsyncImage(
                modifier = if (isPerson) {
                    Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                } else {
                    Modifier
                        .height(80.dp)
                        .width(50.dp)
                        .clip(RoundedCornerShape(corner = CornerSize(4.dp)))
                },
                contentScale = ContentScale.Crop,
                model = searchPreview.posterUrl,
                contentDescription = null,
                error = painterResource(
                    if (isPerson) DesignRes.drawable.default_avatar else DesignRes.drawable.poster_error_placeholder,
                ),
            )

            Spacer(modifier = Modifier.padding(start = 16.dp))

            Column(horizontalAlignment = Alignment.Start) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier.padding(top = 8.dp),
                        textAlign = TextAlign.Start,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            letterSpacing = 0.0.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                        ),
                        text = searchPreview.title,
                    )

                    val badgeText = when (searchPreview.mediaType) {
                        "tv" -> stringResource(Res.string.badge_show)
                        "person" -> stringResource(Res.string.badge_person)
                        else -> null
                    }
                    if (badgeText != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.padding(top = 8.dp),
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Text(
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Start,
                    style = MaterialTheme.typography.bodyMedium,
                    text = searchPreview.readableReleaseDate,
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(top = 16.dp),
            color = Color.LightGray,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SearchItemPreview() {
    FilmyTheme {
        SearchItem(
            searchPreview = SearchPreview(id = 1, title = "Inception", posterUrl = "", readableReleaseDate = "2010"),
            onItemClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SearchItemTvPreview() {
    FilmyTheme {
        SearchItem(
            searchPreview = SearchPreview(
                id = 1,
                title = "Breaking Bad",
                posterUrl = "",
                readableReleaseDate = "2008",
                mediaType = "tv",
            ),
            onItemClick = {},
        )
    }
}
