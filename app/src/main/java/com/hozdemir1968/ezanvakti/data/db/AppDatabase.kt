package com.hozdemir1968.ezanvakti.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hozdemir1968.ezanvakti.data.model_entity.PrayerTimeEntity
import com.hozdemir1968.ezanvakti.data.model_entity.DailyEntity

@Database(
    entities = [PrayerTimeEntity::class, DailyEntity::class],
    version =8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prayerTimeDao(): PrayerTimeDao
    abstract fun dailyDao(): DailyDao //

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val appContext = context.applicationContext
                    ?: throw IllegalStateException("Application context is null!")
                val instance = Room.databaseBuilder(
                    appContext,
                    AppDatabase::class.java,
                    "prayer_app_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }

        fun destroyInstance() {
            INSTANCE = null
        }
    }
}
