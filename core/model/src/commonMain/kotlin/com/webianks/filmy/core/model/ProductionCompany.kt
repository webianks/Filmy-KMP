package com.webianks.filmy.core.model

data class ProductionCompany(
    val id: Int,
    val name: String,
    val logoPath: String?,
    /** ISO 3166-1 country code. */
    val originCountry: String?,
)
