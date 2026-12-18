package com.webianks.filmy.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.webianks.filmy.core.designsystem.resources.Res
import com.webianks.filmy.core.designsystem.resources.borel_regular
import com.webianks.filmy.core.designsystem.resources.snpro_bold
import com.webianks.filmy.core.designsystem.resources.snpro_medium
import com.webianks.filmy.core.designsystem.resources.snpro_regular
import org.jetbrains.compose.resources.Font

@Composable
internal fun snProFontFamily(): FontFamily = FontFamily(
    Font(Res.font.snpro_regular, weight = FontWeight.Normal, style = FontStyle.Normal),
    Font(Res.font.snpro_medium, weight = FontWeight.Medium),
    Font(Res.font.snpro_bold, weight = FontWeight.Bold),
)

// Borel has one weight; declaring it for Medium and Bold too stops them being synthesized.
@Composable
internal fun borelFontFamily(): FontFamily = FontFamily(
    Font(Res.font.borel_regular, weight = FontWeight.Normal, style = FontStyle.Normal),
    Font(Res.font.borel_regular, weight = FontWeight.Medium),
    Font(Res.font.borel_regular, weight = FontWeight.Bold),
)

@Composable
internal fun filmyTypography(): Typography {
    val display = borelFontFamily()
    val text = snProFontFamily()
    val baseline = Typography()
    return Typography(
        displayLarge = baseline.displayLarge.copy(fontFamily = display),
        displayMedium = baseline.displayMedium.copy(fontFamily = display),
        displaySmall = baseline.displaySmall.copy(fontFamily = display),
        headlineLarge = baseline.headlineLarge.copy(fontFamily = display),
        headlineMedium = baseline.headlineMedium.copy(fontFamily = display),
        headlineSmall = baseline.headlineSmall.copy(fontFamily = display),
        titleLarge = baseline.titleLarge.copy(fontFamily = text),
        titleMedium = baseline.titleMedium.copy(fontFamily = text),
        titleSmall = baseline.titleSmall.copy(fontFamily = text),
        bodyLarge = baseline.bodyLarge.copy(fontFamily = text),
        bodyMedium = baseline.bodyMedium.copy(fontFamily = text),
        bodySmall = baseline.bodySmall.copy(fontFamily = text),
        labelLarge = baseline.labelLarge.copy(fontFamily = text),
        labelMedium = baseline.labelMedium.copy(fontFamily = text),
        labelSmall = baseline.labelSmall.copy(fontFamily = text),
    )
}
