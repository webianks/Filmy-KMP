package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.webianks.filmy.core.designsystem.theme.FilmyTheme

@Composable
internal fun DetailsSkeletonLoader(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.04f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "alpha",
    )
    val shimmer = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)

    StatusBarIconsEffect(darkIcons = false)

    Scaffold(containerColor = MaterialTheme.colorScheme.background, modifier = modifier) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = paddingValues.calculateBottomPadding()),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 220.dp)
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                    ) {
                        Column(modifier = Modifier.padding(start = 156.dp, top = 16.dp, end = 16.dp)) {
                            Bar(shimmer, 0.8f, 28.dp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Bar(shimmer, 0.6f, 16.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Bar(shimmer, 0.4f, 16.dp)
                        }
                        Spacer(modifier = Modifier.height(32.dp))
                        Bar(shimmer, 0.6f, 20.dp, Modifier.padding(horizontal = 20.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        repeat(4) { index ->
                            Bar(
                                color = shimmer,
                                widthFraction = if (index == 3) 0.6f else 0.95f,
                                height = 14.dp,
                                modifier = Modifier
                                    .padding(horizontal = 20.dp)
                                    .padding(top = 8.dp),
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.padding(start = 24.dp, top = 135.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp, 180.dp)
                            .background(shimmer),
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .width(140.dp)
                        .height(20.dp)
                        .background(shimmer, RoundedCornerShape(4.dp)),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(shimmer, RoundedCornerShape(8.dp)),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(20.dp)
                        .background(shimmer, RoundedCornerShape(4.dp)),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(120f / 180f)
                                .background(shimmer, RoundedCornerShape(8.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Bar(color: Color, widthFraction: Float, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .background(color, RoundedCornerShape(4.dp)),
    )
}

@Preview(showBackground = true)
@Composable
private fun DetailsSkeletonLoaderPreview() {
    FilmyTheme {
        DetailsSkeletonLoader()
    }
}
