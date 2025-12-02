package com.hozdemir1968.ezanvakti.data.model

import com.google.gson.annotations.SerializedName

data class City(
    @SerializedName("id")
    val id: Int,

    @SerializedName("code")
    val code: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("countryId")
    val countryId: Int
)
