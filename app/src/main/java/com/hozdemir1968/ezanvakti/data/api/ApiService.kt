package com.hozdemir1968.ezanvakti.data.api

import com.hozdemir1968.ezanvakti.data.model.City
import com.hozdemir1968.ezanvakti.data.model.Country
import com.hozdemir1968.ezanvakti.data.model.Daily
import com.hozdemir1968.ezanvakti.data.model.PrayerTime
import com.hozdemir1968.ezanvakti.data.model.Town
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("countries")
    suspend fun getCountries(): Response<List<Country>>

    @POST("states")
    suspend fun getCities(@Body request: CityRequest): Response<List<City>>

    @POST("towns")
    suspend fun getTowns(@Body request: TownRequest): Response<List<Town>>

    @POST("prayertimes")
    suspend fun getPrayerTimes(@Body request: PrayerTimeRequest): Response<List<PrayerTime>>

    @GET("daily")
    suspend fun getDaily(): Response<Daily>
}

data class CityRequest(
    val countryId: Int
)

data class TownRequest(
    val stateId: Int
)

data class PrayerTimeRequest(
    val townId: Int
)
