package com.hozdemir1968.ezanvakti.data.model

import com.google.gson.annotations.SerializedName

data class Daily(
    @SerializedName("id")
    val id: Int,

    @SerializedName("dayOfYear")
    val dayOfYear: Int?,

    @SerializedName("verse")
    val verse: String?,

    @SerializedName("verseSource")
    val verseSource: String?,

    @SerializedName("hadith")
    val hadith: String?,

    @SerializedName("hadithSource")
    val hadithSource: String?,

    @SerializedName("pray")
    val pray: String?,

    @SerializedName("praySource")
    val praySource: String?
)
