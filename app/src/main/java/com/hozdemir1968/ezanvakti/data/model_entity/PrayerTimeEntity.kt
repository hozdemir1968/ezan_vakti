package com.hozdemir1968.ezanvakti.data.model_entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_times")
data class PrayerTimeEntity(
    @PrimaryKey
    val id: Int,
    val fajr: String?,
    val sunrise: String?,
    val dhuhr: String?,
    val asr: String?,
    val maghrib: String?,
    val isha: String?,
    val shapeMoonUrl: String?,
    val astronomicalSunset: String?,
    val astronomicalSunrise: String?,
    val hijriDateShort: String?,
    val hijriDateShortIso8601: String?,
    val hijriDateLong: String?,
    val hijriDateLongIso8601: String?,
    val qiblaTime: String?,
    val gregorianDateShort: String?,
    val gregorianDateShortIso8601: String?,
    val gregorianDateLong: String?,
    val gregorianDateLongIso8601: String?,
    val greenwichMeanTimeZone: Int?,
    val townId: Int,
    val cacheDate: String
)