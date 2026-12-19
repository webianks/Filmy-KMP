package com.webianks.filmy.feature.people.presentation.person

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import coil3.Image
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal actual suspend fun portraitColors(image: Image): TitleCardColors? = withContext(Dispatchers.Default) {
    Palette.from(image.toBitmap().readable()).generate().titleCardColors()
}

// Palette reads pixels, which a hardware bitmap doesn't allow.
private fun Bitmap.readable(): Bitmap =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && config == Bitmap.Config.HARDWARE) {
        copy(Bitmap.Config.ARGB_8888, false)
    } else {
        this
    }

internal fun Palette.titleCardColors(): TitleCardColors? {
    val backgroundSwatch = darkMutedSwatch ?: darkVibrantSwatch ?: mutedSwatch ?: dominantSwatch
        ?: return null
    val accentSwatch = lightVibrantSwatch ?: vibrantSwatch ?: lightMutedSwatch ?: backgroundSwatch
    return titleCardColors(Color(backgroundSwatch.rgb), Color(accentSwatch.rgb))
}
