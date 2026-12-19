package com.webianks.filmy.core.ui

import androidx.compose.ui.graphics.ImageBitmap
import coil3.Image
import com.kmpalette.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun Image.palette(): Palette = withContext(Dispatchers.Default) {
    Palette.from(toPaletteBitmap()).generate()
}

internal expect fun Image.toPaletteBitmap(): ImageBitmap
