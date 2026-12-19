package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.webianks.filmy.core.designsystem.resources.ic_chevron_right
import com.webianks.filmy.core.designsystem.resources.imdb
import com.webianks.filmy.feature.details.presentation.RatingItem
import com.webianks.filmy.feature.details.presentation.RatingSource
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.ic_stars
import com.webianks.filmy.feature.details.presentation.resources.rating_source_generic
import com.webianks.filmy.feature.details.presentation.resources.rating_source_you
import com.webianks.filmy.feature.details.presentation.resources.ratings
import com.webianks.filmy.feature.details.presentation.resources.rotten
import com.webianks.filmy.feature.details.presentation.resources.tmdb_logo
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
internal fun RatingsSection(ratings: List<RatingItem>, palette: PosterPalette?) {
    if (ratings.isEmpty()) return

    val openInApp = rememberInAppBrowser()
    val onClick = { rating: RatingItem -> rating.url?.let(openInApp) ?: Unit }

    Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
        Text(
            text = stringResource(Res.string.ratings),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        )

        when (ratings.size) {
            1 -> RatingCard(
                rating = ratings[0],
                modifier = Modifier.fillMaxWidth(),
                palette = palette,
                onClick = { onClick(ratings[0]) },
            )

            2 -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ratings.forEach { rating ->
                    RatingCard(
                        rating = rating,
                        modifier = Modifier.weight(1f),
                        palette = palette,
                        onClick = { onClick(rating) },
                    )
                }
            }

            else -> LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                items(ratings) { rating ->
                    RatingCard(
                        rating = rating,
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .widthIn(min = 130.dp),
                        palette = palette,
                        onClick = { onClick(rating) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingCard(
    rating: RatingItem,
    palette: PosterPalette?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = rememberPaletteCardColor(
        palette = palette,
        fallback = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
    )

    Surface(
        onClick = onClick,
        enabled = rating.url != null,
        modifier = modifier
            .height(52.dp)
            .semantics(mergeDescendants = true) {},
        color = backgroundColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(width = 0.5.dp, color = backgroundColor.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconModifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
            when (rating.source) {
                RatingSource.IMDB -> Image(painterResource(DesignRes.drawable.imdb), null, iconModifier)
                RatingSource.ROTTEN_TOMATOES -> Image(painterResource(Res.drawable.rotten), null, iconModifier)
                RatingSource.TMDB -> Image(painterResource(Res.drawable.tmdb_logo), null, iconModifier)
                else -> Image(
                    painter = painterResource(Res.drawable.ic_stars),
                    contentDescription = null,
                    modifier = iconModifier,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = rating.value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = when (rating.source) {
                        RatingSource.IMDB -> "IMDb"
                        RatingSource.ROTTEN_TOMATOES -> "Rotten Tomatoes"
                        RatingSource.TMDB -> "TMDB"
                        RatingSource.METACRITIC -> "Metacritic"
                        RatingSource.USER -> stringResource(Res.string.rating_source_you)
                        RatingSource.OTHER -> stringResource(Res.string.rating_source_generic)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    lineHeight = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (rating.url != null) {
                Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(DesignRes.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(12.dp)
                            .graphicsLayer { rotationZ = -45f },
                    )
                }
            }
        }
    }
}
