package com.webianks.filmy.feature.details.presentation.media

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil3.Image
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal actual suspend fun posterPalette(image: Image): PosterPalette? = withContext(Dispatchers.Default) {
    val palette = Palette.from(image.toBitmap().readable()).generate()
    val vibrant = palette.vibrantSwatch ?: palette.dominantSwatch
    val darkVibrant = palette.darkVibrantSwatch ?: palette.vibrantSwatch ?: palette.dominantSwatch
    PosterPalette(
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

// Palette reads pixels, which a hardware bitmap doesn't allow.
private fun Bitmap.readable(): Bitmap =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && config == Bitmap.Config.HARDWARE) {
        copy(Bitmap.Config.ARGB_8888, false)
    } else {
        this
    }
