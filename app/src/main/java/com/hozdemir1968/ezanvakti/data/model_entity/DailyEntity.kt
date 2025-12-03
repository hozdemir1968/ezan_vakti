package com.hozdemir1968.ezanvakti.data.model_entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dailies")
data class DailyEntity(
    @PrimaryKey
    val id: Int,
    val dayOfYear: Int?,
    val verse: String?,
    val verseSource: String?,
    val hadith: String?,
    val hadithSource: String?,
    val pray: String?,
    val praySource: String?,
    val cacheDate: String
)
