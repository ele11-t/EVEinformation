package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

data class EsiAlliance(
    @SerializedName("name") val name: String,
    @SerializedName("ticker") val ticker: String,
    @SerializedName("creator_id") val creatorId: Int,
    @SerializedName("creator_corporation_id") val creatorCorporationId: Int,
    @SerializedName("date_founded") val dateFounded: String,
    @SerializedName("executor_corporation_id") val executorCorporationId: Int?
)

data class EsiCorporation(
    @SerializedName("name") val name: String,
    @SerializedName("ticker") val ticker: String,
    @SerializedName("ceo_id") val ceoId: Int,
    @SerializedName("creator_id") val creatorId: Int,
    @SerializedName("member_count") val memberCount: Int,
    @SerializedName("tax_rate") val taxRate: Float,
    @SerializedName("date_founded") val dateFounded: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("alliance_id") val allianceId: Int?
)

data class EsiCorporationIcons(
    @SerializedName("px64x64") val icon64: String?,
    @SerializedName("px128x128") val icon128: String?,
    @SerializedName("px256x256") val icon256: String?
)
