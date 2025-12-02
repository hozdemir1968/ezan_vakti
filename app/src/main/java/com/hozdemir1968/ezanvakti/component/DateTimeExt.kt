package com.hozdemir1968.ezanvakti.component

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

// String to date
fun String.toDate(pattern: String = "yyyy-MM-dd"): Date? {
    return try {
        SimpleDateFormat(pattern, Locale.getDefault()).parse(this)
    } catch (e: Exception) {
        null
    }
}

fun String.toShortDate(): String? {
    try {
        val shortDateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val dateTime = OffsetDateTime.parse(this)
        return dateTime.format(shortDateFormat)
    } catch (e: Exception) {
        return ""
    }
}

// String to datetime
fun String.toDateTime(pattern: String="yyy-MM-dd HH:mm:ss"): Date? {
    return try {
        SimpleDateFormat(pattern, Locale.getDefault()).parse(this)
    } catch (e: Exception) {
        null
    }
}

// Date to string
fun Date.formatTo(pattern: String): String {
    return SimpleDateFormat(pattern, Locale.getDefault()).format(this)
}

// String to formated datetime
fun String.formatDateTime(
    inputPattern: String="yyy-MM-dd HH:mm:ss",
    outputPattern: String = "dd.MM.yyy HH:ss"
): String {
    return try {
        val date= SimpleDateFormat(inputPattern, Locale.getDefault()).parse(this)
        SimpleDateFormat(outputPattern, Locale.getDefault()).format(date ?: return this)
    } catch (e: Exception) {
        this
    }
}

// Sadece tarih formatlama
fun String.formatDate(
    inputPattern: String = "yyyy-MM-dd HH:mm:ss",
    outputPattern: String = "dd.MM.yyyy"
): String {
    return formatDateTime(inputPattern, outputPattern)
}

// Sadece saat formatlama
fun String.formatTime(
    inputPattern: String = "yyyy-MM-dd HH:mm:ss",
    outputPattern: String = "HH:mm"
): String {
    return formatDateTime(inputPattern, outputPattern)
}

// Bugünün tarihini al
fun getTodayDate(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

// Tarih bugün mü kontrol et
fun String.isToday(): Boolean {
    return this == getTodayDate()
}

// Tarih bugünden sonra mı kontrol et
fun String.isAfterToday(): Boolean {
    val today = getTodayDate().toDate("yyyy-MM-dd")
    val thisDate = this.toDate("yyyy-MM-dd")
    return thisDate?.after(today) ?: false
}

// Tarih bugünden önce mi kontrol et
fun String.isBeforeToday(): Boolean {
    val today = getTodayDate().toDate("yyyy-MM-dd")
    val thisDate = this.toDate("yyyy-MM-dd")
    return thisDate?.before(today) ?: false
}

// Bugünden kaç gün sonra (pozitif) veya önce (negatif)
fun String.daysFromTodayWithSign(): Int {
    return try {
        val today = getTodayDate().toDate("yyyy-MM-dd")
        val thisDate = this.toDate("yyyy-MM-dd")

        if (today == null || thisDate == null) return 0

        val difference = thisDate.time - today.time
        val days = difference / (1000 * 60 * 60 * 24)
        days.toInt()
    } catch (e: Exception) {
        0
    }
}

fun String.daysFromTodayISO(): Int {
    return try {
        val today = LocalDate.now()
        val thisDate = LocalDate.parse(this.substringBefore('T'), DateTimeFormatter.ISO_LOCAL_DATE)
        ChronoUnit.DAYS.between(thisDate, today).toInt()
    } catch (e: Exception) {
        7
    }
}