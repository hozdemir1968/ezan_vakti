package com.hozdemir1968.ezanvakti.data.repository

import com.hozdemir1968.ezanvakti.component.daysFromTodayISO
import com.hozdemir1968.ezanvakti.component.daysFromTodayWithSign
import com.hozdemir1968.ezanvakti.component.formatDate
import com.hozdemir1968.ezanvakti.data.api.ApiService
import com.hozdemir1968.ezanvakti.data.api.CityRequest
import com.hozdemir1968.ezanvakti.data.api.PrayerTimeRequest
import com.hozdemir1968.ezanvakti.data.api.TownRequest
import com.hozdemir1968.ezanvakti.data.db.CacheManager
import com.hozdemir1968.ezanvakti.data.db.toDaily
import com.hozdemir1968.ezanvakti.data.db.toPrayerTime
import com.hozdemir1968.ezanvakti.data.model.City
import com.hozdemir1968.ezanvakti.data.model.Country
import com.hozdemir1968.ezanvakti.data.model.Daily
import com.hozdemir1968.ezanvakti.data.model.PrayerTime
import com.hozdemir1968.ezanvakti.data.model.Town
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.OffsetDateTime

class PrayerTimeRepository(
    private val apiService: ApiService,
    private val cacheManager: CacheManager?
) {

    suspend fun getCountries(): ApiResult<List<Country>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCountries()
            if (response.isSuccessful) {
                val countries = response.body() ?: listOf()
                ApiResult.Success(countries)
            } else {
                ApiResult.Error("Failed to fetch countries: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun getCities(countryId: Int): ApiResult<List<City>> = withContext(Dispatchers.IO) {
        try {
            val request = CityRequest(countryId = countryId)
            val response = apiService.getCities(request)
            if (response.isSuccessful) {
                val cities = response.body() ?: listOf()
                ApiResult.Success(cities)
            } else {
                ApiResult.Error("Failed to fetch cities: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun getTowns(cityId: Int): ApiResult<List<Town>> = withContext(Dispatchers.IO) {
        try {
            val request = TownRequest(stateId = cityId)
            val response = apiService.getTowns(request)
            if (response.isSuccessful) {
                val towns = response.body() ?: listOf()
                ApiResult.Success(towns)
            } else {
                ApiResult.Error("Failed to fetch towns: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun getPrayerTimes(townId: Int): ApiResult<List<PrayerTime>> =
        withContext(Dispatchers.IO) {
            try {
                // CACHE DEN AL
                val cachedPrayerTime = cacheManager?.getCachedPrayerTimes(townId)
                if (cachedPrayerTime !=null && cachedPrayerTime.isNotEmpty()) {
                    val saveDate=cachedPrayerTime.first().cacheDate
                    val fark=saveDate.daysFromTodayISO()
                    if (fark<1) {
                        val prayerTimeList = cachedPrayerTime.map { item ->
                            item.toPrayerTime()
                        }
                        return@withContext ApiResult.Success(prayerTimeList)
                    }
                }
                // API DEN AL
                val request = PrayerTimeRequest(townId = townId)
                val response = apiService.getPrayerTimes(request)
                if (response.isSuccessful) {
                    val prayerTimesResponse = response.body() ?: listOf()
                    val today= LocalDate.now()
                    val newPrayerTimesResponse=prayerTimesResponse.filter { data->
                        val offsetDateTime= OffsetDateTime.parse(data.gregorianDateLongIso8601)
                        val recordDate=offsetDateTime.toLocalDate()
                        !recordDate.isBefore(today)
                    }
                    val prayerTimes = newPrayerTimesResponse.mapIndexed { index, response ->
                        PrayerTime(
                            id = index + 1,
                            fajr = response.fajr,
                            sunrise = response.sunrise,
                            dhuhr = response.dhuhr,
                            asr = response.asr,
                            maghrib = response.maghrib,
                            isha = response.isha,
                            shapeMoonUrl = response.shapeMoonUrl,
                            astronomicalSunset = response.astronomicalSunset,
                            astronomicalSunrise = response.astronomicalSunrise,
                            hijriDateShort = response.hijriDateShort,
                            hijriDateShortIso8601 = response.hijriDateShortIso8601,
                            hijriDateLong = response.hijriDateLong,
                            hijriDateLongIso8601 = response.hijriDateLongIso8601,
                            qiblaTime = response.qiblaTime,
                            gregorianDateShort = response.gregorianDateShort,
                            gregorianDateShortIso8601 = response.gregorianDateShortIso8601,
                            gregorianDateLong = response.gregorianDateLong,
                            gregorianDateLongIso8601 = response.gregorianDateLongIso8601,
                            greenwichMeanTimeZone = response.greenwichMeanTimeZone,
                            townId = townId
                        )
                    }
                    prayerTimes.forEach { prayerTime ->
                        cacheManager?.cachePrayerTime(prayerTime)
                    }
                    ApiResult.Success(prayerTimes)
                } else {
                    ApiResult.Error("Failed to fetch prayer times: ${response.code()}")
                }
            } catch (e: Exception) {
                ApiResult.Error(e.message ?: "Unknown error occurred")
            }
        }

    suspend fun getDaily(): ApiResult<Daily> = withContext(Dispatchers.IO) {
        try {
            // CACHE DEN AL
            val cachedDaily = cacheManager?.getCachedDaily()
            if (cachedDaily !=null) {
                val saveDate=cachedDaily.cacheDate
                val fark=saveDate.daysFromTodayISO()
                if (fark<1) {
                    val daily = cachedDaily.toDaily()
                    return@withContext ApiResult.Success(daily)
                }
            }
            // API DEN AL
            val response = apiService.getDaily()
            if (response.isSuccessful) {
                val daily = response.body()
                if (daily != null) {
                    cacheManager?.cacheDaily(daily)
                    ApiResult.Success(daily)
                } else {
                    ApiResult.Error("Failed to fetch daily data")
                }
            } else {
                ApiResult.Error("Failed to fetch daily data: ${response.code()}")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unknown error occurred")
        }
    }

    suspend fun clearCache(townId: Int) {
        cacheManager?.clearTownCache(townId)
        cacheManager?.clearOldDaily()
    }
}

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}
