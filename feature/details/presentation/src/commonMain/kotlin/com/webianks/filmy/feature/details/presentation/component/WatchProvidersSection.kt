package com.webianks.filmy.feature.details.presentation.component

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.ic_chevron_right
import com.webianks.filmy.feature.details.domain.WatchProvider
import com.webianks.filmy.feature.details.domain.WatchProviders
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.where_to_watch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

// The services a title streams on. Every card opens TMDB's watch page, which links out to them.
@Composable
internal fun WatchProvidersSection(
    watchProviders: WatchProviders,
    cardColor: Color? = null,
) {
    val providers = watchProviders.providers
    if (providers.isEmpty()) return

    val uriHandler = LocalUriHandler.current
    val onProviderClick = { watchProviders.link?.let { uriHandler.openUri(it) } }

    Column(
        modifier = Modifier.padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.where_to_watch),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        when (providers.size) {
            1 -> ProviderCard(
                provider = providers[0],
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                cardColor = cardColor,
                onClick = { onProviderClick() },
            )

            2 -> Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                providers.forEach { provider ->
                    ProviderCard(
                        provider = provider,
                        modifier = Modifier.weight(1f),
                        cardColor = cardColor,
                        onClick = { onProviderClick() },
                    )
                }
            }

            else -> LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
            ) {
                items(providers) { provider ->
                    ProviderCard(
                        provider = provider,
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .widthIn(min = 130.dp),
                        cardColor = cardColor,
                        onClick = { onProviderClick() },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderCard(
    provider: WatchProvider,
    cardColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = cardColor?.copy(alpha = 0.15f)
        ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)

    Surface(
        onClick = onClick,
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
            AsyncImage(
                model = "https://image.tmdb.org/t/p/w500${provider.logoPath}",
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                modifier = Modifier.weight(1f),
                text = provider.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                lineHeight = 14.sp,
                overflow = TextOverflow.Ellipsis,
            )

            Box(
                modifier = Modifier.size(24.dp),
                contentAlignment = Alignment.Center,
            ) {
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
