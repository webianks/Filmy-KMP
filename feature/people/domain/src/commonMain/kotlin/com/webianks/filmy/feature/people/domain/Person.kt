package com.webianks.filmy.feature.people.domain

data class Person(
    val id: Int,
    val name: String,
    val profilePath: String?,
    val knownForDepartment: String?,
)
