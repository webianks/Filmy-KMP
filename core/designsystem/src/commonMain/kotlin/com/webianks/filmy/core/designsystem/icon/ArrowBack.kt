package com.webianks.filmy.core.designsystem.icon

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

// Back as each platform draws it: Material's arrow on Android, a chevron on iOS.
val FilmyIcons.ArrowBack: ImageVector get() = if (usesChevronBack) BackChevron else BackArrow

internal expect val usesChevronBack: Boolean

private val BackChevron: ImageVector by lazy {
    filmyIcon("ArrowBackIosNew") {
        materialPath {
            moveTo(17.77f, 3.77f)
            lineTo(16f, 2f)
            lineTo(6f, 12f)
            lineToRelative(10f, 10f)
            lineToRelative(1.77f, -1.77f)
            lineTo(9.54f, 12f)
            close()
        }
    }
}

private val BackArrow: ImageVector by lazy {
    filmyIcon("ArrowBack") {
        materialPath {
            moveTo(12f, 20f)
            lineTo(4f, 12f)
            lineTo(12f, 4f)
            lineTo(13.425f, 5.4f)
            lineTo(7.825f, 11f)
            horizontalLineTo(20f)
            verticalLineTo(13f)
            horizontalLineTo(7.825f)
            lineTo(13.425f, 18.6f)
            close()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ArrowBackPreview() {
    Icon(
        FilmyIcons.ArrowBack,
        contentDescription = null
    )
}
