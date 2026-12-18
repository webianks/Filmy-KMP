package com.webianks.filmy.core.designsystem.icon

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

val FilmyIcons.ArrowBack: ImageVector by lazy {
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
