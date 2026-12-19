package com.webianks.filmy.feature.account.domain

import kotlinx.coroutines.flow.Flow

// Signing in with TMDB: the user approves a request token on TMDB's site, then it's exchanged
// for the user's access token and a session. The calls throw DataException.
interface AuthRepository {
    // The signed-in user's profile, null when signed out.
    val profile: Flow<Profile?>

    suspend fun createRequestToken(): String

    // Saves the session, list access and profile. Fails if the user didn't approve the token.
    suspend fun completeLogin(requestToken: String)

    // Always signs out locally; revoking on TMDB is best effort.
    suspend fun logout()

    // Drops a saved profile that has no session left, such as after an interrupted logout.
    suspend fun clearStaleProfile()
}

fun tmdbApprovalUrl(requestToken: String): String = "https://www.themoviedb.org/auth/access?request_token=$requestToken"
