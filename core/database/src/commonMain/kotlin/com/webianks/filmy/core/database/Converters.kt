package com.webianks.filmy.core.database

import androidx.room.TypeConverter
import com.webianks.filmy.core.database.entity.StoredAvatar
import com.webianks.filmy.core.database.entity.StoredCollection
import com.webianks.filmy.core.database.entity.StoredGenre
import com.webianks.filmy.core.database.entity.StoredProductionCompany
import com.webianks.filmy.core.database.entity.StoredProductionCountry
import com.webianks.filmy.core.database.entity.StoredSpokenLanguage
import com.webianks.filmy.core.database.entity.StoredTrailers
import com.webianks.filmy.core.database.entity.StoredVideos
import kotlinx.serialization.json.Json

internal class Converters {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private inline fun <reified T> decodeOrNull(value: String?): T? =
        if (value.isNullOrEmpty()) null else runCatching { json.decodeFromString<T>(value) }.getOrNull()

    private inline fun <reified T> decodeList(value: String?): List<T> =
        decodeOrNull<List<T>>(value) ?: emptyList()

    @TypeConverter
    fun toIntList(value: String?): List<Int> = decodeList(value)

    @TypeConverter
    fun fromIntList(list: List<Int>): String = json.encodeToString(list)

    @TypeConverter
    fun toCollection(value: String?): StoredCollection? = decodeOrNull(value)

    @TypeConverter
    fun fromCollection(collection: StoredCollection?): String? =
        collection?.let(json::encodeToString)

    @TypeConverter
    fun toGenres(value: String?): List<StoredGenre> = decodeList(value)

    @TypeConverter
    fun fromGenres(genres: List<StoredGenre>): String = json.encodeToString(genres)

    @TypeConverter
    fun toProductionCompanies(value: String?): List<StoredProductionCompany> = decodeList(value)

    @TypeConverter
    fun fromProductionCompanies(companies: List<StoredProductionCompany>): String =
        json.encodeToString(companies)

    @TypeConverter
    fun toProductionCountries(value: String?): List<StoredProductionCountry> = decodeList(value)

    @TypeConverter
    fun fromProductionCountries(countries: List<StoredProductionCountry>): String =
        json.encodeToString(countries)

    @TypeConverter
    fun toSpokenLanguages(value: String?): List<StoredSpokenLanguage> = decodeList(value)

    @TypeConverter
    fun fromSpokenLanguages(languages: List<StoredSpokenLanguage>): String =
        json.encodeToString(languages)

    @TypeConverter
    fun toTrailers(value: String?): StoredTrailers? = decodeOrNull(value)

    @TypeConverter
    fun fromTrailers(trailers: StoredTrailers?): String? = trailers?.let(json::encodeToString)

    @TypeConverter
    fun toVideos(value: String?): StoredVideos? = decodeOrNull(value)

    @TypeConverter
    fun fromVideos(videos: StoredVideos?): String? = videos?.let(json::encodeToString)

    @TypeConverter
    fun toAvatar(value: String?): StoredAvatar? = decodeOrNull(value)

    @TypeConverter
    fun fromAvatar(avatar: StoredAvatar?): String? = avatar?.let(json::encodeToString)
}
