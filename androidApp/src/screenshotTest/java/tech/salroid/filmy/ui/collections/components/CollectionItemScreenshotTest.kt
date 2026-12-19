package tech.salroid.filmy.ui.collections.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.webianks.filmy.feature.account.presentation.collections.component.CollectionItemPreview
import com.webianks.filmy.feature.account.presentation.collections.component.CollectionItemTvPreview

@PreviewTest
@Preview(showBackground = true)
@Composable
fun CollectionItemScreenshotTest() {
    CollectionItemPreview()
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun CollectionItemTvScreenshotTest() {
    CollectionItemTvPreview()
}
