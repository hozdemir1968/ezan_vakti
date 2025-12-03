package com.hozdemir1968.ezanvakti.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hozdemir1968.ezanvakti.data.model_entity.DailyEntity

@Dao
interface DailyDao {

    @Query("SELECT * FROM dailies LIMIT 1")
    suspend fun getDaily(): DailyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDaily(daily: DailyEntity)

    @Query("DELETE FROM dailies")
    suspend fun deleteOldDaily()
}
