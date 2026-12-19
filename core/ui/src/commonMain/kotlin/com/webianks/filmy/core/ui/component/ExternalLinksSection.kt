package com.webianks.filmy.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.OpenInNew
import com.webianks.filmy.core.designsystem.resources.ic_chevron_right
import com.webianks.filmy.core.designsystem.resources.ic_language_24dp
import com.webianks.filmy.core.designsystem.resources.imdb
import com.webianks.filmy.core.ui.resources.Res
import com.webianks.filmy.core.ui.resources.website
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

private sealed interface LinkIcon {
    data class Logo(val image: DrawableResource) : LinkIcon
    data class Glyph(val image: DrawableResource) : LinkIcon
    data object OpenInNew : LinkIcon
}

private data class ExternalLink(val label: String, val url: String, val icon: LinkIcon)

private const val GRID_COLUMNS = 2

@Composable
fun ExternalLinksSection(
    homepage: String?,
    imdbId: String?,
    facebookId: String?,
    instagramId: String?,
    twitterId: String?,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val websiteLabel = stringResource(Res.string.website)
    val links = buildList {
        homepage?.let { add(ExternalLink(websiteLabel, it, LinkIcon.Glyph(DesignRes.drawable.ic_language_24dp))) }
        imdbId?.let { add(ExternalLink("IMDb", "https://www.imdb.com/title/$it/", LinkIcon.Logo(DesignRes.drawable.imdb))) }
        facebookId?.let { add(ExternalLink("Facebook", "https://www.facebook.com/$it", LinkIcon.OpenInNew)) }
        instagramId?.let { add(ExternalLink("Instagram", "https://www.instagram.com/$it", LinkIcon.OpenInNew)) }
        twitterId?.let { add(ExternalLink("X", "https://x.com/$it", LinkIcon.OpenInNew)) }
    }
    if (links.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
    ) {
        DottedDivider(modifier = Modifier.padding(vertical = 16.dp))

        links.chunked(GRID_COLUMNS).forEach { rowLinks ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowLinks.forEach { link ->
                    LinkTile(link = link, onLinkClick = onLinkClick, modifier = Modifier.weight(1f))
                }
                if (rowLinks.size < GRID_COLUMNS) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DottedDivider(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp),
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = 4f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 10f), 0f),
        )
    }
}

@Composable
private fun LinkTile(link: ExternalLink, onLinkClick: (String) -> Unit, modifier: Modifier = Modifier) {
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val iconModifier = Modifier.size(14.dp)

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button) { onLinkClick(link.url) }
            .semantics(mergeDescendants = true) {}
            .padding(vertical = 13.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (val icon = link.icon) {
            is LinkIcon.Logo -> Image(
                painter = painterResource(icon.image),
                contentDescription = null,
                alpha = 0.7f,
                modifier = iconModifier,
            )

            is LinkIcon.Glyph -> Icon(
                painter = painterResource(icon.image),
                contentDescription = null,
                tint = mutedColor,
                modifier = iconModifier,
            )

            LinkIcon.OpenInNew -> Icon(
                imageVector = FilmyIcons.OpenInNew,
                contentDescription = null,
                tint = mutedColor,
                modifier = iconModifier,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = link.label,
            style = MaterialTheme.typography.bodySmall,
            color = mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painter = painterResource(DesignRes.drawable.ic_chevron_right),
            contentDescription = null,
            tint = mutedColor.copy(alpha = 0.5f),
            modifier = Modifier
                .size(12.dp)
                .graphicsLayer { rotationZ = -45f },
        )
    }
}
