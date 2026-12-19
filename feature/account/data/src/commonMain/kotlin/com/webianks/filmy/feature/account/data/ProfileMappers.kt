package com.webianks.filmy.feature.account.data

import com.webianks.filmy.core.database.entity.ProfileEntity
import com.webianks.filmy.core.database.entity.StoredAvatar
import com.webianks.filmy.core.database.entity.StoredGravatar
import com.webianks.filmy.core.database.entity.StoredTmdbAvatar
import com.webianks.filmy.feature.account.domain.Profile

internal fun AccountDto.toEntity(): ProfileEntity = ProfileEntity(
    avatar = avatar?.let {
        StoredAvatar(
            gravatar = it.gravatar?.let { gravatar -> StoredGravatar(hash = gravatar.hash) },
            tmdb = it.tmdb?.let { tmdb -> StoredTmdbAvatar(avatarPath = tmdb.avatarPath) },
        )
    },
    id = id,
    iso6391 = iso6391,
    iso31661 = iso31661,
    name = name,
    includeAdult = includeAdult,
    username = username,
)

internal fun ProfileEntity.toModel(): Profile? = Profile(
    id = id ?: return null,
    name = name?.takeIf { it.isNotBlank() },
    username = username?.takeIf { it.isNotBlank() },
    tmdbAvatarPath = avatar?.tmdb?.avatarPath?.takeIf { it.isNotBlank() },
    gravatarHash = avatar?.gravatar?.hash?.takeIf { it.isNotBlank() },
)
