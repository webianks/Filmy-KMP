package tech.salroid.filmy.ui.search.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.webianks.filmy.feature.search.presentation.component.SearchItemPreview
import com.webianks.filmy.feature.search.presentation.component.SearchItemTvPreview

@PreviewTest
@Preview(showBackground = true)
@Composable
fun SearchItemScreenshotTest() {
    SearchItemPreview()
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun SearchItemTvScreenshotTest() {
    SearchItemTvPreview()
}
