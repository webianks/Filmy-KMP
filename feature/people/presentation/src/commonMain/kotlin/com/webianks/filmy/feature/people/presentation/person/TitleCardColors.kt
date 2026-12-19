package com.webianks.filmy.feature.people.presentation.person

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import coil3.Image
import com.webianks.filmy.core.designsystem.shiftedUntil
import com.webianks.filmy.core.ui.palette

// The card is always a dark screen with light billing, whatever its hue.
private const val MAX_BACKGROUND_LUMINANCE = 0.08f
private const val MIN_ACCENT_LUMINANCE = 0.45f

internal data class TitleCardColors(
    val background: Color,
    val text: Color,
    val accent: Color,
) {
    val mutedText: Color get() = text.copy(alpha = 0.65f)

    val backgroundEdge: Color get() = lerp(background, Color.Black, 0.35f)
}

// The app's blue, for when the portrait has no colours to give. The primary container pair is
// the same deep and pale blue in light and dark, with the roles swapped.
internal fun ColorScheme.titleCardColors() = TitleCardColors(
    background = minOf(primaryContainer, onPrimaryContainer, compareBy { it.luminance() }),
    text = maxOf(primaryContainer, onPrimaryContainer, compareBy { it.luminance() }),
    accent = maxOf(primary, inversePrimary, compareBy { it.luminance() }),
)

internal fun titleCardColors(background: Color, accent: Color): TitleCardColors {
    val readableAccent = accent.shiftedUntil(Color.White) { it.luminance() >= MIN_ACCENT_LUMINANCE }
    return TitleCardColors(
        background = background.shiftedUntil(Color.Black) { it.luminance() <= MAX_BACKGROUND_LUMINANCE },
        text = lerp(Color.White, readableAccent, 0.2f),
        accent = readableAccent,
    )
}

// Colours drawn from the portrait, or null when it has none to give.
internal suspend fun portraitColors(image: Image): TitleCardColors? {
    val palette = image.palette()
    val backgroundSwatch = palette.darkMutedSwatch ?: palette.darkVibrantSwatch ?: palette.mutedSwatch
        ?: palette.dominantSwatch ?: return null
    val accentSwatch = palette.lightVibrantSwatch ?: palette.vibrantSwatch ?: palette.lightMutedSwatch
        ?: backgroundSwatch
    return titleCardColors(Color(backgroundSwatch.rgb), Color(accentSwatch.rgb))
}
