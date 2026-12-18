package com.webianks.filmy.core.data.mappers

import com.webianks.filmy.core.data.dtos.CollectionDto
import com.webianks.filmy.core.data.dtos.GenreDto
import com.webianks.filmy.core.data.dtos.ProductionCompanyDto
import com.webianks.filmy.core.data.dtos.ProductionCountryDto
import com.webianks.filmy.core.data.dtos.SpokenLanguageDto
import com.webianks.filmy.core.data.dtos.TmdbListDto
import com.webianks.filmy.core.model.Genre
import com.webianks.filmy.core.model.MovieCollection
import com.webianks.filmy.core.model.ProductionCompany
import com.webianks.filmy.core.model.ProductionCountry
import com.webianks.filmy.core.model.SpokenLanguage
import com.webianks.filmy.core.model.UserList

fun GenreDto.toModel(): Genre? = Genre(
    id = id ?: return null,
    name = name.orEmpty(),
)

fun CollectionDto.toModel(): MovieCollection? = MovieCollection(
    id = id ?: return null,
    name = name.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
)

fun ProductionCompanyDto.toModel(): ProductionCompany? = ProductionCompany(
    id = id ?: return null,
    name = name.orEmpty(),
    logoPath = logoPath,
    originCountry = originCountry?.takeIf { it.isNotBlank() },
)

fun ProductionCountryDto.toModel(): ProductionCountry? = ProductionCountry(
    countryCode = iso31661?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
)

fun SpokenLanguageDto.toModel(): SpokenLanguage? = SpokenLanguage(
    languageCode = iso6391?.takeIf { it.isNotBlank() } ?: return null,
    name = name.orEmpty(),
    englishName = englishName?.takeIf { it.isNotBlank() },
)

internal fun TmdbListDto.toModel(): UserList? = UserList(
    id = id ?: return null,
    name = name.orEmpty(),
    description = description?.takeIf { it.isNotBlank() },
    itemCount = itemCount ?: 0,
    posterPath = posterPath,
)
