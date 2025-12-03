package com.hozdemir1968.ezanvakti.data.db

import com.hozdemir1968.ezanvakti.data.model_entity.DailyEntity
import com.hozdemir1968.ezanvakti.data.model_entity.PrayerTimeEntity
import com.hozdemir1968.ezanvakti.data.model.Daily
import com.hozdemir1968.ezanvakti.data.model.PrayerTime

class SimpleCacheManager : CacheManager(
    object : PrayerTimeDao {
        override suspend fun getPrayerTime(townId: Int, currentDate: String): PrayerTimeEntity? = null
        override suspend fun getPrayerTimes(townId: Int, currentDate: String): List<PrayerTimeEntity> = listOf()
        override suspend fun insertPrayerTime(prayerTime: PrayerTimeEntity) {}
        override suspend fun deleteOldCache(currentDate: String) {}
        override suspend fun deleteByTownId(townId: Int) {}
    },
    object : DailyDao {
        override suspend fun getDaily(): DailyEntity? = null
        override suspend fun insertDaily(daily: DailyEntity) {}
        override suspend fun deleteOldDaily() {
        }
    }
) {
    override suspend fun getCachedPrayerTime(townId: Int): PrayerTimeEntity? = null
    override suspend fun getCachedPrayerTimes(townId: Int): List<PrayerTimeEntity> = listOf()
    override suspend fun cachePrayerTime(prayerTime: PrayerTime) {}
    override suspend fun clearTownCache(townId: Int) {}
    override suspend fun getCachedDaily(): DailyEntity? = null
    override suspend fun cacheDaily(daily: Daily) {}
    override suspend fun clearOldDaily() {}
}
