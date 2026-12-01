package com.dam.pasaporteapp.model

import com.google.gson.annotations.SerializedName

data class CountryDetailResponse(
    @SerializedName("name") val name: String,
    @SerializedName("nativeName") val nativeName: String? = null,
    @SerializedName("capital") val capital: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("subregion") val subregion: String? = null,
    @SerializedName("population") val population: Long? = null,
    @SerializedName("area") val area: Double? = null,
    @SerializedName("flags") val flags: FlagsResponse? = null,
    @SerializedName("languages") val languages: List<LanguageResponse>? = null,
    @SerializedName("currencies") val currencies: List<CurrencyResponse>? = null
)

data class LanguageResponse(
    @SerializedName("name") val name: String? = null
)

data class CurrencyResponse(
    @SerializedName("name") val name: String? = null,
    @SerializedName("symbol") val symbol: String? = null
)