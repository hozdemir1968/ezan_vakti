package com.hozdemir1968.ezanvakti.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hozdemir1968.ezanvakti.data.dataclass.DailyEntity
import com.hozdemir1968.ezanvakti.data.dataclass.PrayerTimeEntity

@Dao
interface PrayerTimeDao {

    @Query("SELECT * FROM prayer_times WHERE townId = :townId AND cacheDate = :currentDate LIMIT 1")
    suspend fun getPrayerTime(townId: Int, currentDate: String): PrayerTimeEntity?

    @Query("SELECT * FROM prayer_times WHERE townId = :townId AND cacheDate = :currentDate")
    suspend fun getPrayerTimes(townId: Int, currentDate: String): List<PrayerTimeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerTime(prayerTime: PrayerTimeEntity)

    @Query("DELETE FROM prayer_times WHERE cacheDate != :currentDate")
    suspend fun deleteOldCache(currentDate: String)

    @Query("DELETE FROM prayer_times WHERE townId = :townId")
    suspend fun deleteByTownId(townId: Int)
}
