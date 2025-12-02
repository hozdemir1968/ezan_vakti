package com.hozdemir1968.ezanvakti.data.model

data class TownInfo(
    val townId: Int,
    val townCode: String,
    val townName: String,
    val cityId: Int,
    val cityName: String,
    val countryName: String
)
