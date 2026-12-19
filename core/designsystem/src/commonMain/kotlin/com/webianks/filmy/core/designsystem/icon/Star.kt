package com.webianks.filmy.core.designsystem.icon

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

val FilmyIcons.Star: ImageVector by lazy {
    filmyIcon("Star") {
        materialPath {
            moveTo(12.0f, 17.27f)
            lineTo(18.18f, 21.0f)
            lineToRelative(-1.64f, -7.03f)
            lineTo(22.0f, 9.24f)
            lineToRelative(-7.19f, -0.61f)
            lineTo(12.0f, 2.0f)
            lineTo(9.19f, 8.63f)
            lineTo(2.0f, 9.24f)
            lineToRelative(5.46f, 4.73f)
            lineTo(5.82f, 21.0f)
            close()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StarPreview() {
    Icon(
        FilmyIcons.Star,
        contentDescription = null
    )
}
