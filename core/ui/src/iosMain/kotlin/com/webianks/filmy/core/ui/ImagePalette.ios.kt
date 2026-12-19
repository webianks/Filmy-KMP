package com.webianks.filmy.core.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import coil3.Image
import coil3.toBitmap
import kotlin.math.floor
import kotlin.math.sqrt
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Canvas
import org.jetbrains.skia.FilterMipmap
import org.jetbrains.skia.FilterMode
import org.jetbrains.skia.MipmapMode
import org.jetbrains.skia.Rect
import org.jetbrains.skia.Image as SkiaImage

// kmpalette's own downscale on iOS reads only the image's top rows, so it gets a bitmap already
// within its default area, which it leaves alone.
private const val PALETTE_AREA = 112 * 112

internal actual fun Image.toPaletteBitmap(): ImageBitmap {
    val source = toBitmap()
    val scale = sqrt(PALETTE_AREA / (source.width.toDouble() * source.height))
    if (scale >= 1.0) return source.asComposeImageBitmap()

    val width = floor(source.width * scale).toInt().coerceAtLeast(1)
    val height = floor(source.height * scale).toInt().coerceAtLeast(1)
    val target = Bitmap().apply { allocN32Pixels(width, height) }
    val image = SkiaImage.makeFromBitmap(source)
    val canvas = Canvas(target)
    canvas.drawImageRect(
        image,
        Rect.makeWH(source.width.toFloat(), source.height.toFloat()),
        Rect.makeWH(width.toFloat(), height.toFloat()),
        FilterMipmap(FilterMode.LINEAR, MipmapMode.LINEAR),
        null,
        true,
    )
    canvas.close()
    image.close()
    return target.asComposeImageBitmap()
}
