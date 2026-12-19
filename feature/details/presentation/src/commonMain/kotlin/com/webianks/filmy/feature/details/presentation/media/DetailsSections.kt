package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.default_avatar
import com.webianks.filmy.core.designsystem.resources.ic_chevron_right
import com.webianks.filmy.core.designsystem.resources.poster_error_placeholder
import com.webianks.filmy.core.model.CastMember
import com.webianks.filmy.core.model.CrewMember
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.feature.details.domain.Keyword
import com.webianks.filmy.feature.details.domain.RelatedTitle
import com.webianks.filmy.feature.details.domain.SeasonSummary
import com.webianks.filmy.feature.details.presentation.ReviewItem
import com.webianks.filmy.feature.details.presentation.component.ReviewCard
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.awards
import com.webianks.filmy.feature.details.presentation.resources.budget
import com.webianks.filmy.feature.details.presentation.resources.cast
import com.webianks.filmy.feature.details.presentation.resources.crew
import com.webianks.filmy.feature.details.presentation.resources.episode_count
import com.webianks.filmy.feature.details.presentation.resources.part_of_a_collection
import com.webianks.filmy.feature.details.presentation.resources.revenue
import com.webianks.filmy.feature.details.presentation.resources.reviews
import com.webianks.filmy.feature.details.presentation.resources.season_number
import com.webianks.filmy.feature.details.presentation.resources.seasons
import com.webianks.filmy.feature.details.presentation.resources.view_all
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private const val MEMBERS_SHOWN = 4
private const val REVIEWS_SHOWN = 2

@Composable
private fun DetailsSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        content()
    }
}

@Composable
private fun SeeAllItem(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick, role = Role.Button)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DesignRes.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(28.dp))
        Text(
            text = stringResource(Res.string.view_all),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun DetailsInfoItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.alpha(0.6f),
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun AwardsAndBoxOfficeCard(
    awards: String?,
    budget: Long?,
    revenue: Long?,
    palette: PosterPalette?,
) {
    if (awards.isNullOrBlank() && budget == null && revenue == null) return
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = rememberPaletteCardColor(
                palette = palette,
                fallback = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            ),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            if (!awards.isNullOrBlank()) {
                DetailsInfoItem(
                    label = stringResource(Res.string.awards),
                    value = awards,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                )
            }
            if (budget != null || revenue != null) {
                Row(modifier = Modifier.weight(1f)) {
                    budget?.let {
                        DetailsInfoItem(stringResource(Res.string.budget), it.toMoneyString(), Modifier.weight(1f))
                    }
                    revenue?.let {
                        DetailsInfoItem(stringResource(Res.string.revenue), it.toMoneyString(), Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

internal fun Long.toMoneyString(): String = when {
    this >= 1_000_000_000 -> "$" + formatOneDecimal(this / 1_000_000_000.0) + "B"
    this >= 1_000_000 -> "$" + formatOneDecimal(this / 1_000_000.0) + "M"
    this >= 1_000 -> "$" + formatOneDecimal(this / 1_000.0) + "K"
    else -> "$$this"
}

@Composable
internal fun CollectionTeaserRow(
    name: String,
    palette: PosterPalette?,
    onClick: () -> Unit,
) {
    val backgroundColor = rememberPaletteCardColor(
        palette = palette,
        fallback = MaterialTheme.colorScheme.secondaryContainer,
    )
    val contentColor = if (palette != null) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .semantics(mergeDescendants = true) {},
        interactionSource = remember { MutableInteractionSource() },
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(width = 0.5.dp, color = backgroundColor.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.part_of_a_collection),
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.7f),
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = contentColor,
                )
            }
            Icon(
                painter = painterResource(DesignRes.drawable.ic_chevron_right),
                contentDescription = null,
                tint = contentColor,
            )
        }
    }
}

@Composable
internal fun KeywordsSection(keywords: List<Keyword>, onKeywordClick: (Int, String) -> Unit) {
    if (keywords.isEmpty()) return

    LazyHorizontalStaggeredGrid(
        rows = StaggeredGridCells.Fixed(2),
        modifier = Modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .height(72.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalItemSpacing = 6.dp,
    ) {
        items(keywords) { keyword ->
            AssistChip(
                onClick = { onKeywordClick(keyword.id, keyword.name) },
                label = { Text(text = keyword.name, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.height(28.dp),
                shape = RoundedCornerShape(percent = 50),
                colors = AssistChipDefaults.assistChipColors(
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                ),
                border = AssistChipDefaults.assistChipBorder(
                    enabled = true,
                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                ),
            )
        }
    }
}

@Composable
internal fun SeasonsSection(seasons: List<SeasonSummary>, onSeasonClick: (Int) -> Unit) {
    val visibleSeasons = seasons.filter { it.episodeCount > 0 }
    if (visibleSeasons.isEmpty()) return
    DetailsSection(title = stringResource(Res.string.seasons)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(visibleSeasons) { season ->
                PosterTile(
                    posterPath = season.posterPath,
                    title = season.name ?: stringResource(Res.string.season_number, season.seasonNumber),
                    subtitle = pluralStringResource(Res.plurals.episode_count, season.episodeCount, season.episodeCount),
                    onClick = { onSeasonClick(season.seasonNumber) },
                )
            }
        }
    }
}

@Composable
internal fun SuggestionsSection(
    title: String,
    titles: List<RelatedTitle>,
    onTitleClick: (RelatedTitle) -> Unit,
) {
    if (titles.isEmpty()) return
    DetailsSection(title = title) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(titles) { related ->
                PosterTile(
                    posterPath = related.posterPath,
                    title = related.title,
                    onClick = { onTitleClick(related) },
                )
            }
        }
    }
}

// Suggestions keep two lines for the title so the row lines up; seasons add an episode count.
@Composable
private fun PosterTile(
    posterPath: String?,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .clickable(role = Role.Button) { onClick() }
            .semantics(mergeDescendants = true) {},
    ) {
        AsyncImage(
            model = ImageConfig.BASE_URL + posterPath.orEmpty(),
            contentDescription = null,
            modifier = Modifier
                .size(100.dp, 145.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop,
            error = painterResource(DesignRes.drawable.poster_error_placeholder),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            minLines = if (subtitle == null) 2 else 1,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.alpha(0.6f),
            )
        }
    }
}

