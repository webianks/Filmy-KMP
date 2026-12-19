package com.webianks.filmy.feature.details.presentation.media

import coil3.Image

// No palette extraction on iOS yet, so the page keeps the theme's colours.
internal actual suspend fun posterPalette(image: Image): PosterPalette? = null
