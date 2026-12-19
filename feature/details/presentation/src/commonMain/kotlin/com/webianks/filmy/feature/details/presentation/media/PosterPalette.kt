package com.webianks.filmy.feature.details.presentation.media

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import coil3.Image
import com.webianks.filmy.core.ui.palette

// The swatches the details page tints itself with, from the first backdrop.
internal data class PosterPalette(
    val vibrant: Color? = null,
    val vibrantTitleText: Color? = null,
    val vibrantBodyText: Color? = null,
    val darkVibrant: Color? = null,
    val darkVibrantBodyText: Color? = null,
    val lightVibrant: Color? = null,
    val lightMuted: Color? = null,
    val darkMuted: Color? = null,
    val muted: Color? = null,
)

internal suspend fun posterPalette(image: Image): PosterPalette {
    val palette = image.palette()
    val vibrant = palette.vibrantSwatch ?: palette.dominantSwatch
    val darkVibrant = palette.darkVibrantSwatch ?: palette.vibrantSwatch ?: palette.dominantSwatch
    return PosterPalette(
        vibrant = vibrant?.rgb?.let(::Color),
        vibrantTitleText = vibrant?.titleTextColor?.let(::Color),
        vibrantBodyText = vibrant?.bodyTextColor?.let(::Color),
        darkVibrant = darkVibrant?.rgb?.let(::Color),
        darkVibrantBodyText = darkVibrant?.bodyTextColor?.let(::Color),
        lightVibrant = palette.lightVibrantSwatch?.rgb?.let(::Color),
        lightMuted = palette.lightMutedSwatch?.rgb?.let(::Color),
        darkMuted = palette.darkMutedSwatch?.rgb?.let(::Color),
        muted = palette.mutedSwatch?.rgb?.let(::Color),
    )
}

internal fun PosterPalette?.cardTint(isDark: Boolean): Color? =
    if (isDark) this?.darkMuted ?: this?.darkVibrant else this?.lightMuted ?: this?.lightVibrant

@Composable
internal fun rememberPaletteCardColor(palette: PosterPalette?, fallback: Color): Color {
    val isDark = isDarkTheme()
    return remember(palette, isDark, fallback) {
        palette.cardTint(isDark)?.copy(alpha = 0.15f) ?: fallback
    }
}

@Composable
@ReadOnlyComposable
internal fun isDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f
