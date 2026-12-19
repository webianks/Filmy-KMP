package com.webianks.filmy.feature.people.presentation.person

import coil3.Image

// No palette extraction on iOS yet, so the card keeps the theme's colours.
internal actual suspend fun portraitColors(image: Image): TitleCardColors? = null
