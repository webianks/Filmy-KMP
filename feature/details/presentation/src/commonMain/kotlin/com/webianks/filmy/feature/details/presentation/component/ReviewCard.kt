package com.webianks.filmy.feature.details.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.Res
import com.webianks.filmy.core.designsystem.resources.default_avatar
import com.webianks.filmy.core.designsystem.theme.FilmyTheme
import com.webianks.filmy.feature.details.presentation.ReviewItem
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun ReviewCard(
    review: ReviewItem,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = review.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape),
                    placeholder = painterResource(Res.drawable.default_avatar),
                    error = painterResource(Res.drawable.default_avatar),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = review.author, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = review.createdAt,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.alpha(0.6f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = review.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReviewCardPreview() {
    FilmyTheme {
        ReviewCard(
            review = ReviewItem("1", "John Doe", "Great movie!", "01 Jan 2024", avatarUrl = null),
            onClick = {},
        )
    }
}
