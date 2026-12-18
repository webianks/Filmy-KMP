package tech.salroid.filmy.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import tech.salroid.filmy.shared.resources.Res
import tech.salroid.filmy.shared.resources.starter_running_on
import tech.salroid.filmy.shared.resources.starter_title

/**
 * Root composable of the shared UI. Today only iosApp shows it (via MainViewController);
 * androidApp keeps its own UI until the screens move into commonMain.
 *
 * Note the imports: Compose Multiplatform keeps the `androidx.compose.*` package names,
 * so most composables move here unchanged. Resources are the visible difference:
 * `Res.string.x` from composeResources instead of `R.string.x`.
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.safeDrawingPadding().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(Res.string.starter_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(Res.string.starter_running_on, platformName),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}
