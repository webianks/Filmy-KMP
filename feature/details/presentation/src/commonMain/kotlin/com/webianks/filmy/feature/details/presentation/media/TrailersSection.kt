package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.model.Video
import com.webianks.filmy.feature.details.presentation.resources.Res
import com.webianks.filmy.feature.details.presentation.resources.cd_play_trailer
import com.webianks.filmy.feature.details.presentation.resources.ic_play_circle_filled_white_48dp
import com.webianks.filmy.feature.details.presentation.resources.plus_more
import com.webianks.filmy.feature.details.presentation.resources.twotone_video_library_24
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private fun thumbnailUrl(video: Video) = "https://img.youtube.com/vi/${video.key}/0.jpg"

@Composable
internal fun TrailersSection(
    videos: List<Video>,
    palette: PosterPalette?,
    onTrailerClick: (String) -> Unit,
    onPlusMoreClick: () -> Unit,
) {
    val trailer = videos.firstOrNull() ?: return
    val playTrailerDescription = stringResource(Res.string.cd_play_trailer)
    val moreColor = palette?.darkVibrantBodyText

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = palette?.darkVibrant ?: MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .weight(7.5f)
                    .semantics {
                        contentDescription = trailer.name.ifEmpty { playTrailerDescription }
                        role = Role.Button
                    }
                    .clickable { onTrailerClick(trailer.key) },
            ) {
                AsyncImage(
                    model = thumbnailUrl(trailer),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(154.dp)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
                PlayIcon(Modifier.align(Alignment.Center))
            }

            Column(
                modifier = Modifier
                    .weight(2.5f)
                    .fillMaxHeight()
                    .clickable(role = Role.Button) { onPlusMoreClick() }
                    .semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.twotone_video_library_24),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = moreColor ?: LocalContentColor.current,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.plus_more).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = moreColor ?: Color.Unspecified,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AllTrailersSheet(
    title: String,
    videos: List<Video>,
    onTrailerClick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(videos, key = { it.key }) { video ->
                    TrailerItem(video) { onTrailerClick(video.key) }
                }
            }
        }
    }
}

@Composable
private fun TrailerItem(video: Video, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
            ) {
                AsyncImage(
                    model = thumbnailUrl(video),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                PlayIcon(Modifier.align(Alignment.Center))
                video.type?.let { type ->
                    Text(
                        text = type,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text = video.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PlayIcon(modifier: Modifier) {
    Icon(
        painter = painterResource(Res.drawable.ic_play_circle_filled_white_48dp),
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.8f),
        modifier = modifier.size(48.dp),
    )
}
