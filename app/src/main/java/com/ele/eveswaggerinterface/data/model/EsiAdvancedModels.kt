package com.ele.eveswaggerinterface.data.model

import com.google.gson.annotations.SerializedName

// zKillboard Models
data class ZKillData(
    @SerializedName("killmail_id") val killmailId: Long,
    @SerializedName("zkb") val zkb: ZKillInfo
)

data class ZKillInfo(
    @SerializedName("locationID") val locationId: Long,
    @SerializedName("hash") val hash: String,
    @SerializedName("totalValue") val totalValue: Double,
    @SerializedName("points") val points: Int,
    @SerializedName("npc") val npc: Boolean
)

// Industry Models
data class BlueprintMaterial(
    val typeId: Int,
    val name: String,
    val quantity: Int
)

data class IndustryRecipe(
    val productName: String,
    val productTypeId: Int,
    val materials: List<BlueprintMaterial>
)