@Composable
internal fun CastSection(cast: List<CastMember>, onPersonClick: (Int) -> Unit, onViewAllClick: () -> Unit) {
    if (cast.isEmpty()) return
    DetailsSection(title = stringResource(Res.string.cast)) {
        Column {
            cast.take(MEMBERS_SHOWN).forEach { member ->
                MemberItem(member.name, member.character, member.profilePath) { onPersonClick(member.id) }
            }
            if (cast.size > MEMBERS_SHOWN) SeeAllItem(onClick = onViewAllClick)
        }
    }
}

@Composable
internal fun CrewSection(crew: List<CrewMember>, onPersonClick: (Int) -> Unit, onViewAllClick: () -> Unit) {
    if (crew.isEmpty()) return
    DetailsSection(title = stringResource(Res.string.crew)) {
        Column {
            crew.take(MEMBERS_SHOWN).forEach { member ->
                MemberItem(member.name, member.job, member.profilePath) { onPersonClick(member.id) }
            }
            if (crew.size > MEMBERS_SHOWN) SeeAllItem(onClick = onViewAllClick)
        }
    }
}

@Composable
private fun MemberItem(
    name: String,
    description: String?,
    profilePath: String?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick, role = Role.Button)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = ImageConfig.BASE_URL + profilePath.orEmpty(),
                contentDescription = null,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(DesignRes.drawable.default_avatar),
                error = painterResource(DesignRes.drawable.default_avatar),
            )
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                )
                if (!description.isNullOrEmpty()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 70.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
internal fun ReviewsSection(
    reviews: List<ReviewItem>,
    onReviewClick: (ReviewItem) -> Unit,
    onViewAllClick: () -> Unit,
) {
    if (reviews.isEmpty()) return
    DetailsSection(title = stringResource(Res.string.reviews)) {
        Column {
            reviews.take(REVIEWS_SHOWN).forEach { review ->
                ReviewCard(review) { onReviewClick(review) }
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (reviews.size > REVIEWS_SHOWN) SeeAllItem(onClick = onViewAllClick)
        }
    }
}
