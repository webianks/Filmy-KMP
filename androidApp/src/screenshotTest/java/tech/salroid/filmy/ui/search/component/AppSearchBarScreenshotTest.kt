package tech.salroid.filmy.ui.search.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.webianks.filmy.feature.search.presentation.component.AppSearchBarPreview
import com.webianks.filmy.feature.search.presentation.component.AppSearchBarExpandedPreview

@PreviewTest
@Preview(showBackground = true)
@Composable
fun AppSearchBarScreenshotTest() {
    AppSearchBarPreview()
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun AppSearchBarExpandedScreenshotTest() {
    AppSearchBarExpandedPreview()
}
