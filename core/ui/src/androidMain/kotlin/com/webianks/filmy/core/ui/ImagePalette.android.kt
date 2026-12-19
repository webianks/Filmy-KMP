package com.webianks.filmy.core.ui

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import coil3.Image
import coil3.toBitmap

internal actual fun Image.toPaletteBitmap(): ImageBitmap = toBitmap().readable().asImageBitmap()

// Palette reads pixels, which a hardware bitmap doesn't allow.
private fun Bitmap.readable(): Bitmap =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && config == Bitmap.Config.HARDWARE) {
        copy(Bitmap.Config.ARGB_8888, false)
    } else {
        this
    }
