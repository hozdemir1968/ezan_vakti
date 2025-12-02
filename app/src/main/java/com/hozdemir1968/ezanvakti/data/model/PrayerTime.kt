package com.hozdemir1968.ezanvakti.data.model

import com.google.gson.annotations.SerializedName
import com.hozdemir1968.ezanvakti.component.formatDateTime

data class PrayerTime(
    @SerializedName("id")
    val id:Int,
    @SerializedName("fajr")
    val fajr: String?,
    @SerializedName("sunrise")
    val sunrise: String?,
    @SerializedName("dhuhr")
    val dhuhr: String?,
    @SerializedName("asr")
    val asr: String?,
    @SerializedName("maghrib")
    val maghrib: String?,
    @SerializedName("isha")
    val isha: String?,
    @SerializedName("shapeMoonUrl")
    val shapeMoonUrl: String?,
    @SerializedName("astronomicalSunset")
    val astronomicalSunset: String?,
    @SerializedName("astronomicalSunrise")
    val astronomicalSunrise: String?,
    @SerializedName("hijriDateShort")
    val hijriDateShort: String?,
    @SerializedName("hijriDateShortIso8601")
    val hijriDateShortIso8601: String?,
    @SerializedName("hijriDateLong")
    val hijriDateLong: String?,
    @SerializedName("hijriDateLongIso8601")
    val hijriDateLongIso8601: String?,
    @SerializedName("qiblaTime")
    val qiblaTime: String?,
    @SerializedName("gregorianDateShort")
    val gregorianDateShort: String?,
    @SerializedName("gregorianDateShortIso8601")
    val gregorianDateShortIso8601: String?,
    @SerializedName("gregorianDateLong")
    val gregorianDateLong: String?,
    @SerializedName("gregorianDateLongIso8601")
    val gregorianDateLongIso8601: String?,
    @SerializedName("greenwichMeanTimeZone")
    val greenwichMeanTimeZone: Int?,
    @SerializedName("townId")
    val townId: Int
) {
    // Namaz vakitlerini formatlı şekilde al
    fun getFormattedFajr(): String = fajr.formatTime() ?: "--:--"
    fun getFormattedSunrise(): String = sunrise.formatTime() ?: "--:--"
    fun getFormattedDhuhr(): String = dhuhr.formatTime() ?: "--:--"
    fun getFormattedAsr(): String = asr.formatTime() ?: "--:--"
    fun getFormattedMaghrib(): String = maghrib.formatTime() ?: "--:--"
    fun getFormattedIsha(): String = isha.formatTime() ?: "--:--"

    // Tarihleri formatlı şekilde al
    fun getFormattedGregorianDate(): String = gregorianDateLong.formatDate() ?: gregorianDateShort.formatDate() ?: "--"
    fun getFormattedHijriDate(): String = hijriDateLong ?: hijriDateShort ?: "--"

}

// Extension functions
private fun String?.formatTime(): String? {
    return this?.formatDateTime("HH:mm:ss", "HH:mm")
}

private fun String?.formatDate(): String? {
    return this?.formatDateTime("yyyy-MM-dd", "dd.MM.yyyy")
}
