package tech.salroid.filmy.ui.common.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.webianks.filmy.feature.browse.presentation.component.CategorySelectorExpandedPreview
import com.webianks.filmy.feature.browse.presentation.component.CategorySelectorPreview

@PreviewTest
@Preview(showBackground = true)
@Composable
fun CategorySelectorScreenshotTest() {
    CategorySelectorPreview()
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun CategorySelectorExpandedScreenshotTest() {
    CategorySelectorExpandedPreview()
}
