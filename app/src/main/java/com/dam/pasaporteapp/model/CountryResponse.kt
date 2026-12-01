package com.dam.pasaporteapp.model

import com.google.gson.annotations.SerializedName

data class CountryResponse(
    @SerializedName("alpha2Code") val alpha2Code: String,
    @SerializedName("name") val name: String,
    @SerializedName("capital") val capital: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("flags") val flags: FlagsResponse? = null
)

data class FlagsResponse(
    @SerializedName("png") val png: String? = null,
    @SerializedName("svg") val svg: String? = null
)