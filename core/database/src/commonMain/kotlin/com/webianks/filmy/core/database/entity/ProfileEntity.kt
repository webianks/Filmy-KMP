package com.webianks.filmy.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    val avatar: StoredAvatar? = null,
    @PrimaryKey val id: Int? = null,
    val iso6391: String? = null,
    val iso31661: String? = null,
    val name: String? = null,
    val includeAdult: Boolean? = null,
    val username: String? = null,
)
