package com.webianks.filmy.core.designsystem.icon

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

val FilmyIcons.PrivacyTip: ImageVector by lazy {
    filmyIcon("PrivacyTip") {
        materialPath {
            moveTo(12.0f, 1.0f)
            lineTo(3.0f, 5.0f)
            verticalLineToRelative(6.0f)
            curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
            curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
            verticalLineTo(5.0f)
            lineTo(12.0f, 1.0f)
            lineTo(12.0f, 1.0f)
            close()
            moveTo(11.0f, 7.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(2.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(7.0f)
            close()
            moveTo(11.0f, 11.0f)
            horizontalLineToRelative(2.0f)
            verticalLineToRelative(6.0f)
            horizontalLineToRelative(-2.0f)
            verticalLineTo(11.0f)
            close()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PrivacyTipPreview() {
    Icon(
        FilmyIcons.PrivacyTip,
        contentDescription = null
    )
}
