package com.webianks.filmy.feature.account.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.core.designsystem.icon.FilmyIcons
import com.webianks.filmy.core.designsystem.icon.KeyboardArrowRight
import com.webianks.filmy.core.designsystem.icon.Public
import com.webianks.filmy.core.ui.component.RegionPickerDialog
import com.webianks.filmy.core.ui.countryName
import com.webianks.filmy.feature.account.presentation.OnboardingViewModel
import com.webianks.filmy.feature.account.presentation.resources.Res
import com.webianks.filmy.feature.account.presentation.resources.continue_label
import com.webianks.filmy.feature.account.presentation.resources.onboarding_country_subtitle
import com.webianks.filmy.feature.account.presentation.resources.welcome_to_filmy
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val HERO_HEIGHT_FRACTION = 0.70f

@Composable
fun OnboardingScreen(
    onDone: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    var pickedCountry by remember { mutableStateOf<String?>(null) }
    var showCountryDialog by remember { mutableStateOf(false) }
    val posterUrls by viewModel.posterUrls.collectAsStateWithLifecycle()
    val storedRegion by viewModel.storedRegion.collectAsStateWithLifecycle()
    // The IP-based guess arrives later and only replaces the stored region, never a pick.
    val detectedCountry by viewModel.detectedCountry.collectAsStateWithLifecycle()
    val selectedCountry = pickedCountry ?: detectedCountry ?: storedRegion ?: "US"
    val scope = rememberCoroutineScope()

    val selectedCountryName = remember(selectedCountry) {
        countryName(selectedCountry).ifBlank { selectedCountry }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedPosterBackdrop(
            posterUrls = posterUrls,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(HERO_HEIGHT_FRACTION)
                .align(Alignment.TopCenter)
        )

        // One continuous gradient spanning from well within the hero region
        // down into where the panel content starts, so the poster imagery
        // fades gradually into the solid panel color instead of hitting a
        // hard edge. The panel itself has no background of its own - by the
        // time content reaches it, this gradient is already fully solid.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        (HERO_HEIGHT_FRACTION - 0.22f) to Color.Transparent,
                        (HERO_HEIGHT_FRACTION + 0.06f) to MaterialTheme.colorScheme.background.copy(alpha = 0.45f),
                        1f to MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                    )
                )
        )

        Scaffold(containerColor = Color.Transparent) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(paddingValues)
                        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.welcome_to_filmy),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stringResource(Res.string.onboarding_country_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .alpha(0.7f)
                            .padding(top = 4.dp, bottom = 20.dp)
                    )

                    OutlinedButton(
                        onClick = { showCountryDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {}
                    ) {
                        Icon(
                            imageVector = FilmyIcons.Public,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = selectedCountryName,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = FilmyIcons.KeyboardArrowRight,
                            contentDescription = null
                        )
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                viewModel.complete(selectedCountry)
                                onDone()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text(stringResource(Res.string.continue_label))
                    }
                }
            }
        }
    }

    if (showCountryDialog) {
        RegionPickerDialog(
            selectedCountry = selectedCountry,
            onDismiss = { showCountryDialog = false },
            onCountrySelected = { code ->
                pickedCountry = code
                showCountryDialog = false
            }
        )
    }
}
