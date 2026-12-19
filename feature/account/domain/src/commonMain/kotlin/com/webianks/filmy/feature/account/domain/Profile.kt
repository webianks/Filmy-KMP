package com.webianks.filmy.feature.account.domain

data class Profile(
    val id: Int,
    val name: String?,
    val username: String?,
    val tmdbAvatarPath: String?,
    val gravatarHash: String?,
)
