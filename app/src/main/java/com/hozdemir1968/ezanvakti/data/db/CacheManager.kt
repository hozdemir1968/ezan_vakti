package com.hozdemir1968.ezanvakti.data.db

import com.hozdemir1968.ezanvakti.data.model_entity.DailyEntity
import com.hozdemir1968.ezanvakti.data.model_entity.PrayerTimeEntity
import com.hozdemir1968.ezanvakti.data.model.Daily
import com.hozdemir1968.ezanvakti.data.model.PrayerTime
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

open class CacheManager(private val prayerTimeDao: PrayerTimeDao, private val dailyDao: DailyDao) {

    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    open suspend fun getCachedPrayerTime(townId: Int): PrayerTimeEntity? {
        val currentDate = getCurrentDate()
        return prayerTimeDao.getPrayerTime(townId, currentDate)
    }

    open suspend fun getCachedPrayerTimes(townId: Int): List<PrayerTimeEntity> {
        val currentDate = getCurrentDate()
        return prayerTimeDao.getPrayerTimes(townId, currentDate)
    }

    open suspend fun cachePrayerTime(prayerTime: PrayerTime) {
        val currentDate = getCurrentDate()
        val entity = PrayerTimeEntity(
            id = prayerTime.id,
            fajr = prayerTime.fajr,
            sunrise = prayerTime.sunrise,
            dhuhr = prayerTime.dhuhr,
            asr = prayerTime.asr,
            maghrib = prayerTime.maghrib,
            isha = prayerTime.isha,
            shapeMoonUrl = prayerTime.shapeMoonUrl,
            astronomicalSunset = prayerTime.astronomicalSunset,
            astronomicalSunrise = prayerTime.astronomicalSunrise,
            hijriDateShort = prayerTime.hijriDateShort,
            hijriDateShortIso8601 = prayerTime.hijriDateShortIso8601,
            hijriDateLong = prayerTime.hijriDateLong,
            hijriDateLongIso8601 = prayerTime.hijriDateLongIso8601,
            qiblaTime = prayerTime.qiblaTime,
            gregorianDateShort = prayerTime.gregorianDateShort,
            gregorianDateShortIso8601 = prayerTime.gregorianDateShortIso8601,
            gregorianDateLong = prayerTime.gregorianDateLong,
            gregorianDateLongIso8601 = prayerTime.gregorianDateLongIso8601,
            greenwichMeanTimeZone = prayerTime.greenwichMeanTimeZone,
            townId = prayerTime.townId,
            cacheDate = currentDate
        )
        prayerTimeDao.insertPrayerTime(entity)
        prayerTimeDao.deleteOldCache(currentDate)
    }

    open suspend fun clearTownCache(townId: Int) {
        prayerTimeDao.deleteByTownId(townId)
    }


    open suspend fun getCachedDaily(): DailyEntity? {
        return dailyDao.getDaily()
    }

    open suspend fun cacheDaily(daily: Daily) {
        dailyDao.deleteOldDaily()
        val currentDate = getCurrentDate()
        val entity = DailyEntity(
            id = daily.id,
            dayOfYear = daily.dayOfYear,
            verse = daily.verse,
            verseSource = daily.verseSource,
            hadith = daily.hadith,
            hadithSource = daily.hadithSource,
            pray = daily.pray,
            praySource = daily.praySource,
            cacheDate = currentDate
        )
        dailyDao.insertDaily(entity)
    }

    open suspend fun clearOldDaily() {
        dailyDao.deleteOldDaily()
    }
}

fun PrayerTimeEntity.toPrayerTime(): PrayerTime {
    return PrayerTime(
        id = this.id,
        fajr = this.fajr,
        sunrise = this.sunrise,
        dhuhr = this.dhuhr,
        asr = this.asr,
        maghrib = this.maghrib,
        isha = this.isha,
        shapeMoonUrl = this.shapeMoonUrl,
        astronomicalSunset = this.astronomicalSunset,
        astronomicalSunrise = this.astronomicalSunrise,
        hijriDateShort = this.hijriDateShort,
        hijriDateShortIso8601 = this.hijriDateShortIso8601,
        hijriDateLong = this.hijriDateLong,
        hijriDateLongIso8601 = this.hijriDateLongIso8601,
        qiblaTime = this.qiblaTime,
        gregorianDateShort = this.gregorianDateShort,
        gregorianDateShortIso8601 = this.gregorianDateShortIso8601,
        gregorianDateLong = this.gregorianDateLong,
        gregorianDateLongIso8601 = this.gregorianDateLongIso8601,
        greenwichMeanTimeZone = this.greenwichMeanTimeZone,
        townId = this.townId
    )
}

fun DailyEntity.toDaily(): Daily {
    return Daily(
        id = this.id,
        dayOfYear = this.dayOfYear,
        verse = this.verse,
        verseSource = this.verseSource,
        hadith = this.hadith,
        hadithSource = this.hadithSource,
        pray = this.pray,
        praySource = this.praySource
    )
}
