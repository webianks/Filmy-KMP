package com.webianks.filmy.core.network

data class TmdbConfig(
    val accessToken: String,
    val isDebug: Boolean,
) {
    override fun toString() = "TmdbConfig(accessToken=██, isDebug=$isDebug)"
}
