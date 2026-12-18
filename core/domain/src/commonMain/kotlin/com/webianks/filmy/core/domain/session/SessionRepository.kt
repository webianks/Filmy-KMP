package com.webianks.filmy.core.domain.session

import kotlinx.coroutines.flow.Flow

interface SessionRepository {

    val isLoggedIn: Flow<Boolean>

    // False for someone who signed in before lists moved to TMDB's v4 API: they sign in again.
    val canManageLists: Flow<Boolean>
}
