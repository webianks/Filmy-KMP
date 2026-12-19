package com.webianks.filmy.feature.account.presentation.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.webianks.filmy.core.designsystem.resources.default_avatar
import com.webianks.filmy.core.ui.ImageConfig
import com.webianks.filmy.feature.account.domain.Profile
import com.webianks.filmy.feature.account.presentation.LoginViewModel
import com.webianks.filmy.feature.account.presentation.resources.Res
import com.webianks.filmy.feature.account.presentation.resources.cancel
import com.webianks.filmy.feature.account.presentation.resources.ic_logout
import com.webianks.filmy.feature.account.presentation.resources.login_message
import com.webianks.filmy.feature.account.presentation.resources.login_message_benefit
import com.webianks.filmy.feature.account.presentation.resources.login_now
import com.webianks.filmy.feature.account.presentation.resources.logout
import com.webianks.filmy.feature.account.presentation.resources.logout_confirmation
import com.webianks.filmy.feature.account.presentation.resources.yes
import com.webianks.filmy.feature.account.presentation.signin.rememberSignInLauncher
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.webianks.filmy.core.designsystem.resources.Res as DesignRes

@Composable
fun AccountLoginCard(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val isAuthenticating by viewModel.isAuthenticating.collectAsStateWithLifecycle()
    val isLoggingOut by viewModel.isLoggingOut.collectAsStateWithLifecycle()
    val startSignIn = rememberSignInLauncher(viewModel)
    var showLogoutDialog by remember { mutableStateOf(false) }

    LoginCard(
        profile = profile,
        onLoginClick = startSignIn,
        onLogoutClick = { showLogoutDialog = true },
        isLoading = isAuthenticating || isLoggingOut,
        modifier = modifier,
    )

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            text = { Text(stringResource(Res.string.logout_confirmation)) },
            confirmButton = {
                Button(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(Res.string.cancel))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                ) {
                    Text(stringResource(Res.string.yes))
                }
            },
        )
    }
}

@Composable
fun LoginCard(
    profile: Profile?,
    onLoginClick: () -> Unit,
    onLogoutClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 32.dp)
            .dropShadow(
                shape = RoundedCornerShape(12.dp),
                shadow = Shadow(
                    radius = 16.dp,
                    spread = 0.dp,
                    offset = DpOffset(0.dp, 4.dp),
                    alpha = 0.06f,
                    color = MaterialTheme.colorScheme.scrim,
                ),
            ),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = profile?.avatarUrl(),
                    contentDescription = null,
                    placeholder = painterResource(DesignRes.drawable.default_avatar),
                    error = painterResource(DesignRes.drawable.default_avatar),
                    modifier = Modifier
                        .size(62.dp)
                        .padding(4.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1.0f)) {
                    Text(
                        text = profile?.name ?: stringResource(Res.string.login_message),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.alpha(0.9f),
                    )
                    Text(
                        text = profile?.username ?: stringResource(Res.string.login_message_benefit),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.alpha(0.6f),
                    )

                    if (profile == null) {
                        Button(
                            onClick = onLoginClick,
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .width(100.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            enabled = !isLoading,
                        ) {
                            Text(text = stringResource(Res.string.login_now))
                        }
                    }
                }

                if (profile != null) {
                    IconButton(onClick = onLogoutClick, enabled = !isLoading) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_logout),
                            contentDescription = stringResource(Res.string.logout),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            if (isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

private fun Profile.avatarUrl(): String? =
    tmdbAvatarPath?.let { ImageConfig.BASE_URL + it }
        ?: gravatarHash?.let { "https://www.gravatar.com/avatar/$it.jpg?s=500" }
