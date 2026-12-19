package com.webianks.filmy.feature.account.presentation.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.webianks.filmy.feature.account.presentation.LoginViewModel
import org.koin.compose.viewmodel.koinViewModel

// Opens TMDB's approval page and finishes signing in once the user comes back. Returns what
// starts it.
@Composable
fun rememberSignInLauncher(viewModel: LoginViewModel = koinViewModel()): () -> Unit {
    val openApprovalPage = rememberApprovalPageOpener()
    val approvalUrl by viewModel.approvalUrl.collectAsStateWithLifecycle()

    LaunchedEffect(approvalUrl) {
        approvalUrl?.let { url ->
            viewModel.onApprovalPageOpened()
            openApprovalPage(url)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onReturnedFromApproval() }

    return viewModel::login
}

@Composable
internal expect fun rememberApprovalPageOpener(): (url: String) -> Unit
