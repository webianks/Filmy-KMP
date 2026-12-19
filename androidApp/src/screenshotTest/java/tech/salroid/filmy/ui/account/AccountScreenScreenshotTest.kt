package tech.salroid.filmy.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.webianks.filmy.shared.account.AccountTabLoadingPreview
import com.webianks.filmy.shared.account.AccountTabLoggedOutPreview
import com.webianks.filmy.shared.account.AccountTabPreview

@PreviewTest
@Preview(showBackground = true)
@Composable
fun AccountScreenScreenshotTest() {
    AccountTabPreview()
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun AccountScreenLoadingScreenshotTest() {
    AccountTabLoadingPreview()
}

@PreviewTest
@Preview(showBackground = true)
@Composable
fun AccountScreenLoggedOutScreenshotTest() {
    AccountTabLoggedOutPreview()
}
