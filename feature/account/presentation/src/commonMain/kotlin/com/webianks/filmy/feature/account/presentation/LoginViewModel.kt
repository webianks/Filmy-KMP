package com.webianks.filmy.feature.account.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webianks.filmy.core.domain.session.SessionRepository
import com.webianks.filmy.feature.account.domain.AuthRepository
import com.webianks.filmy.feature.account.domain.Profile
import com.webianks.filmy.feature.account.domain.tmdbApprovalUrl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Every screen with a sign-in button shares the same profile and list access, so signing in or
// out on one shows on all of them.
class LoginViewModel(
    private val auth: AuthRepository,
    session: SessionRepository,
) : ViewModel() {

    val profile: StateFlow<Profile?> = auth.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // False while signed in means the sign-in predates lists, and signing in again fixes it.
    // Null until read, so a signed-in user isn't asked to sign in again meanwhile.
    val canManageLists: StateFlow<Boolean?> = session.canManageLists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // True from starting a sign-in until it succeeds or fails, closing TMDB's page included.
    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    // TMDB's page for approving the sign-in. The screen opens it, then calls onApprovalPageOpened.
    private val _approvalUrl = MutableStateFlow<String?>(null)
    val approvalUrl: StateFlow<String?> = _approvalUrl.asStateFlow()

    private var requestToken: String? = null

    init {
        viewModelScope.launch { attempt { auth.clearStaleProfile() } }
    }

    fun login() {
        if (_isAuthenticating.value) return
        _isAuthenticating.value = true
        viewModelScope.launch {
            val started = attempt {
                val token = auth.createRequestToken()
                requestToken = token
                _approvalUrl.value = tmdbApprovalUrl(token)
            }
            if (!started) _isAuthenticating.value = false
        }
    }

    fun onApprovalPageOpened() {
        _approvalUrl.value = null
    }

    // Called when the user comes back from TMDB's page. Fails if they closed it without approving.
    fun onReturnedFromApproval() {
        val token = requestToken ?: return
        requestToken = null
        viewModelScope.launch {
            attempt { auth.completeLogin(token) }
            _isAuthenticating.value = false
        }
    }

    fun logout() {
        if (_isLoggingOut.value) return
        _isLoggingOut.value = true
        viewModelScope.launch {
            attempt { auth.logout() }
            _isLoggingOut.value = false
        }
    }
}
