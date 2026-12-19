package com.webianks.filmy.core.designsystem.icon

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

val FilmyIcons.KeyboardArrowDown: ImageVector by lazy {
    filmyIcon("KeyboardArrowDown") {
        materialPath {
            moveTo(7.41f, 8.59f)
            lineTo(12.0f, 13.17f)
            lineToRelative(4.59f, -4.58f)
            lineTo(18.0f, 10.0f)
            lineToRelative(-6.0f, 6.0f)
            lineToRelative(-6.0f, -6.0f)
            lineToRelative(1.41f, -1.41f)
            close()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun KeyboardArrowDownPreview() {
    Icon(
        FilmyIcons.KeyboardArrowDown,
        contentDescription = null
    )
}
